package net.supersnetwork.cheese.keg;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public record KegRecipe(Identifier id, @Nullable Item inputItem, @Nullable TagKey<Item> inputTag,
                        int inputCount, ItemStack container, ItemStack result, int time,
                        @Nullable Identifier heat) {
    public boolean matches(ItemStack input, KegHeatTypes.HeatType source) {
        return input.getCount() >= inputCount
                && (inputItem != null ? input.isOf(inputItem) : input.isIn(inputTag))
                && (heat == null || heat.equals(source.id()));
    }
}
