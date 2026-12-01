package net.supersnetwork.cheese;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ShearsItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.ResourceType;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.supersnetwork.cheese.block.CheeseWheelBlock;
import net.supersnetwork.cheese.block.KegBarrelBlock;
import net.supersnetwork.cheese.block.entity.KegBarrelBlockEntity;
import net.supersnetwork.cheese.keg.KegHeatTypes;
import net.supersnetwork.cheese.keg.KegRecipes;
import net.supersnetwork.cheese.screen.KegBarrelScreenHandler;

public class CheeseMod implements ModInitializer {
    public static final String MOD_ID = "cheese";

    public static final Block CHEESE_WHEEL = Registry.register(Registries.BLOCK, id("cheese_wheel"),
            new CheeseWheelBlock(FabricBlockSettings.create().mapColor(MapColor.ORANGE).strength(1.0f)
                    .sounds(BlockSoundGroup.WOOL).nonOpaque()));
    public static final Block KEG_BARREL = Registry.register(Registries.BLOCK, id("keg_barrel"),
            new KegBarrelBlock(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(2.5f)
                    .sounds(BlockSoundGroup.WOOD).nonOpaque()));

    public static final Item CHEESE = item("cheese", new Item(new FabricItemSettings().food(
            new FoodComponent.Builder().hunger(3).saturationModifier(0.5f).alwaysEdible().build())));
    public static final Item CHEESE_WAXED = item("cheese_waxed", new Item(new FabricItemSettings()));
    public static final Item CHEESE_TRIANGLE = item("cheese_triangle", new Item(new FabricItemSettings().food(
            new FoodComponent.Builder().hunger(5).saturationModifier(0.5f).alwaysEdible().build())));
    public static final Item CHEESE_CUTTER = item("cheese_cutter", new ShearsItem(new FabricItemSettings().maxDamage(250)));
    public static final Item CHEESE_WHEEL_ITEM = item("cheese_wheel", new BlockItem(CHEESE_WHEEL, new FabricItemSettings()));
    public static final Item KEG_BARREL_ITEM = item("keg_barrel", new BlockItem(KEG_BARREL, new FabricItemSettings()));

    public static final BlockEntityType<KegBarrelBlockEntity> KEG_BARREL_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("keg_barrel"),
            FabricBlockEntityTypeBuilder.create(KegBarrelBlockEntity::new, KEG_BARREL).build());
    public static final ScreenHandlerType<KegBarrelScreenHandler> KEG_BARREL_SCREEN = Registry.register(
            Registries.SCREEN_HANDLER, id("keg_barrel"),
            new ScreenHandlerType<>(KegBarrelScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }

    @Override
    public void onInitialize() {
        KegHeatTypes.initialize();
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new KegRecipes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
            entries.add(CHEESE);
            entries.add(CHEESE_WAXED);
            entries.add(CHEESE_TRIANGLE);
            entries.add(CHEESE_WHEEL_ITEM);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(KEG_BARREL_ITEM));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(CHEESE_CUTTER));
    }
}
