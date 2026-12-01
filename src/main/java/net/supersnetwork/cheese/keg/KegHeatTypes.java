package net.supersnetwork.cheese.keg;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.supersnetwork.cheese.CheeseMod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Register heat types during mod initialization on both the client and server. */
public final class KegHeatTypes {
    public record HeatType(Identifier id, TagKey<Block> blocks, Identifier texture,
                           Predicate<BlockState> active, boolean lowerKeg, int priority) {
        public boolean matches(BlockState state) {
            return state.isIn(blocks) && active.test(state);
        }
    }

    private static final Map<Identifier, HeatType> TYPES = new LinkedHashMap<>();
    private static volatile List<HeatType> byId = List.of();
    private static volatile List<HeatType> byPriority = List.of();

    static {
        Predicate<BlockState> litIfPresent = state -> !state.contains(Properties.LIT) || state.get(Properties.LIT);
        register(CheeseMod.id("normal"), tag("keg_heat_source"),
                CheeseMod.id("textures/screens/heated_up.png"), litIfPresent, false, 0);
        register(CheeseMod.id("soul"), tag("keg_heat_soul"),
                CheeseMod.id("textures/screens/heated_up_soul.png"), litIfPresent, false, 100);
    }

    private KegHeatTypes() { }

    public static void initialize() { }

    private static TagKey<Block> tag(String path) {
        return TagKey.of(RegistryKeys.BLOCK, CheeseMod.id(path));
    }

    public static synchronized void register(Identifier id, TagKey<Block> blocks, Identifier texture,
                                             Predicate<BlockState> active, boolean lowerKeg, int priority) {
        if (TYPES.containsKey(id)) throw new IllegalArgumentException("Duplicate keg heat type: " + id);
        TYPES.put(id, new HeatType(id, blocks, texture, active, lowerKeg, priority));
        List<HeatType> ids = new ArrayList<>(TYPES.values());
        ids.sort(Comparator.comparing(type -> type.id().toString()));
        byId = List.copyOf(ids);
        List<HeatType> priorities = new ArrayList<>(ids);
        priorities.sort(Comparator.comparingInt(HeatType::priority).reversed()
                .thenComparing(type -> type.id().toString()));
        byPriority = List.copyOf(priorities);
    }

    public static void register(Identifier id, TagKey<Block> blocks, Identifier texture) {
        register(id, blocks, texture, state -> true, false, 0);
    }

    @Nullable
    public static HeatType find(BlockState state) {
        for (HeatType type : byPriority) if (type.matches(state)) return type;
        return null;
    }

    public static int indexOf(@Nullable HeatType type) {
        return type == null ? 0 : byId.indexOf(type) + 1;
    }

    @Nullable
    public static synchronized HeatType get(Identifier id) {
        return TYPES.get(id);
    }

    @Nullable
    public static HeatType fromIndex(int index) {
        List<HeatType> types = byId;
        return index > 0 && index <= types.size() ? types.get(index - 1) : null;
    }
}
