# AIO: SkyBlock Dungeons

Add-on for [AIO](https://github.com/HaKtrYx/AIO) (private Fakepixel SkyBlock Fabric mod, Minecraft 26.3): the Dungeons
category with starred mob helpers and ESP. See `CLAUDE.md`.

## Build
This mod builds against the published `dev.haktryx:aio` jar (version in `gradle/libs.versions.toml`).

1. Publish AIO to your local Maven repository, in a sibling checkout:
   ```
   cd ../AIO && ./gradlew publishToMavenLocal
   ```
   Alternatively set `GITHUB_ACTOR` and `GITHUB_TOKEN` (a token with `read:packages`) to pull AIO from GitHub Packages.
2. Build this mod:
   ```
   ./gradlew build
   ```
   If `../AIO/libs/maven` exists, the build also uses AIO's vendored Cascade/Parallax.

`./gradlew publishToMavenLocal` publishes this mod as `dev.haktryx:aio_skyblock_dungeons`; with the GitHub variables set,
`./gradlew publish` also pushes to GitHub Packages.

## Install
Put these jars in `mods/`:
- `aio-<version>.jar` from AIO (`../AIO/build/libs/`; it bundles Cascade and Parallax);
- `aio_skyblock_dungeons-<version>.jar` from `build/libs/` (not the `-sources` jar);
- Fabric API and Fabric Language Kotlin.

<!-- TODO(070b2): SkyBlock Core still lives inside the aio jar. When it moves to HaKtrYx/AIO-Skyblock-Core, add
     "aio_skyblock" to "depends" in fabric.mod.json, depend on dev.haktryx:aio_skyblock in the build, and list the
     aio_skyblock jar above. -->
