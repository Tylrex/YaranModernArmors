# Survival equipment costs

Each row consumes the listed vanilla items at the [equipment bench](CRAFTING.md)
and produces one unenchanted, undamaged item. Input IDs use `minecraft:` and
outputs use `yaranmodernarmors:`. Recipe IDs follow `yaranmodernarmors:bench/<output>`.
These are balance defaults for playtesting. Data packs can replace individual recipes.

Field gear uses overworld materials. Recovery requires Nether ingredients; the heavy
chestplate adds a netherite ingot for its extra protection. Heavy accessories cost
obsidian rather than extra diamonds because their armor points do not increase.
The two Officer pieces together cost 15 diamonds and two netherite ingots.

| Output | Ingredients |
|---|---|
| `field_1_helmet` | 2 white_wool, 1 leather |
| `field_1_chestplate` | 4 leather, 4 iron_ingot |
| `field_1_leggings` | 3 leather, 2 iron_ingot |
| `field_1_boots` | 2 leather, 1 iron_ingot |
| `field_2_helmet` | 3 iron_ingot, 1 white_wool |
| `field_2_chestplate` | 6 iron_ingot, 4 leather |
| `field_2_leggings` | 4 iron_ingot, 3 leather |
| `field_2_boots` | 2 iron_ingot, 2 leather |
| `modern_1_helmet` | 2 red_wool, 2 leather, 1 gold_ingot |
| `modern_1_chestplate` | 6 iron_ingot, 3 leather, 2 redstone |
| `modern_1_leggings` | 4 iron_ingot, 2 leather, 2 string |
| `modern_1_boots` | 2 iron_ingot, 2 leather, 2 rabbit_hide |
| `modern_2_helmet` | 4 iron_ingot, 1 black_wool |
| `modern_2_chestplate` | 8 iron_ingot, 4 leather, 2 redstone |
| `modern_2_leggings` | 6 iron_ingot, 3 leather |
| `modern_2_boots` | 3 iron_ingot, 2 leather |
| `ghillie_helmet` | 4 vine, 2 moss_block, 1 leather |
| `ghillie_chestplate` | 8 vine, 4 moss_block, 3 leather |
| `ghillie_leggings` | 6 vine, 3 moss_block, 2 leather |
| `ghillie_boots` | 2 vine, 2 moss_block, 2 leather |
| `special_helmet` | 4 iron_ingot, 2 diamond, 1 black_wool |
| `special_chestplate` | 8 iron_ingot, 6 diamond, 2 ghast_tear |
| `special_leggings` | 6 iron_ingot, 4 diamond, 1 ghast_tear |
| `special_boots` | 3 iron_ingot, 2 diamond, 2 leather |
| `heavy_helmet` | 4 iron_ingot, 2 diamond, 1 black_wool, 2 obsidian |
| `heavy_chestplate` | 8 iron_ingot, 6 diamond, 2 ghast_tear, 1 netherite_ingot |
| `heavy_leggings` | 6 iron_ingot, 4 diamond, 1 ghast_tear, 4 obsidian |
| `heavy_boots` | 3 iron_ingot, 2 diamond, 2 leather, 2 obsidian |
| `officer_helmet` | 4 black_wool, 4 gold_ingot, 5 diamond, 1 emerald_block |
| `officer_chestplate` | 8 leather, 6 gold_ingot, 10 diamond, 2 netherite_ingot |
| `flame_helmet` | 4 iron_ingot, 2 glass, 1 magma_cream |
| `flame_chestplate` | 8 iron_ingot, 4 blaze_rod, 3 magma_cream |
| `flame_leggings` | 6 iron_ingot, 3 blaze_rod, 2 magma_cream |
| `flame_boots` | 3 iron_ingot, 2 magma_cream, 2 leather |
| `slit_white` | 5 iron_ingot, 1 white_wool |
| `visor_white` | 5 iron_ingot, 1 white_wool, 2 glass, 1 diamond |
| `slit_black` | 5 iron_ingot, 1 black_wool |
| `visor_black` | 5 iron_ingot, 1 black_wool, 2 glass, 1 diamond |

Use the same recipe data for menu costs and server validation. Do not consume
previous armor as an ingredient: damaged items, enchantments and attached data
must not disappear during crafting.
