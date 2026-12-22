# Network contract

Use vanilla equipment tracking for worn stacks, attribute updates for speed and
armor, NeoForge server config sync for settings and recipe sync for bench costs.
Never send a second copy of the inventory or a per-tick armor packet.

## Bench actions

Use the vanilla menu button channel. On open, freeze a list of eligible recipe IDs
sorted by full resource name on both sides. Limit it to 128 entries; reject an
oversized catalog with a diagnostic. The menu is invalidated on recipe reload.
The client can browse locally. Craft sends a button index for a single recipe,
never an output stack, cost, count or player ID. Keep IDs within 0–127 even on
builds with wider fields. No custom recipe selection packet is required.

The active server menu checks the sender, container ID, bounds and validity,
then runs the [craft transaction](CRAFTING.md). Accept at most one craft per
viewer per server tick. A later accepted click always requires a new payment.

## Holster visuals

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
