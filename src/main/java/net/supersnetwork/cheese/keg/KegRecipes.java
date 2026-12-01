package net.supersnetwork.cheese.keg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.supersnetwork.cheese.CheeseMod;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Data pack recipes in data/<namespace>/keg_recipes/*.json. */
public final class KegRecipes implements SimpleSynchronousResourceReloadListener {
    private static final Logger LOGGER = LoggerFactory.getLogger("cheese/keg_recipes");
    private static volatile List<KegRecipe> recipes = List.of();

    @Override
    public Identifier getFabricId() {
        return CheeseMod.id("keg_recipes");
    }

    @Override
    public void reload(ResourceManager manager) {
        List<KegRecipe> loaded = new ArrayList<>();
        for (Map.Entry<Identifier, Resource> entry : manager.findResources("keg_recipes",
                path -> path.getPath().endsWith(".json")).entrySet()) {
            Identifier path = entry.getKey();
            String name = path.getPath().substring("keg_recipes/".length(), path.getPath().length() - ".json".length());
            Identifier id = Identifier.tryParse(path.getNamespace() + ":" + name);
            try (Reader reader = entry.getValue().getReader()) {
                loaded.add(parse(id, JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception error) {
                LOGGER.warn("Skipping keg recipe {}: {}", path, error.getMessage());
            }
        }
        loaded.sort(Comparator.comparing((KegRecipe recipe) -> recipe.heat() == null)
                .thenComparing(recipe -> recipe.inputItem() == null)
                .thenComparing(recipe -> recipe.id().toString()));
        recipes = List.copyOf(loaded);
        LOGGER.info("Loaded {} keg recipes", recipes.size());
    }

    @Nullable
    public static KegRecipe find(ItemStack input, KegHeatTypes.HeatType heat) {
        if (input.isEmpty() || heat == null) return null;
        for (KegRecipe recipe : recipes) if (recipe.matches(input, heat)) return recipe;
        return null;
    }

    private static KegRecipe parse(Identifier id, JsonObject json) {
        JsonObject input = object(json, "input");
        boolean hasItem = input.has("item");
        boolean hasTag = input.has("tag");
        if (hasItem == hasTag) throw new IllegalArgumentException("input needs exactly one of item or tag");
        Item item = hasItem ? item(identifier(input, "item")) : null;
        TagKey<Item> tag = hasTag ? TagKey.of(RegistryKeys.ITEM, identifier(input, "tag")) : null;
        int count = input.has("count") ? positive(input, "count") : 1;
        if (item != null && count > item.getMaxCount()) throw new IllegalArgumentException("input count exceeds stack size");
        ItemStack result = stack(object(json, "result"));
        ItemStack container = json.has("container") ? stack(object(json, "container")) : ItemStack.EMPTY;
        int time = positive(json, "time");
        Identifier heat = json.has("heat") ? identifier(json, "heat") : null;
        if (heat != null && KegHeatTypes.get(heat) == null) {
            throw new IllegalArgumentException("unknown heat type " + heat);
        }
        return new KegRecipe(id, item, tag, count, container, result, time, heat);
    }

    private static JsonObject object(JsonObject parent, String key) {
        if (!parent.has(key) || !parent.get(key).isJsonObject()) {
            throw new IllegalArgumentException(key + " must be an object");
        }
        return parent.getAsJsonObject(key);
    }

    private static Identifier identifier(JsonObject json, String key) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive() || !json.get(key).getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(key + " must be an identifier string");
        }
        Identifier id = Identifier.tryParse(json.get(key).getAsString());
        if (id == null) throw new IllegalArgumentException("invalid " + key + " identifier");
        return id;
    }

    private static int positive(JsonObject json, String key) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive() || !json.get(key).getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(key + " must be a positive integer");
        }
        int value;
        try {
            value = Integer.parseInt(json.get(key).getAsString());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(key + " must be a whole number within the supported tick range");
        }
        if (value <= 0) throw new IllegalArgumentException(key + " must be positive");
        return value;
    }

    private static Item item(Identifier id) {
        if (!Registries.ITEM.containsId(id)) throw new IllegalArgumentException("unknown item " + id);
        return Registries.ITEM.get(id);
    }

    private static ItemStack stack(JsonObject json) {
        Item item = item(identifier(json, "item"));
        int count = json.has("count") ? positive(json, "count") : 1;
        if (count > item.getMaxCount()) throw new IllegalArgumentException("output count exceeds stack size");
        return new ItemStack(item, count);
    }
}
