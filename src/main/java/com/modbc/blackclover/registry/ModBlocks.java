package com.modbc.blackclover.registry;

import com.modbc.blackclover.BlackCloverMod;
import com.modbc.blackclover.block.GrimoireAltarBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BlackCloverMod.MODID);

    public static final RegistryObject<Block> MANA_ORE = BLOCKS.register("mana_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE)
                    .lightLevel(s -> 4), UniformInt.of(3, 7)));

    public static final RegistryObject<Block> DEEPSLATE_MANA_ORE = BLOCKS.register("deepslate_mana_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_DIAMOND_ORE)
                    .lightLevel(s -> 4), UniformInt.of(3, 7)));

    public static final RegistryObject<Block> GRIMOIRE_ALTAR = BLOCKS.register("grimoire_altar",
            () -> new GrimoireAltarBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BRICKS)
                    .strength(5.0F, 1200.0F).lightLevel(s -> 12)));

    private ModBlocks() {}
}
