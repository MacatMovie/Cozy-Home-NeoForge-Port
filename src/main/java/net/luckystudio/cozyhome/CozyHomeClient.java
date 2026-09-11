package net.luckystudio.cozyhome;

import java.util.function.Supplier;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.luckystudio.cozyhome.item.renderer.WallClockItemRenderer;
import net.luckystudio.cozyhome.item.renderer.SofaItemRenderer;
import net.luckystudio.cozyhome.item.renderer.ChairItemRenderer;
import net.luckystudio.cozyhome.item.renderer.BathtubItemRenderer;
import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.component.type.DyedColorComponent;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockModel;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.QuartzGrandfatherClockDialModel;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockModel;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterScreen;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerScreen;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairModel;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchCushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaCushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaModel;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeModel;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.entity.custom.SeatRenderer;
import net.luckystudio.cozyhome.entity.model.CushionModel;
import net.luckystudio.cozyhome.entity.model.SeatEntityModel;
import net.luckystudio.cozyhome.screen.ModScreenHandlers;
import net.luckystudio.cozyhome.util.ModModelPredicates;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public class CozyHomeClient {
    public static void init(IEventBus modEventBus) {
        ModEntityModelLayers.registerEntityModelLayers();
        modEventBus.addListener(CozyHomeClient::clientSetup);
        modEventBus.addListener(CozyHomeClient::registerMenuScreens);
        modEventBus.addListener(CozyHomeClient::registerRenderers);
        modEventBus.addListener(CozyHomeClient::registerLayerDefinitions);
        modEventBus.addListener(CozyHomeClient::registerClientExtensions);
        modEventBus.addListener(CozyHomeClient::registerBlockColors);
        modEventBus.addListener(CozyHomeClient::registerItemColors);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ModModelPredicates::registerModelPredicates);
    }

    private static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModScreenHandlers.STORAGE_COUNTER_SCREEN_HANDLER, StorageCounterScreen::new);
        event.register(ModScreenHandlers.DRAWER_SCREEN_HANDLER, DrawerScreen::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SEAT_ENTITY, SeatRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.TELESCOPE_BLOCK_ENTITY, TelescopeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.SOFA_BLOCK_ENTITY, SofaBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.COUCH_BLOCK_ENTITY, CouchBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.CHAIR_BLOCK_ENTITY, ChairBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.GRANDFATHER_CLOCK_BLOCK_ENTITY, GrandfatherClockBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.WALL_CLOCK_BLOCK_ENTITY, WallClockBlockEntityRenderer::new);
    }

    private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModEntityModelLayers.SEAT, SeatEntityModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.TELESCOPE, TelescopeModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.SOFA, SofaModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.SOFA_CUSHION, SofaCushionModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.COUCH_CUSHION, CouchCushionModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.CHAIR, ChairModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.CUSHION, CushionModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.GRANDFATHER_CLOCK, GrandfatherClockModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.QUARTZ_GRANDFATHER_CLOCK_DIAL, QuartzGrandfatherClockDialModel::getTexturedModelData);
        event.registerLayerDefinition(ModEntityModelLayers.WALL_CLOCK, WallClockModel::getTexturedModelData);
    }



    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, view, pos, tintIndex) -> {
                    if (tintIndex != 0 || view == null || pos == null) {
                        return -1;
                    }
                    return ModBlockUtilities.getColorFromContainsState(state, view, pos);
                },
                ModBlocks.OAK_SINK_COUNTER,
                ModBlocks.SPRUCE_SINK_COUNTER,
                ModBlocks.BIRCH_SINK_COUNTER,
                ModBlocks.JUNGLE_SINK_COUNTER,
                ModBlocks.ACACIA_SINK_COUNTER,
                ModBlocks.DARK_OAK_SINK_COUNTER,
                ModBlocks.MANGROVE_SINK_COUNTER,
                ModBlocks.CHERRY_SINK_COUNTER,
                ModBlocks.BAMBOO_SINK_COUNTER,
                ModBlocks.CRIMSON_SINK_COUNTER,
                ModBlocks.WARPED_SINK_COUNTER,
                ModBlocks.QUARTZ_SINK_COUNTER,
                ModBlocks.STONE_BRICK_SINK,
                ModBlocks.MOSSY_STONE_BRICK_SINK,
                ModBlocks.GRANITE_SINK,
                ModBlocks.DIORITE_SINK,
                ModBlocks.ANDESITE_SINK,
                ModBlocks.DEEPSLATE_SINK,
                ModBlocks.CALCITE_SINK,
                ModBlocks.TUFF_SINK,
                ModBlocks.BRICK_SINK,
                ModBlocks.MUD_SINK,
                ModBlocks.SANDSTONE_SINK,
                ModBlocks.RED_SANDSTONE_SINK,
                ModBlocks.PRISMARINE_SINK,
                ModBlocks.NETHER_BRICK_SINK,
                ModBlocks.RED_NETHER_BRICK_SINK,
                ModBlocks.BLACKSTONE_SINK,
                ModBlocks.ENDSTONE_SINK,
                ModBlocks.PURPUR_SINK,
                ModBlocks.IRON_SINK,
                ModBlocks.GOLD_SINK,
                ModBlocks.STONE_BRICK_BATHTUB,
                ModBlocks.MOSSY_STONE_BRICK_BATHTUB,
                ModBlocks.GRANITE_BATHTUB,
                ModBlocks.DIORITE_BATHTUB,
                ModBlocks.ANDESITE_BATHTUB,
                ModBlocks.DEEPSLATE_BATHTUB,
                ModBlocks.CALCITE_BATHTUB,
                ModBlocks.TUFF_BATHTUB,
                ModBlocks.BRICK_BATHTUB,
                ModBlocks.MUD_BATHTUB,
                ModBlocks.SANDSTONE_BATHTUB,
                ModBlocks.RED_SANDSTONE_BATHTUB,
                ModBlocks.PRISMARINE_BATHTUB,
                ModBlocks.NETHER_BRICK_BATHTUB,
                ModBlocks.RED_NETHER_BRICK_BATHTUB,
                ModBlocks.BLACKSTONE_BATHTUB,
                ModBlocks.ENDSTONE_BATHTUB,
                ModBlocks.PURPUR_BATHTUB,
                ModBlocks.IRON_BATHTUB,
                ModBlocks.GOLD_BATHTUB,
                ModBlocks.STONE_BRICK_FOUNTAIN,
                ModBlocks.MOSSY_STONE_BRICK_FOUNTAIN,
                ModBlocks.GRANITE_FOUNTAIN,
                ModBlocks.DIORITE_FOUNTAIN,
                ModBlocks.ANDESITE_FOUNTAIN,
                ModBlocks.DEEPSLATE_FOUNTAIN,
                ModBlocks.CALCITE_FOUNTAIN,
                ModBlocks.TUFF_FOUNTAIN,
                ModBlocks.BRICK_FOUNTAIN,
                ModBlocks.MUD_FOUNTAIN,
                ModBlocks.SANDSTONE_FOUNTAIN,
                ModBlocks.RED_SANDSTONE_FOUNTAIN,
                ModBlocks.PRISMARINE_FOUNTAIN,
                ModBlocks.NETHER_BRICK_FOUNTAIN,
                ModBlocks.RED_NETHER_BRICK_FOUNTAIN,
                ModBlocks.BLACKSTONE_FOUNTAIN,
                ModBlocks.ENDSTONE_FOUNTAIN,
                ModBlocks.PURPUR_FOUNTAIN,
                ModBlocks.STONE_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.MOSSY_STONE_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.GRANITE_FOUNTAIN_SPOUT,
                ModBlocks.DIORITE_FOUNTAIN_SPOUT,
                ModBlocks.ANDESITE_FOUNTAIN_SPOUT,
                ModBlocks.DEEPSLATE_FOUNTAIN_SPOUT,
                ModBlocks.CALCITE_FOUNTAIN_SPOUT,
                ModBlocks.TUFF_FOUNTAIN_SPOUT,
                ModBlocks.BRICK_FOUNTAIN_SPOUT,
                ModBlocks.MUD_FOUNTAIN_SPOUT,
                ModBlocks.SANDSTONE_FOUNTAIN_SPOUT,
                ModBlocks.RED_SANDSTONE_FOUNTAIN_SPOUT,
                ModBlocks.PRISMARINE_FOUNTAIN_SPOUT,
                ModBlocks.NETHER_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.RED_NETHER_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.BLACKSTONE_FOUNTAIN_SPOUT,
                ModBlocks.ENDSTONE_FOUNTAIN_SPOUT,
                ModBlocks.PURPUR_FOUNTAIN_SPOUT,
                ModBlocks.FALLING_LIQUID);

        event.register((state, view, pos, tintIndex) -> {
                    if (tintIndex != 0 || view == null || pos == null) {
                        return -1;
                    }
                    return ModColorHandler.getBlockColor(view.getBlockEntity(pos), -17170434);
                },
                ModBlocks.OAK_COUCH,
                ModBlocks.SPRUCE_COUCH,
                ModBlocks.BIRCH_COUCH,
                ModBlocks.JUNGLE_COUCH,
                ModBlocks.ACACIA_COUCH,
                ModBlocks.DARK_OAK_COUCH,
                ModBlocks.MANGROVE_COUCH,
                ModBlocks.CHERRY_COUCH,
                ModBlocks.BAMBOO_COUCH,
                ModBlocks.CRIMSON_COUCH,
                ModBlocks.WARPED_COUCH,
                ModBlocks.QUARTZ_COUCH,
                ModBlocks.OAK_LAMP,
                ModBlocks.SPRUCE_LAMP,
                ModBlocks.BIRCH_LAMP,
                ModBlocks.JUNGLE_LAMP,
                ModBlocks.ACACIA_LAMP,
                ModBlocks.DARK_OAK_LAMP,
                ModBlocks.MANGROVE_LAMP,
                ModBlocks.CHERRY_LAMP,
                ModBlocks.BAMBOO_LAMP,
                ModBlocks.CRIMSON_LAMP,
                ModBlocks.WARPED_LAMP,
                ModBlocks.IRON_LAMP,
                ModBlocks.GLASS_LAMP,
                ModBlocks.UNDEAD_LAMP,
                ModBlocks.OMINOUS_LAMP);

        event.register((state, view, pos, tintIndex) -> {
                    if (tintIndex != 0 || view == null || pos == null) return -1;
                    return ModColorHandler.getBlockColor(view.getBlockEntity(pos), -393218);
                }, ModBlocks.TENT);
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 1 ? DyedColorComponent.getColor(stack, -393218) : -1,
                ModItems.PAINT_BRUSH);

        event.register((stack, tintIndex) -> tintIndex == 0 ? DyedColorComponent.getColor(stack, -17170434) : -1,
                ModItems.CUSHION,
                ModBlocks.OAK_COUCH.asItem(),
                ModBlocks.SPRUCE_COUCH.asItem(),
                ModBlocks.BIRCH_COUCH.asItem(),
                ModBlocks.JUNGLE_COUCH.asItem(),
                ModBlocks.ACACIA_COUCH.asItem(),
                ModBlocks.DARK_OAK_COUCH.asItem(),
                ModBlocks.MANGROVE_COUCH.asItem(),
                ModBlocks.CHERRY_COUCH.asItem(),
                ModBlocks.BAMBOO_COUCH.asItem(),
                ModBlocks.CRIMSON_COUCH.asItem(),
                ModBlocks.WARPED_COUCH.asItem(),
                ModBlocks.QUARTZ_COUCH.asItem(),
                ModBlocks.OAK_LAMP.asItem(),
                ModBlocks.SPRUCE_LAMP.asItem(),
                ModBlocks.BIRCH_LAMP.asItem(),
                ModBlocks.JUNGLE_LAMP.asItem(),
                ModBlocks.ACACIA_LAMP.asItem(),
                ModBlocks.DARK_OAK_LAMP.asItem(),
                ModBlocks.MANGROVE_LAMP.asItem(),
                ModBlocks.CHERRY_LAMP.asItem(),
                ModBlocks.BAMBOO_LAMP.asItem(),
                ModBlocks.CRIMSON_LAMP.asItem(),
                ModBlocks.WARPED_LAMP.asItem(),
                ModBlocks.IRON_LAMP.asItem(),
                ModBlocks.GLASS_LAMP.asItem(),
                ModBlocks.UNDEAD_LAMP.asItem(),
                ModBlocks.OMINOUS_LAMP.asItem());

        event.register((stack, tintIndex) -> tintIndex == 0 ? DyedColorComponent.getColor(stack, -393218) : -1,
                ModBlocks.TENT.asItem());
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new ItemRendererExtension(ChairItemRenderer::new),
                ModBlocks.OAK_CHAIR.asItem(),
                ModBlocks.SPRUCE_CHAIR.asItem(),
                ModBlocks.BIRCH_CHAIR.asItem(),
                ModBlocks.JUNGLE_CHAIR.asItem(),
                ModBlocks.ACACIA_CHAIR.asItem(),
                ModBlocks.DARK_OAK_CHAIR.asItem(),
                ModBlocks.MANGROVE_CHAIR.asItem(),
                ModBlocks.CHERRY_CHAIR.asItem(),
                ModBlocks.BAMBOO_CHAIR.asItem(),
                ModBlocks.CRIMSON_CHAIR.asItem(),
                ModBlocks.WARPED_CHAIR.asItem(),
                ModBlocks.QUARTZ_CHAIR.asItem(),
                ModBlocks.IRON_CHAIR.asItem(),
                ModBlocks.GLASS_CHAIR.asItem(),
                ModBlocks.UNDEAD_CHAIR.asItem(),
                ModBlocks.OMINOUS_CHAIR.asItem());

        event.registerItem(new ItemRendererExtension(SofaItemRenderer::new),
                ModBlocks.OAK_SOFA.asItem(),
                ModBlocks.SPRUCE_SOFA.asItem(),
                ModBlocks.BIRCH_SOFA.asItem(),
                ModBlocks.JUNGLE_SOFA.asItem(),
                ModBlocks.ACACIA_SOFA.asItem(),
                ModBlocks.DARK_OAK_SOFA.asItem(),
                ModBlocks.MANGROVE_SOFA.asItem(),
                ModBlocks.CHERRY_SOFA.asItem(),
                ModBlocks.BAMBOO_SOFA.asItem(),
                ModBlocks.CRIMSON_SOFA.asItem(),
                ModBlocks.WARPED_SOFA.asItem(),
                ModBlocks.QUARTZ_SOFA.asItem());

        event.registerItem(new ItemRendererExtension(WallClockItemRenderer::new),
                ModBlocks.OAK_WALL_CLOCK.asItem(),
                ModBlocks.SPRUCE_WALL_CLOCK.asItem(),
                ModBlocks.BIRCH_WALL_CLOCK.asItem(),
                ModBlocks.JUNGLE_WALL_CLOCK.asItem(),
                ModBlocks.ACACIA_WALL_CLOCK.asItem(),
                ModBlocks.DARK_OAK_WALL_CLOCK.asItem(),
                ModBlocks.MANGROVE_WALL_CLOCK.asItem(),
                ModBlocks.CHERRY_WALL_CLOCK.asItem(),
                ModBlocks.BAMBOO_WALL_CLOCK.asItem(),
                ModBlocks.CRIMSON_WALL_CLOCK.asItem(),
                ModBlocks.WARPED_WALL_CLOCK.asItem(),
                ModBlocks.IRON_WALL_CLOCK.asItem(),
                ModBlocks.GLASS_WALL_CLOCK.asItem(),
                ModBlocks.UNDEAD_WALL_CLOCK.asItem(),
                ModBlocks.OMINOUS_WALL_CLOCK.asItem());

        event.registerItem(new ItemRendererExtension(BathtubItemRenderer::new),
                ModBlocks.STONE_BRICK_BATHTUB.asItem(),
                ModBlocks.MOSSY_STONE_BRICK_BATHTUB.asItem(),
                ModBlocks.GRANITE_BATHTUB.asItem(),
                ModBlocks.DIORITE_BATHTUB.asItem(),
                ModBlocks.ANDESITE_BATHTUB.asItem(),
                ModBlocks.DEEPSLATE_BATHTUB.asItem(),
                ModBlocks.CALCITE_BATHTUB.asItem(),
                ModBlocks.TUFF_BATHTUB.asItem(),
                ModBlocks.BRICK_BATHTUB.asItem(),
                ModBlocks.MUD_BATHTUB.asItem(),
                ModBlocks.SANDSTONE_BATHTUB.asItem(),
                ModBlocks.RED_SANDSTONE_BATHTUB.asItem(),
                ModBlocks.PRISMARINE_BATHTUB.asItem(),
                ModBlocks.NETHER_BRICK_BATHTUB.asItem(),
                ModBlocks.RED_NETHER_BRICK_BATHTUB.asItem(),
                ModBlocks.BLACKSTONE_BATHTUB.asItem(),
                ModBlocks.ENDSTONE_BATHTUB.asItem(),
                ModBlocks.PURPUR_BATHTUB.asItem(),
                ModBlocks.IRON_BATHTUB.asItem(),
                ModBlocks.GOLD_BATHTUB.asItem());
    }

    private static class ItemRendererExtension implements IClientItemExtensions {
        private final Supplier<BuiltinModelItemRenderer> rendererFactory;
        private BuiltinModelItemRenderer renderer;

        private ItemRendererExtension(Supplier<BuiltinModelItemRenderer> rendererFactory) {
            this.rendererFactory = rendererFactory;
        }

        @Override
        public BuiltinModelItemRenderer getCustomRenderer() {
            if (this.renderer == null) {
                this.renderer = this.rendererFactory.get();
            }
            return this.renderer;
        }
    }

}
