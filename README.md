# Cheese! 1.1.0 for Fabric 1.21.8

This is a fresh Fabric implementation of Cheese! using the original textures, models, and GUI art. The game loads assets from `src/main/resources/assets/cheese`.

## Play

- Craft a **Keg Barrel** with a vanilla barrel, iron nuggets, and iron ingots. Place it above a lit campfire or another heat source in the `cheese:keg_heat_source` block tag. A campfire lowers the barrel model over its flames.
- Put a **milk bucket** in the left keg slot. The default recipe takes 18,000 ticks (15 minutes at normal speed), then places an **empty bucket** in the top right slot and **cheese** in the bottom right slot. Progress resets if heat is removed or an output slot is blocked. The clock has 64 progress frames and scales to each recipe's duration.
- A soul heat source shows blue flames in the keg interface. It uses the same default recipe and processing time. Other mods and data packs can add keg recipes with their own required time; mods can register heat types with their own source blocks and icons. See [the extension guide](docs/keg-extension.md).
- Combine cheese with honeycomb for **waxed cheese**. Four waxed pieces make a placeable **cheese wheel**. Use the **cheese cutter** on a placed wheel to remove one waxed piece at a time. Breaking a partly cut wheel drops its remaining pieces.
- The original cheese triangle and cutter crafting recipes are included.

## Build and install

Run `./gradlew build` (or `gradlew.bat build` on Windows). Use `build/libs/cheese-fabric-1.21.8-1.1.0.jar` in each Minecraft 1.21.8 Fabric instance, alongside Fabric API. The `-sources.jar` is for development and is not the gameplay mod.

The project compiles for Java 21. The Gradle wrapper downloads build dependencies on first use.
