# Models and rendering

The mod includes 21 armor geometries, 13 armor textures and a separate
[equipment bench](CRAFTING.md#workbench-asset-contract). Paths are relative
to `assets/yaranmodernarmors/`.

| Equipment | Base name | Slim geometry |
|---|---|---|
| Field I | `yara_gear` | Separate |
| Field II | `yara_rig` | Separate |
| Modern I | `yara_scout` | Separate |
| Modern II | `yara_guard` | Separate |
| Ghillie | `yara_ghillie` | Separate |
| Special Forces | `yara_special` | Separate |
| Heavy Special Forces | `yara_heavy` | Separate |
| Officer | `yara_officer` | Shared |
| Flamethrower | `yara_flame` | Separate |
| Slit helmets | `yara_slit_white`, `yara_slit_black` | Shared |
| Visor helmets | `yara_visor_white`, `yara_visor_black` | Shared |

For Modern I, select `geo/armor/yara_scout.geo.json` for Classic arms or
`geo/armor/yara_scout_slim.geo.json` for Slim arms. Both use the same 128 x 128
texture, `textures/armor/yara_scout.png`.

Use the wearer's skin, even when the viewer has a different arm width.
Geometry selection never changes item IDs, recipes or [armor values](ARMOR.md).

## Slot coverage

Only `armorHead` and `armorBody` carry Officer cubes. Register the
cap and harness per the [two-piece rule](ARMOR.md#officer-uniform). Field I and II
have asymmetric leg geometry; do not mirror the holster automatically. Standalone
helmets use head geometry only. See [rendering checks](MODELS.md#armor-rendering).

## Armor rendering

Bind UniformItem to a client-only GeckoLib 4 GeoArmorRenderer. Use the armor hook
provided by the selected GeckoLib build, not a second full player renderer.
NeoForge exposes the wearer, stack, equipment slot and original posed humanoid
through [IClientItemExtensions](https://github.com/neoforged/NeoForge/blob/2ffbdab6d4ef41bce895fbeb14cca0795af239f0/src/main/java/net/neoforged/neoforge/client/extensions/common/IClientItemExtensions.java).

### One draw call's inputs

1. Resolve the catalog entry and [geometry stem](MODELS.md) for this stack.
   Use the actual AbstractClientPlayer skin model. Use Classic for armor stands,
   unknown skins and sets without a separate Slim export.
2. Select geometry before preparing the renderer. Share the texture between
   arm widths. Cache immutable resource locations, never the last wearer's skin.
3. Copy the posed model and apply the slot mask on every pass, including previews.
   Preserve the renderer's cleanup and restore the pose stack even on missing assets.
   Invalidate resource caches on reload. Never replay idle poses over TaCZ motion.

| Slot | Visible armor bones |
|---|---|
| Head | `armorHead` |
| Chest | `armorBody`, `armorLeftArm`, `armorRightArm` |
| Legs | `armorLeftLeg`, `armorRightLeg` |
| Feet | `armorLeftBoot`, `armorRightBoot` |

Use [GeoArmorRenderer](https://github.com/bernie-g/geckolib/blob/cc08a276569a00597fecb8ed639874a5107aebd1/common/src/main/java/software/bernie/geckolib/renderer/GeoArmorRenderer.java)
as the bone and visibility reference. The biped parents carry transforms. A hidden
leggings pass must not suppress boots. Draw any [holstered pistol](COMPATIBILITY.md#tacz-holsters)
once on the designated piece. Check [outer layers](COMPATIBILITY.md#3d-skin-layers)
separately from GeckoLib geometry.

### First person

`UniformRenderer` listens for NeoForge's `RenderArmEvent`. It draws only
the requested chestplate arm in the caller's pose, then lets Minecraft draw
the hand and skin. A separate neutral pose for each hand prevents a previous
third-person animation from carrying over. The Officer belt has no sleeves.

TaCZ resets both arm rotations when it renders a gun. In that pass the
sleeves use straight arms too. For an empty hand they retain Minecraft's
idle tilt. Use the stack TaCZ is drawing, which can lag behind the selected
slot. The arm event already identifies the first-person pass. The TaCZ
1.1.8 port has no `AnimationRenderContext` class.

### Asset acceptance

For each model, compare stems, bone parents, nonempty cubes by slot, atlas
sizes and Classic/Slim pairs with the catalog. Inspect crouching, sprinting,
swimming and aiming from both sides. Do not substitute an older texture for a
new model. Missing required geometry blocks that piece; a missing optional gun
anchor hides the gun only. The bench uses a separate [block model](CRAFTING.md).
