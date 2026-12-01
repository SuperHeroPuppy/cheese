package net.supersnetwork.cheese.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.supersnetwork.cheese.CheeseMod;
import net.supersnetwork.cheese.keg.KegHeatTypes;

public class KegBarrelScreenHandler extends ScreenHandler {
    private final Inventory inventory;
    private final PropertyDelegate properties;

    public KegBarrelScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(3), new ArrayPropertyDelegate(5));
    }

    public KegBarrelScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate properties) {
        super(CheeseMod.KEG_BARREL_SCREEN, syncId);
        checkSize(inventory, 3);
        checkDataCount(properties, 5);
        this.inventory = inventory;
        this.properties = properties;
        inventory.onOpen(playerInventory.player);

        addSlot(new Slot(inventory, 0, 49, 26) {
            @Override public boolean canInsert(ItemStack stack) { return true; }
        });
        addSlot(new Slot(inventory, 1, 109, 26) {
            @Override public boolean canInsert(ItemStack stack) { return false; }
        });
        addSlot(new Slot(inventory, 2, 109, 49) {
            @Override public boolean canInsert(ItemStack stack) { return false; }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + (row + 1) * 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
        addProperties(properties);
    }

    public int progress() { return (properties.get(0) & 0xffff) | ((properties.get(1) & 0xffff) << 16); }
    public int maxProgress() { return (properties.get(2) & 0xffff) | ((properties.get(3) & 0xffff) << 16); }
    public KegHeatTypes.HeatType heatType() { return KegHeatTypes.fromIndex(properties.get(4)); }

    @Override
    public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasStack()) return ItemStack.EMPTY;
        ItemStack original = slot.getStack();
        ItemStack copy = original.copy();
        if (slotIndex < 3) {
            if (!insertItem(original, 3, 39, true)) return ItemStack.EMPTY;
        } else if (inventory.isValid(0, original)) {
            if (!insertItem(original, 0, 1, false)) return ItemStack.EMPTY;
        } else if (slotIndex < 30) {
            if (!insertItem(original, 30, 39, false)) return ItemStack.EMPTY;
        } else if (!insertItem(original, 3, 30, false)) {
            return ItemStack.EMPTY;
        }
        if (original.isEmpty()) slot.setStack(ItemStack.EMPTY);
        else slot.markDirty();
        if (original.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTakeItem(player, original);
        return copy;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        inventory.onClose(player);
    }
}
