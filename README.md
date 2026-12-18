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

## The few things worth knowing

- **Terrain slabs generate naturally at terrain edges**, in dirt, stone and sandstone, creating smoother transitions between elevations.
- **Plants render on bottom slabs** at the right height: crops, flowers, saplings and the rest.
- **Snow layers work on bottom slabs**, and grass and mycelium spread across blocks and slabs.
- **A shovel** turns a dirt or grass slab to path; **a hoe** turns it to farmland.

## Learn more

- [World generation](docs/world-generation.md): which slabs generate, and plants that generate on them.
- [Plants and snow](docs/plants-and-snow.md): every plant that stands on a slab, sugar cane, bamboo and mushrooms, and snow.
- [Tool interactions](docs/tools-and-crafting.md): what a shovel and a hoe do to a slab, and every crafting recipe.
- [Vanilla parity](docs/vanilla-parity.md): what works on slabs as on full blocks, explosion rubble, and terrain slabs in Mixed Slabs.

## For server owners

Dirt Slab goes on the server, with [Fabric API](https://modrinth.com/mod/fabric-api) and [Pandorical](https://github.com/fatlard1993/pandorical).

### Config

`config/dirt-slab.json`, written with defaults on first run:

| Key | Default | Description |
|-----|---------|-------------|
| `worldgen_enabled` | `true` | Generate terrain slabs at terrain edges. Read at startup. Also on Dirt Slab's page of the Pandorical mods menu, for ops, as "Slabs in new terrain" |
| `terrain_slabs` | the blocks under [World generation](docs/world-generation.md) | Full block id to slab id pairs that worldgen converts: grass, dirt, coarse dirt, podzol, mycelium, mud, rooted dirt and dirt path to this mod's slabs; stone, deepslate (to `deepslate_tile_slab`), tuff, andesite, diorite, granite, calcite, sandstone, smooth sandstone, red sandstone and smooth red sandstone to vanilla slabs. A pair naming a block that doesn't exist is skipped. A pair added to the defaults in an update (calcite) is written into an existing file once; delete it and it stays deleted |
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
