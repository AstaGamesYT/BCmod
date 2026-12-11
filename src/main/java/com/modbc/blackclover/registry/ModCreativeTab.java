package com.modbc.blackclover.registry;

import com.modbc.blackclover.BlackCloverMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BlackCloverMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.blackclover"))
            .icon(() -> new ItemStack(ModItems.ANTI_MAGIC_GRIMOIRE.get()))
            .displayItems((params, out) -> {
                out.accept(ModItems.FIRE_GRIMOIRE.get());
                out.accept(ModItems.WIND_GRIMOIRE.get());
                out.accept(ModItems.WATER_GRIMOIRE.get());
                out.accept(ModItems.LIGHTNING_GRIMOIRE.get());
                out.accept(ModItems.SPATIAL_GRIMOIRE.get());
                out.accept(ModItems.DARK_GRIMOIRE.get());
                out.accept(ModItems.ANTI_MAGIC_GRIMOIRE.get());
                out.accept(ModItems.BLANK_GRIMOIRE.get());
                out.accept(ModItems.DEMON_SLAYER_SWORD.get());
                out.accept(ModItems.DEMON_DWELLER_SWORD.get());
                out.accept(ModItems.DEMON_DESTROYER_SWORD.get());
                out.accept(ModItems.YAMI_KATANA.get());
                out.accept(ModItems.BLACK_BULL_ROBE.get());
                out.accept(ModItems.MANA_POTION.get());
                out.accept(ModItems.MANA_CRYSTAL.get());
                out.accept(ModItems.MANA_ORE.get());
                out.accept(ModItems.DEEPSLATE_MANA_ORE.get());
                out.accept(ModItems.GRIMOIRE_ALTAR.get());
            })
            .build());

    private ModCreativeTab() {}
}
