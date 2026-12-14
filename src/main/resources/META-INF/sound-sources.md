# Sound sources

[Minetest Game, tnt media credits](https://github.com/luanti-org/minetest_game/blob/9e895af6e9feb98332fa1a778001442f5669bc20/mods/tnt/README.md), edited by TumeniNodes. Both recordings and the upstream edits are [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/).

- `ignite.ogg` and `sparkler.ogg` use separate excerpts from `tnt_ignite.ogg`, originally [sparkler_fuse_nm.wav by theneedle.tv](https://freesound.org/s/316682/).
- `burn.ogg` uses `tnt_gunpowder_burning.ogg`, originally [road flare ignite burns.wav by frankelmedico](https://freesound.org/s/348767/).

The ignition cue uses short fades. The two looping sounds are mixed before encoding: the final 10% overlaps the next pass's first 10% with equal-power fades. Each loop starts after that overlapped head. The fuse uses a 100 ms overlap and the sparkler uses 280 ms. All clips are mono 44.1 kHz Vorbis.
