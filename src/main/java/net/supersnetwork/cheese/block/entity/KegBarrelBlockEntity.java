package net.supersnetwork.cheese.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.supersnetwork.cheese.CheeseMod;
import net.supersnetwork.cheese.block.KegBarrelBlock;
import net.supersnetwork.cheese.keg.KegHeatTypes;
import net.supersnetwork.cheese.keg.KegRecipe;
import net.supersnetwork.cheese.keg.KegRecipes;
import net.supersnetwork.cheese.screen.KegBarrelScreenHandler;
import org.jetbrains.annotations.Nullable;

public class KegBarrelBlockEntity extends BlockEntity implements SidedInventory, NamedScreenHandlerFactory {
    private static final int[] INPUT_SLOT = {0};
    private static final int[] OUTPUT_SLOTS = {1, 2};

    private final DefaultedList<ItemStack> stacks = DefaultedList.ofSize(3, ItemStack.EMPTY);
    private int progress;
    private int recipeTime;
    private int heatIndex;
    @Nullable private Identifier recipeId;

    private final PropertyDelegate properties = new PropertyDelegate() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> progress & 0xffff;
                case 1 -> progress >>> 16;
                case 2 -> recipeTime & 0xffff;
                case 3 -> recipeTime >>> 16;
                case 4 -> heatIndex;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            if (index == 0) progress = (progress & 0xffff0000) | (value & 0xffff);
            else if (index == 1) progress = (progress & 0xffff) | ((value & 0xffff) << 16);
            else if (index == 2) recipeTime = (recipeTime & 0xffff0000) | (value & 0xffff);
            else if (index == 3) recipeTime = (recipeTime & 0xffff) | ((value & 0xffff) << 16);
            else if (index == 4) heatIndex = value;
        }
        @Override public int size() { return 5; }
    };

    public KegBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(CheeseMod.KEG_BARREL_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, KegBarrelBlockEntity keg) {
        if (world.isClient) return;
        BlockState below = world.getBlockState(pos.down());
        KegHeatTypes.HeatType heat = KegHeatTypes.find(below);
        boolean lowered = below.getBlock() instanceof CampfireBlock || heat != null && heat.lowerKeg();

        if (state.get(KegBarrelBlock.CAMPFIRE) != lowered) {
            world.setBlockState(pos, state.with(KegBarrelBlock.CAMPFIRE, lowered), Block.NOTIFY_LISTENERS);
        }
        int nextHeatIndex = KegHeatTypes.indexOf(heat);
        if (keg.heatIndex != nextHeatIndex) {
            keg.heatIndex = nextHeatIndex;
            keg.markDirty();
        }

        ItemStack input = keg.stacks.get(0);
        KegRecipe recipe = KegRecipes.find(input, heat);
        if (recipe == null || !canAdd(keg.stacks.get(1), recipe.container())
                || !canAdd(keg.stacks.get(2), recipe.result())) {
            keg.resetRecipe();
            return;
        }
        if (!recipe.id().equals(keg.recipeId) || recipe.time() != keg.recipeTime) {
            keg.progress = 0;
            keg.recipeId = recipe.id();
            keg.recipeTime = recipe.time();
        }
        keg.progress++;
        if (keg.progress >= recipe.time()) {
            input.decrement(recipe.inputCount());
            add(keg.stacks, 1, recipe.container());
            add(keg.stacks, 2, recipe.result());
            keg.resetRecipe();
        }
        keg.markDirty();
    }

    private void resetRecipe() {
        if (progress == 0 && recipeTime == 0 && recipeId == null) return;
        progress = 0;
        recipeTime = 0;
        recipeId = null;
        markDirty();
    }

    private static boolean canAdd(ItemStack slot, ItemStack output) {
        return output.isEmpty() || slot.isEmpty() || (ItemStack.areItemsAndComponentsEqual(slot, output)
                && slot.getCount() + output.getCount() <= slot.getMaxCount());
    }

    private static void add(DefaultedList<ItemStack> stacks, int index, ItemStack output) {
        if (output.isEmpty()) return;
        if (stacks.get(index).isEmpty()) stacks.set(index, output.copy());
        else stacks.get(index).increment(output.getCount());
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        Inventories.readData(view, stacks);
        progress = view.getInt("Progress", 0);
        recipeTime = view.getInt("RecipeTime", 0);
        recipeId = Identifier.tryParse(view.getString("RecipeId", ""));
        if (recipeId == null && progress > 0 && stacks.get(0).isOf(Items.MILK_BUCKET)) {
            recipeId = CheeseMod.id("milk_to_cheese");
            recipeTime = 18000;
        }
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        Inventories.writeData(view, stacks);
        view.putInt("Progress", progress);
        view.putInt("RecipeTime", recipeTime);
        if (recipeId != null) view.putString("RecipeId", recipeId.toString());
    }

    @Override public int size() { return stacks.size(); }
    @Override public boolean isEmpty() { return stacks.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getStack(int slot) { return stacks.get(slot); }
    @Override public ItemStack removeStack(int slot, int amount) {
        ItemStack taken = Inventories.splitStack(stacks, slot, amount);
        if (!taken.isEmpty()) markDirty();
        return taken;
    }
    @Override public ItemStack removeStack(int slot) {
        ItemStack taken = Inventories.removeStack(stacks, slot);
        markDirty();
        return taken;
    }
    @Override public void setStack(int slot, ItemStack stack) {
        stacks.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) stack.setCount(getMaxCountPerStack());
        markDirty();
    }
    @Override public void clear() {
        for (int i = 0; i < stacks.size(); i++) stacks.set(i, ItemStack.EMPTY);
        markDirty();
    }
    @Override public boolean canPlayerUse(PlayerEntity player) {
        return world != null && world.getBlockEntity(pos) == this && player.squaredDistanceTo(
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }
    @Override public boolean isValid(int slot, ItemStack stack) { return slot == 0; }
    @Override public int[] getAvailableSlots(Direction side) { return side == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOT; }
    @Override public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) { return isValid(slot, stack); }
    @Override public boolean canExtract(int slot, ItemStack stack, Direction dir) { return slot == 1 || slot == 2; }

    @Override public Text getDisplayName() { return Text.translatable("container.cheese.keg_barrel"); }
    @Nullable @Override public ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory playerInventory, PlayerEntity player) {
        return new KegBarrelScreenHandler(syncId, playerInventory, this, properties);
    }
}
