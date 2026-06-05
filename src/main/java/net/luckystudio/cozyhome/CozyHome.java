package net.luckystudio.cozyhome;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.components.ModDataComponents;
import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.item.ModItemGroups;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.screen.ModScreenHandlers;
import net.luckystudio.cozyhome.util.ModFlammableBlocks;
import net.luckystudio.cozyhome.util.ModFuels;
import net.luckystudio.cozyhome.util.ModSoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerProfession;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.registry.RegistryKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CozyHome.MOD_ID)
public class CozyHome {
    public static final String MOD_ID = "cozyhome";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CozyHome(IEventBus modEventBus) {
        // Do not touch the registration classes here. Their static fields construct Blocks/Items,
        // and NeoForge must only create those during the matching RegisterEvent.
        modEventBus.addListener(this::registerContent);
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.addListener(this::addVillagerTrades);
        NeoForge.EVENT_BUS.addListener(this::addWanderingTraderTrades);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            CozyHomeClient.init(modEventBus);
        }
    }


    private void registerContent(RegisterEvent event) {
        if (event.getRegistryKey().equals(RegistryKeys.BLOCK)) {
            ModBlocks.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.ITEM)) {
            ModItems.onRegister(event);
            ModBlocks.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.ENTITY_TYPE)) {
            ModEntities.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.BLOCK_ENTITY_TYPE)) {
            ModBlockEntityTypes.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.ITEM_GROUP)) {
            ModItemGroups.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.SCREEN_HANDLER)) {
            ModScreenHandlers.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.SOUND_EVENT)) {
            ModSoundEvents.onRegister(event);
        }
        if (event.getRegistryKey().equals(RegistryKeys.DATA_COMPONENT_TYPE)) {
            ModDataComponents.onRegister(event);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModFuels.registerFuels();
            ModFlammableBlocks.registerFlammables();
        });
    }

    private void addVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            event.getTrades().get(5).add((entity, random) -> new TradeOffer(
                    new TradedItem(Items.EMERALD, 26),
                    new ItemStack(ModBlocks.TELESCOPE, 1),
                    2,
                    5,
                    0.5f));
        }
    }

    private void addWanderingTraderTrades(WandererTradesEvent event) {
        event.getGenericTrades().add((entity, random) -> new TradeOffer(
                new TradedItem(Items.EMERALD, 6),
                new ItemStack(ModItems.TRADER_CUSHION, 1),
                8,
                5,
                0.5f));
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
