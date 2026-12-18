# Dirt Slab

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/dirt-slab"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Half-height dirt, grass and farmland that grow, spread, till and snow over like the full blocks, so a hillside can step in half blocks.

![The underside of a dirt and stone overhang, stepping in half blocks](screenshots/overhang.jpg)

## Slab blocks

- Dirt
- Coarse Dirt
- Farmland
- Grass Path
- Grass
- Mud
- Mycelium
- Podzol
- Rooted Dirt

Each slab sits after its block in the Natural Blocks tab. Three of the full block in a row craft six slabs (dirt path makes the grass path slab), and a shovel halves a full block in place (sneak + right-click).

## World generation

Terrain slabs generate naturally at terrain edges, creating smoother transitions between elevations. Works with:
- All dirt-type slabs
- Stone variants (stone, deepslate, tuff, andesite, diorite, granite, calcite)
- Sandstone variants

A plant that generates on a slab sits down at the slab's height.

![A stone cave floor stepping down in half blocks](screenshots/cave-floor.jpg)

## Plant support

Plants render on bottom slabs at the right vertical offset. Supported plants:

**Crops:** Wheat, Carrots, Potatoes, Beetroots, Torchflower, Pitcher Plant

**Flowers:** Dandelion, Poppy, Blue Orchid, Allium, Azure Bluet, Tulips (all colors), Oxeye Daisy, Cornflower, Lily of the Valley, Wither Rose, Torchflower, Eyeblossoms

**Tall Flowers:** Sunflower, Lilac, Rose Bush, Peony

**Plants:** Short Grass, Fern, Dead Bush, Dry Grass, Bush, Tall Grass, Large Fern

**Other:** Mushrooms, Pink Petals, Wildflowers, Leaf Litter, Sugar Cane, Bamboo, Cactus Flower, Firefly Bush, Sweet Berry Bush, Azalea, Moss Carpet, Pale Moss Carpet

**Dripleaf & Vines:** Small Dripleaf, Big Dripleaf, Cave Vines, Pale Hanging Moss, Spore Blossom, Hanging Roots

**Saplings:** All vanilla saplings (Oak, Spruce, Birch, Jungle, Acacia, Dark Oak, Cherry, Mangrove, Pale Oak)

Sugar cane and bamboo standing on a slab grow as the slab kind all the way up, so the whole stalk sits at the slab's height.

Mushrooms stand on any terrain slab in any light, as they do on a solid block; they spread only in the dark (brightness below 13), or onto mycelium and podzol slabs in any light.

## Snow support

Snow layers work on bottom slabs:
- Accumulates from weather in snowy biomes
- Snow golems leave trails on slabs
- Manual placement with snow items
- Grass and mycelium slabs show snowy texture when snow is on top

## Tool interactions

**Shovel:**
- Right-click dirt or grass slab: path slab
- Sneak + right-click full block or double slab: single slab (the removed half drops as a dirt slab; with Silk Touch, or from coarse dirt, it drops as the slab it came from)
- Sneak + right-click single slab: toggle top/bottom placement

**Hoe:**
- Right-click coarse dirt slab: dirt slab
- Right-click dirt/grass/path slab: farmland slab

**Crafting:**
- Three of a terrain block in a row make six slabs (dirt, coarse dirt, farmland, dirt path, grass, mud, mycelium, podzol, rooted dirt)
- Two of the same terrain slab stacked vertically make the full block (dirt, coarse dirt, grass, mud, mycelium, podzol, rooted dirt)
- Dirt surrounded by eight short grass makes a grass block
- Podzol surrounded by eight mushrooms makes mycelium
- Any leaves, grass block, sand and coarse dirt (shapeless) make three podzol

## Vanilla parity

- Grass and mycelium spread across blocks and slabs
- Sheep eat grass from grass slabs
- Bonemeal fertilizes grass slabs
- Giant pines convert adjacent dirt/grass slabs to podzol
- Farmland slabs support crop growth
- Melons/pumpkins grow onto appropriate slab types
- Villager farmers interact with farmland slabs
- All appropriate particles and sounds
- Explosion rubble: blocks destroyed by explosions have a chance to split into their slab variants (any block with a direct slab variant, vanilla or modded), so craters read as rubble and half-broken structures

## Mixed Slabs

With [Mixed Slabs](https://github.com/fatlard1993/mixed-slabs) installed, a terrain slab built into a mixed slab keeps its surface, and only the top half is ever changed:
- Grass and mycelium spread onto a dirt slab top
- A shovel turns a grass, dirt, coarse dirt, podzol, mycelium or rooted dirt top into path
- A hoe loosens a coarse dirt top to dirt, but never tills a mixed slab into farmland

## For server owners

Dirt Slab goes on the server, with [Fabric API](https://modrinth.com/mod/fabric-api) and [Pandorical](https://github.com/fatlard1993/pandorical).

### Config

`config/dirt-slab.json`, written with defaults on first run:

| Key | Default | Description |
|-----|---------|-------------|
| `worldgen_enabled` | `true` | Generate terrain slabs at terrain edges. Read at startup. Also on Dirt Slab's page of the Pandorical mods menu, for ops, as "Slabs in new terrain" |
| `terrain_slabs` | the blocks under World generation | Full block id to slab id pairs that worldgen converts: grass, dirt, coarse dirt, podzol, mycelium, mud, rooted dirt and dirt path to this mod's slabs; stone, deepslate (to `deepslate_tile_slab`), tuff, andesite, diorite, granite, calcite, sandstone, smooth sandstone, red sandstone and smooth red sandstone to vanilla slabs. A pair naming a block that doesn't exist is skipped. A pair added to the defaults in an update (calcite) is written into an existing file once; delete it and it stays deleted |
| `defaults_version` | current | Which update's default pairs the file has already been given. Leave it alone |

### Pandorical

Dirt Slab runs on both sides and uses Pandorical to register and draw its slabs, and to tint them like the grass, stems, leaves and sugar cane they stand in for. Pandorical is required, with no fallback: on the server to run Dirt Slab, and on every client to see the slabs and their tints. Without it the mod does not load.

### Downloads

[![CurseForge](http://cf.way2muchnoise.eu/full_dirt-slab_downloads.svg)](http://www.curseforge.com/minecraft/mc-mods/dirt-slab)
[![CurseForge](http://cf.way2muchnoise.eu/versions/dirt-slab.svg)](http://www.curseforge.com/minecraft/mc-mods/dirt-slab)

### Development

Installing is in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
