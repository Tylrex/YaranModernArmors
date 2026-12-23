# Mod architecture

[Project structure](PROJECT_STRUCTURE.md) maps the design to files. The rules below
are implementation contracts for a single NeoForge mod on both client and server.

| Decision | Owner | Reference |
|---|---|---|
| Item identity and default stats | ArmorCatalog | [Armor](ARMOR.md) |
| Effective rules in this world | ServerConfig and Loadout | [Configuration](ARMOR.md#server-configuration) |
| Equipment production | Server menu and recipe manager | [Crafting](CRAFTING.md) |
| Pose and skin selection | Client renderer | [Rendering](MODELS.md#armor-rendering) · [Models](MODELS.md) |
| Optional gun display | Server selection, client visuals | [TaCZ](COMPATIBILITY.md#tacz-holsters) · [Networking](ARCHITECTURE.md#network-contract) |
| Layer visibility | Client renderer | [3D Skin Layers](COMPATIBILITY.md#3d-skin-layers) |
| Supported environments | Release tests | [Build](BUILD.md) · [Compatibility](COMPATIBILITY.md) · [Testing](BUILD.md#verification) |

## Identity

Use `yaranmodernarmors:<set>_<piece>`. The set keys in model table order are
`field_1`, `field_2`, `modern_1`, `modern_2`, `ghillie`, `special`, `heavy`,
`officer` and `flame`. Piece suffixes are `helmet`, `chestplate`, `leggings` and
`boots`. Standalone helmets use `slit_white`, `slit_black`, `visor_white` and
`visor_black`. Reserve `yara_workbench` for the block and its item.

Officer registers only `officer_helmet` and `officer_chestplate`. The empty-slot
bonus in [Armor](ARMOR.md) uses separate transient armor and toughness modifiers.
Remove both on any ineligible loadout, then reconcile on login and respawn.

Register real pieces only. A render asset rename, player skin change or translation
must never change a saved ID. Before shipping an ID change, test a copy of a world
containing the old items in equipment slots, chests and inventories. Keep the old
ID unless a migration exists.

## Equipment lifecycle

1. Register entries on the mod bus. Read the actual stack in each armor slot on
   login, respawn, dimension entry and `LivingEquipmentChangeEvent` on the server.
2. Reject mismatched slots. Derive family and bonuses from the four keys. Apply
   armor and toughness once through item attributes. Use one transient player
   speed modifier for the sum of penalties and the active bonus. Replace it by
   stable ID; never subtract a cached amount from another mod's modifier.
3. Standard to heavy chestplate changes armor from 24 to 26 without resetting
   recovery. A standalone visor keeps 26 armor but breaks the family. Remove
   recovery immediately, even if an old heal would be due on the same tick.
4. Track only eligible players by UUID and next eligible game tick. Start at
   +160 ticks, reset on positive health damage in `LivingDamageEvent.Post`,
   then heal one point every 120 ticks up to max health. Check the set again
   before healing. Clear on death, logout, world transfer and server stop.
   No persistent timers or delayed callbacks carrying player references.

## Combat rules

- In `LivingDamageEvent.Pre` multiply remaining fire-tagged damage once after
  armor and potions. Do not cancel fire ticks or apply a second lava multiplier.
- In `LivingEvent.LivingVisibilityEvent` multiply visibility by 0.65 only for
  eligible hostile observers acquiring a target. Skip a null observer, the
  current pursuer and the exempt entity tag (including bosses and Warden).
  This affects AI that uses vanilla visibility, not every custom sensor.
- Non-officer items reject enchanting-table selection, enchantment support and
  book application via `IItemExtension`. Zero enchantability alone is insufficient.
  Preserve ordinary repairs and renaming. Officer gear uses normal slot rules.

## Dependency boundaries

Common registration cannot reference client classes, even in static initializers.
Use physical client registration for screens, rendering and visual handlers.
Only the isolated TaCZ classes may import its API. JEI discovers the client
plugin and reads the same recipe catalog as the bench. Neither integration
is required. A visual failure cannot alter equipment or inventory.

See the [NeoForge 1.21.1 living events](https://github.com/neoforged/NeoForge/tree/2ffbdab6d4ef41bce895fbeb14cca0795af239f0/src/main/java/net/neoforged/neoforge/event/entity/living)
and [item extension hooks](https://github.com/neoforged/NeoForge/blob/2ffbdab6d4ef41bce895fbeb14cca0795af239f0/src/main/java/net/neoforged/neoforge/common/extensions/IItemExtension.java).

## Network contract

Use vanilla equipment tracking for worn stacks, attribute updates for speed and
armor, NeoForge server config sync for settings and recipe sync for bench costs.
Never send a second copy of the inventory or a per-tick armor packet.

### Tooltip settings

NeoForge sends the config file during connection. The file can contain a rejected
edit, so the server sends its effective settings on login and after a valid
change via `yaranmodernarmors:balance_view` v1. Clients use this snapshot only for
tooltips and discard it when the server config unloads. Install the same mod
version on both sides; builds before beta.4 lack this channel.

### Bench actions

Use the vanilla menu button channel. On open, freeze a list of eligible recipe IDs
sorted by full resource name on both sides. Limit it to 128 entries; reject an
oversized catalog with a diagnostic. The menu is invalidated on recipe reload.
The client can browse locally. Craft sends a button index for a single recipe,
never an output stack, cost, count or player ID. Keep IDs within 0–127 even on
builds with wider fields. No custom recipe selection packet is required.

The active server menu checks the sender, container ID, bounds and validity,
then runs the [craft transaction](CRAFTING.md). Accept at most one craft per
viewer per server tick. A later accepted click always requires a new payment.

### Holster visuals

Use `RegisterPayloadHandlersEvent` and a clientbound play payload only.
`yaranmodernarmors:holster_view` v1 identifies the wearer by entity ID and UUID,
then carries an anchor enum (none, belt, left thigh, right thigh) and, for a
visible pistol, one validated gun resource ID. Limit the ID to 256 UTF-8 bytes.
Never send ammunition, inventory positions, arbitrary model paths or item data.

- Send the current view to the wearer and to each new tracking observer. On
  changes send a replacement including explicit `none` on removal. Refresh on
  respawn, dimension change, login and gun pack reload.
- Decode with a bounded stream codec. Apply on the client game thread only to
  the matching live entity in the current world. Ignore stale IDs and missing
  gun definitions. Register the common payload even without TaCZ; client code
  may discard it when rendering is unavailable.
- Evict on entity removal, world unload and disconnect. A reused entity ID must
  not inherit another player's pistol. No disk persistence or client requests.
- Version incompatible wire changes together with the mod handshake. A missing
  optional renderer must not change the required base protocol.

See [NeoForge payload registration](https://github.com/neoforged/NeoForge/blob/2ffbdab6d4ef41bce895fbeb14cca0795af239f0/src/main/java/net/neoforged/neoforge/network/event/RegisterPayloadHandlersEvent.java).
