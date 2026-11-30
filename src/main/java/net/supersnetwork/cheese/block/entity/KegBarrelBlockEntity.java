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
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.supersnetwork.cheese.CheeseMod;
import net.supersnetwork.cheese.block.KegBarrelBlock;
import net.supersnetwork.cheese.screen.KegBarrelScreenHandler;
import org.jetbrains.annotations.Nullable;

public class KegBarrelBlockEntity extends BlockEntity implements SidedInventory, NamedScreenHandlerFactory {
    // Fifteen real-time minutes at Minecraft's normal 20 ticks per second.
    public static final int COOK_TIME = 15 * 60 * 20;
    private static final TagKey<Block> HEAT_SOURCE = TagKey.of(RegistryKeys.BLOCK, CheeseMod.id("keg_heat_source"));
    private static final TagKey<Block> SOUL_HEAT = TagKey.of(RegistryKeys.BLOCK, CheeseMod.id("keg_heat_soul"));
    private static final int[] INPUT_SLOT = {0};
    private static final int[] OUTPUT_SLOTS = {1, 2};

    private final DefaultedList<ItemStack> stacks = DefaultedList.ofSize(3, ItemStack.EMPTY);
    private int progress;
    private boolean heated;
    private boolean soul;

    private final PropertyDelegate properties = new PropertyDelegate() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> COOK_TIME;
                case 2 -> heated ? 1 : 0;
                case 3 -> soul ? 1 : 0;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            if (index == 0) progress = value;
            else if (index == 2) heated = value != 0;
            else if (index == 3) soul = value != 0;
        }
        @Override public int size() { return 4; }
    };

    public KegBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(CheeseMod.KEG_BARREL_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, KegBarrelBlockEntity keg) {
        if (world.isClient) return;
        BlockState below = world.getBlockState(pos.down());
        boolean campfire = below.getBlock() instanceof CampfireBlock;
        boolean lit = !campfire || below.get(Properties.LIT);
        boolean heated = below.isIn(HEAT_SOURCE) && lit;
        boolean soul = heated && below.isIn(SOUL_HEAT);

        if (state.get(KegBarrelBlock.CAMPFIRE) != campfire) {
            world.setBlockState(pos, state.with(KegBarrelBlock.CAMPFIRE, campfire), Block.NOTIFY_LISTENERS);
        }
        if (keg.heated != heated || keg.soul != soul) {
            keg.heated = heated;
            keg.soul = soul;
            keg.markDirty();
        }

        ItemStack input = keg.stacks.get(0);
        boolean canCook = heated && input.isOf(Items.MILK_BUCKET)
                && canAdd(keg.stacks.get(1), Items.BUCKET.getDefaultStack())
                && canAdd(keg.stacks.get(2), CheeseMod.CHEESE.getDefaultStack());
        if (!canCook) {
            if (keg.progress != 0) {
                keg.progress = 0;
                keg.markDirty();
            }
            return;
        }
        keg.progress++;
        if (keg.progress >= COOK_TIME) {
            input.decrement(1);
            add(keg.stacks, 1, Items.BUCKET.getDefaultStack());
            add(keg.stacks, 2, CheeseMod.CHEESE.getDefaultStack());
            keg.progress = 0;
        }
        keg.markDirty();
    }

    private static boolean canAdd(ItemStack slot, ItemStack output) {
        return slot.isEmpty() || (ItemStack.areItemsAndComponentsEqual(slot, output) && slot.getCount() < slot.getMaxCount());
    }

    private static void add(DefaultedList<ItemStack> stacks, int index, ItemStack output) {
        if (stacks.get(index).isEmpty()) stacks.set(index, output.copy());
        else stacks.get(index).increment(output.getCount());
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        Inventories.readData(view, stacks);
        progress = view.getInt("Progress", 0);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        Inventories.writeData(view, stacks);
        view.putInt("Progress", progress);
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
    @Override public boolean isValid(int slot, ItemStack stack) { return slot == 0 && stack.isOf(Items.MILK_BUCKET); }
    @Override public int[] getAvailableSlots(Direction side) { return side == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOT; }
    @Override public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) { return isValid(slot, stack); }
    @Override public boolean canExtract(int slot, ItemStack stack, Direction dir) { return slot == 1 || slot == 2; }

    @Override public Text getDisplayName() { return Text.translatable("container.cheese.keg_barrel"); }
    @Nullable @Override public ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory playerInventory, PlayerEntity player) {
        return new KegBarrelScreenHandler(syncId, playerInventory, this, properties);
    }
}
