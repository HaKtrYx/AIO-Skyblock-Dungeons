# Developer tooling

## Minecraft sources
- Run `./gradlew genSources` once per checkout or worktree. It decompiles Minecraft with the mappings this build uses.
- Read the sources jar to check vanilla names and signatures before writing a mixin or calling vanilla code. Find it with
  `find ~/.gradle/caches -name 'minecraft-*-sources.jar'`, then `unzip -p <jar> net/minecraft/<Class>.java`.
- For a quick name lookup across mappings (Mojang, intermediary, Yarn), use Linkie: https://linkie.shedaniel.dev.

## Mixin debugging
- Run the dev client with `./gradlew runClient -Paio.mixinExport`. The JVM then gets `-Dmixin.debug.export=true`, and the
  patched classes are written to `run/.mixin.out/`, so you can check what a mixin actually changed.
- Mixin export is off by default because it slows startup.

## External data and references (decision 011)
- **NotEnoughUpdates-REPO** (MIT, Copyright (c) 2020 Moulberry): may be used as a data source (items, NPC prices, mobs).
  Each derived file ships with the MIT notice next to it, the way `prepack_items.NOTICE.txt` already does.
- **SkyHanni** (LGPL-2.1): reference only. Read it to learn *which* messages and menus exist. Never copy its regexes or code
  into AIO, whose licence is All-Rights-Reserved. Write patterns from Hypixel/Fakepixel captures instead (CLAUDE.md rule 2).
