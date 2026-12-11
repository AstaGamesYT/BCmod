package com.modbc.blackclover;

import com.modbc.blackclover.mana.ManaEvents;
import com.modbc.blackclover.network.ModNetwork;
import com.modbc.blackclover.registry.ModBlocks;
import com.modbc.blackclover.registry.ModCreativeTab;
import com.modbc.blackclover.registry.ModEntities;
import com.modbc.blackclover.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BlackCloverMod.MODID)
public class BlackCloverMod {
    public static final String MODID = "blackclover";

    public BlackCloverMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTab.TABS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(ManaEvents::registerCapabilities);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
