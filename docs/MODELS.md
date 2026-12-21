# GeckoLib model reference

The separate R6 archive, `yara_armor_r6.zip`, contains 21 geometry files, 13 shared
textures, `models.json` and a README. Paths below are relative to `assets/yara/`.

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
