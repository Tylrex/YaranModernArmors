# Armor rendering

Bind UniformItem to a client-only GeckoLib 4 GeoArmorRenderer. Use the armor hook
provided by the selected GeckoLib build, not a second full player renderer.
NeoForge exposes the wearer, stack, equipment slot and original posed humanoid
through [IClientItemExtensions](https://github.com/neoforged/NeoForge/blob/2ffbdab6d4ef41bce895fbeb14cca0795af239f0/src/main/java/net/neoforged/neoforge/client/extensions/common/IClientItemExtensions.java).

## One draw call's inputs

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
leggings pass must not suppress boots. Draw any [holstered pistol](integrations/TACZ.md)
once on the designated piece. Check [outer layers](integrations/SKIN_LAYERS.md)
separately from GeckoLib geometry.

## Asset acceptance

For every archive, compare stems, bone parents, nonempty cubes by slot, atlas
sizes and Classic/Slim pairs with the catalog. Inspect crouching, sprinting,
swimming and aiming from both sides. Do not substitute an older texture for a
new model. Missing required geometry blocks that piece; a missing optional gun
anchor hides the gun only. The bench uses a separate [block model](CRAFTING.md).
