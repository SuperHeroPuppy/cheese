# Cheese!

Cheese! is a Minecraft Fabric mod with a heated keg barrel, cheese items, and a sliceable cheese wheel.

The source for each Minecraft version lives at the root of its own branch:

| Minecraft | Mod version | Source branch | Java |
| --- | --- | --- | --- |
| 1.20.1 | 1.1.0 | [1.20.1](https://github.com/SuperHeroPuppy/cheese/tree/1.20.1) | 17 |
| 1.21.8 | 1.1.0 | [1.21.8](https://github.com/SuperHeroPuppy/cheese/tree/1.21.8) | 21 |

Choose the branch matching your instance, then run `gradlew.bat build` on Windows or `bash ./gradlew build` on macOS/Linux. The gameplay mod JAR appears in `build/libs/`; install it with Fabric API for that same Minecraft version. Both branches use the `cheese` mod ID, so install only one version in an instance.

The `main` branch is this version guide. Code and game assets are maintained on the version branches.

Version 1.1.0 adds data-driven Keg Barrel recipes with a required duration and a heat type API for other mods. Each version branch has a `docs/keg-extension.md` guide.
