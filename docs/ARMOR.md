# Armor and set bonuses

Armor points are listed in helmet, chestplate, leggings and boots order.
For four-piece uniforms each piece contributes one quarter of the set's toughness. Multiply the durability
factor by 11, 16, 15 or 13 respectively to get the durability of each piece.

| Uniform | Armor | By slot | Toughness | Durability factor | Full set |
|---|---:|---|---:|---:|---|
| Field I (white beret) | 10 | 1/5/3/1 | 0 | 12 | No bonus |
| Field II (white helmet) | 14 | 2/6/4/2 | 0 | 16 | No bonus |
| Modern I (red beret) | 12 | 1/6/3/2 | 2 | 20 | +5% movement speed |
| Modern II (black helmet) | 16 | 2/7/5/2 | 4 | 24 | +3% movement speed |
| Ghillie | 7 | 1/3/2/1 | 0 | 10 | 35% shorter detection range |
| Special Forces | 24 | 4/9/7/4 | 10 | 35 | Recovery, -5% movement speed |
| Heavy Special Forces | 26 | 4/11/7/4 | 12 | 40 | Recovery, -10% movement speed |
| Officer | 25 | 3/10 + 12 | 10 | 28 | Enchantability 25 |
| Flamethrower | 20 | 3/8/6/3 | 8 | 32 | 75% less fire and lava damage, -7% movement speed |

## Officer uniform

The Officer row shows cap / harness + full-set bonus. The cap gives 3
armor and the harness 10, each with 2.5 toughness. With both equipped and both
lower slots empty, grant the remaining 12 armor and 5 toughness as one set
bonus. This gives 25 armor and 10 toughness without invisible boots or leggings.
Any leg or foot item removes the entire bonus; its own attributes still apply.
Only the two physical items take durability damage and accept enchantments.

## Mixing pieces

Armor, toughness and movement penalties apply per piece. Each heavy piece carries
a quarter of its set's speed penalty. Two heavy and two standard Special Forces
pieces give a 7.5% penalty and retain recovery. No piece adds knockback resistance.

- **Recovery:** Restore half a heart after eight seconds without damage, then
  half a heart every six seconds. Taking damage or breaking the set resets the timer.
- **Concealment:** A full ghillie suit reduces a 16-block detection range to 10.4
  blocks. It does not break pursuit or affect players, bosses or the Warden.
- **Heat protection:** The full Flamethrower suit reduces remaining fire and lava
  damage after armor. It does not extinguish the wearer.
- **Mobility:** Speed bonuses require all four pieces of the same Modern uniform.
- **Enchantments:** Only Officer pieces accept enchantments at a table or from
  books on an anvil. Other pieces have zero enchantability.
- **Repairs:** Use iron ingots on an anvil to repair any piece. You can rename
  equipment even if it cannot take enchantments.

## Standalone helmets

Both styles come in black and white. Neither counts toward a uniform bonus.

| Style | Armor | Toughness | Durability | Movement speed |
|---|---:|---:|---:|---:|
| Slit | 3 | 1 | 264 | Unchanged |
| Visor | 4 | 2 | 330 | -2% |

## Heavy plates

Under vanilla armor rules, both Special Forces sets reduce a 10-point hit to
2 damage. Against a 30-point hit, the standard set takes 9.2 damage and the
heavy set takes 6. These examples exclude enchantments and armor penetration.

## Equipment bench

See [Equipment bench](CRAFTING.md) for the vanilla recipe and the custom armor menu.
Holster placement follows the uniform's belt or thigh rig. See the
[TaCZ integration rules](COMPATIBILITY.md#tacz-holsters).

## Server configuration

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
bonuses once.

Use a validated immutable snapshot per server. Reject non-finite values and
out-of-range settings with a field-specific message. Retain the last valid
snapshot on a failed reload. On first load use defaults for missing entries.
Do not regenerate the entire file or silently change other settings.

Read settings after world config load, not during item registration. Reconcile
online players on the server thread after a valid change. Restart recovery delays
when timing changes and send a clear view when holsters are disabled. Changing
recipe costs belongs in data packs. Keep registry IDs, slot definitions, item
max damage and enchantment policy out of runtime config to preserve saved stacks.
