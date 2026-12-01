# Extending the Keg Barrel in Cheese! 1.1.0

## Add a recipe

Place a JSON file at `data/<your_namespace>/keg_recipes/<recipe_name>.json` in a mod or data pack. The `time` field is required and is measured in game ticks (20 ticks per second at normal speed). The built-in milk recipe takes `18000` ticks over normal heat, or 15 minutes.

```json
{
  "input": { "item": "minecraft:milk_bucket", "count": 1 },
  "container": { "item": "minecraft:bucket", "count": 1 },
  "result": { "item": "cheese:cheese", "count": 1 },
  "time": 18000,
  "heat": "cheese:normal"
}
```

`input` must contain exactly one of `item` or `tag`; `count` defaults to 1. To use a tag, write `"input": { "tag": "example:milk_buckets" }`. `result` is required. `container` is optional; it goes in the top output slot, while `result` goes in the bottom output slot. Output objects contain an `item` and an optional `count` (default 1). Counts and `time` must be positive whole numbers. This version supports item IDs and counts, without custom item components.

`heat` is optional. Omit it to run over any registered heat source, as the general milk recipe does. Set it to a heat type ID to require that type. To change the time or output for a heat type, add another JSON file with the same input and that `heat` ID; set its own `time`, `result`, and optional `container`. Cheese! includes `milk_to_cheese_soul.json` with `"heat": "cheese:soul"` and `"time": 9000`, so soul heat finishes in 7.5 minutes. If several recipes match, a heat-specific recipe wins over a general recipe, an exact item wins over a tag, and recipe IDs break ties. Recipes reload with `/reload`. A blocked output slot or lost heat resets progress. The clock shows frame 0 while idle and divides each recipe's own duration across frames 1–64; the arrow fills over the same duration.

## Add a heat type

Depend on `cheese` in your `fabric.mod.json`, then register a heat type in your mod's common initializer after registering your blocks. Both the server and client must know its ID and icon. Add the source blocks to a block tag and provide a transparent 16 × 14 PNG in your mod's assets. For Fabric 1.20.1, the example tag file is `data/example/tags/blocks/blue_flame.json`.

```java
KegHeatTypes.register(
    Identifier.tryParse("example:blue_flame"),
    TagKey.of(RegistryKeys.BLOCK, Identifier.tryParse("example:blue_flame")),
    Identifier.tryParse("example:textures/screens/blue_flame.png"),
    state -> !state.contains(Properties.LIT) || state.get(Properties.LIT),
    true,
    200
);
```

The predicate decides whether the block is currently hot. The boolean lowers the keg model over this heat type. The final number is priority: higher priority wins when a block belongs to multiple heat tags. The short overload `register(id, blockTag, texture)` accepts any state, keeps the keg raised, and uses priority 0. A custom recipe can refer to `"heat": "example:blue_flame"`.

Built-in types are `cheese:normal` (priority 0) and `cheese:soul` (priority 100). The existing `cheese:keg_heat_source` tag adds normal heat; `cheese:keg_heat_soul` adds soul heat. A campfire lowers the keg as before. Unlit blocks with the vanilla `lit` property provide no heat. The no-heat, normal, and soul icons supplied with Cheese! are 16 × 14 PNGs, and any custom icon uses the same size.
