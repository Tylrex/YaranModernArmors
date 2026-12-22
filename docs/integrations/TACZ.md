# TaCZ holsters

The proposed holster is a visual projection of a hotbar pistol. A separate storage
slot would require ownership and loss rules on death, swapping and removal. Keep
the original inventory stack as the only owner of ammunition and attachments.

## Selection

Load the adapter only when mod ID `tacz` is present. For an equipped piece with
an approved anchor, inspect the nine hotbar slots in index order. Exclude the
selected slot. If a pistol is drawn in either hand, clear the display. Otherwise
use the first eligible pistol. Prefer the thigh over the belt when both are
available. Never insert, consume, serialize or move the actual weapon.

Resolve the stack through `IGun.getIGunOrNull`, then `getGunId(stack)` and
`TimelessAPI.getCommonGunIndex(id)`. Require a present index whose `getType()`
is `pistol`. An unknown type, rifle or unloaded pack yields no candidate. The
standard Glock 17 definition provides a positive fixture. Do not infer type
from the translated item name or treat every gun stack as a pistol.

Recompute on equipment and held-item changes. For unselected hotbar changes,
use a bounded fallback check every five ticks only for eligible wearers. Compare
against the previous [display snapshot](../NETWORKING.md) before broadcasting.

## Rendering boundary

Use a named anchor under the actual leg or torso bone. Hold its position, rotation
and scale in the client model mapping. Never guess placement from a filename.
The visual is the base gun model, not a promise to mirror custom attachments.
Confirm a supported client render path for the pinned TaCZ build before enabling
it. A missing anchor, gun definition or usable model leaves an empty holster.

## Source references

- [IGun](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/java/com/tacz/guns/api/item/IGun.java)
- [TimelessAPI](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/java/com/tacz/guns/api/TimelessAPI.java)
- [CommonGunIndex](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/java/com/tacz/guns/resource/index/CommonGunIndex.java)
- [Glock 17 definition](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/guns/glock_17.json)
