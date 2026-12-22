# Server configuration

Register `yaranmodernarmors-server.toml` as a NeoForge SERVER config. The server
owns the effective values for its world. Use the synced values for tooltips.
A client preference may hide a cosmetic but cannot change gameplay.

| Key | Default | Accepted values |
|---|---:|---|
| `mobility.modern_1` | 0.05 | 0 to 0.25 |
| `mobility.modern_2` | 0.03 | 0 to 0.25 |
| `mobility.special` | -0.05 | -0.50 to 0 |
| `mobility.heavy` | -0.10 | -0.50 to 0 |
| `mobility.flame` | -0.07 | -0.50 to 0 |
| `mobility.visor` | -0.02 | -0.25 to 0 |
| `recovery.delayTicks` | 160 | 20 to 12000 |
| `recovery.intervalTicks` | 120 | 20 to 12000 |
| `recovery.health` | 1 | 0 to 4 health points |
| `ghillie.detectionMultiplier` | 0.65 | 0.1 to 1 |
| `flame.damageMultiplier` | 0.25 | 0 to 1 |
| `holster.enabled` | true | true or false |

Mobility values are additive fractions of base speed. Divide a uniform penalty
by four per piece. Apply the standalone visor penalty in full. Add full-set
bonuses once. Values in [Armor](ARMOR.md) describe defaults.

Use a validated immutable snapshot per server. Reject non-finite values and
out-of-range settings with a field-specific message. Retain the last valid
snapshot on a failed reload. On first load use defaults for missing entries.
Do not regenerate the entire file or silently change other settings.

Read settings after world config load, not during item registration. Reconcile
online players on the server thread after a valid change. Restart recovery delays
when timing changes and send a clear view when holsters are disabled. Changing
recipe costs belongs in data packs. Keep registry IDs, slot definitions, item
max damage and enchantment policy out of runtime config to preserve saved stacks.
