# 3D Skin Layers

Treat `skinlayers3d` as an optional client mod. The dedicated server must not
load its classes or require it on either player. Start with geometry clearance
and the shared [rendering rules](../RENDERING.md).

A beret must leave exposed hair visible. A closed helmet must cover the outer
hat layer without clipping. A bare arm must keep its sleeve even when the other
arm has armor. Never toggle the user's global skin settings or hide the entire
player model to solve a single intersection.

The inspected [SkinLayersAPI](https://github.com/tr7zw/3d-Skin-Layers/blob/e5f37c82427156832369986dcd7c8ab7abd58485/src/main/java/dev/tr7zw/skinlayers/api/SkinLayersAPI.java)
exposes mesh and builder hooks. It does not establish that a per-piece visibility
switch exists in the 1.21.1 artifact. Do not replace a global transformer or add
a mixin without a reproduced issue and a version-specific review.

Use two viewers, one with the mod and one without. Compare both arm widths,
hat, jacket, sleeves and trousers at near and far distances. Swap helmets and
remove the chestplate while crouching. Check first person separately: a worn
armor renderer alone does not guarantee first-person sleeves.
