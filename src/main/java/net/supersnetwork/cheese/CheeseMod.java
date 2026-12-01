package net.supersnetwork.cheese;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ShearsItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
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
import java.util.function.Function;

public class CheeseMod implements ModInitializer {
    public static final String MOD_ID = "cheese";

    public static final Block CHEESE_WHEEL = block("cheese_wheel", CheeseWheelBlock::new,
            AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).strength(1.0f)
                    .sounds(BlockSoundGroup.WOOL).nonOpaque());
    public static final Block KEG_BARREL = block("keg_barrel", KegBarrelBlock::new,
            AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).strength(2.5f)
                    .sounds(BlockSoundGroup.WOOD).nonOpaque());

    public static final Item CHEESE = item("cheese", Item::new, new Item.Settings().food(
            new FoodComponent.Builder().nutrition(3).saturationModifier(0.5f).alwaysEdible().build()));
    public static final Item CHEESE_WAXED = item("cheese_waxed", Item::new, new Item.Settings());
    public static final Item CHEESE_TRIANGLE = item("cheese_triangle", Item::new, new Item.Settings().food(
            new FoodComponent.Builder().nutrition(5).saturationModifier(0.5f).alwaysEdible().build()));
    public static final Item CHEESE_CUTTER = item("cheese_cutter", ShearsItem::new, new Item.Settings().maxDamage(250));
    public static final Item CHEESE_WHEEL_ITEM = item("cheese_wheel", s -> new BlockItem(CHEESE_WHEEL, s), new Item.Settings());
    public static final Item KEG_BARREL_ITEM = item("keg_barrel", s -> new BlockItem(KEG_BARREL, s), new Item.Settings());

    public static final BlockEntityType<KegBarrelBlockEntity> KEG_BARREL_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("keg_barrel"),
            FabricBlockEntityTypeBuilder.create(KegBarrelBlockEntity::new, KEG_BARREL).build());
    public static final ScreenHandlerType<KegBarrelScreenHandler> KEG_BARREL_SCREEN = Registry.register(
            Registries.SCREEN_HANDLER, id("keg_barrel"),
            new ScreenHandlerType<>(KegBarrelScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    private static Block block(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, id(name));
        return Registry.register(Registries.BLOCK, id(name), factory.apply(settings.registryKey(key)));
    }

    private static Item item(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id(name));
        return Registry.register(Registries.ITEM, id(name), factory.apply(settings.registryKey(key)));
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
