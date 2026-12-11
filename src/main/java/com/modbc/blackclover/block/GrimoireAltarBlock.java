package com.modbc.blackclover.block;

import com.modbc.blackclover.item.GrimoireAttribute;
import com.modbc.blackclover.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Torre do Grimório: use um Grimório em Branco nela e um grimório de atributo aleatório "escolhe" você.
 */
public class GrimoireAltarBlock extends Block {
    public GrimoireAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModItems.BLANK_GRIMOIRE.get())) {
            if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
                player.displayClientMessage(Component.translatable("msg.blackclover.altar_hint").withStyle(ChatFormatting.GOLD), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (!player.getAbilities().instabuild) held.shrink(1);

        GrimoireAttribute attribute = GrimoireAttribute.random(level.random);
        ItemStack grimoire = new ItemStack(attribute.item());
        if (!player.getInventory().add(grimoire)) player.drop(grimoire, false);

        if (level instanceof ServerLevel server) {
            double x = pos.getX() + 0.5, y = pos.getY() + 1.2, z = pos.getZ() + 0.5;
            server.sendParticles(ParticleTypes.ENCHANT, x, y + 0.5, z, 150, 0.6, 1.0, 0.6, 1.0);
            server.sendParticles(ParticleTypes.END_ROD, x, y, z, 40, 0.3, 0.8, 0.3, 0.05);
            if (attribute == GrimoireAttribute.ANTI_MAGIC) {
                server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 80, 0.5, 1.0, 0.5, 0.05);
                level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
        }
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0F, 0.8F);

        player.displayClientMessage(Component.translatable("msg.blackclover.chosen", attribute.displayName())
                .withStyle(ChatFormatting.GOLD), false);
        return InteractionResult.CONSUME;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.ENCHANT,
                    pos.getX() + random.nextDouble(), pos.getY() + 1.3, pos.getZ() + random.nextDouble(),
                    (random.nextDouble() - 0.5) * 0.5, -0.4, (random.nextDouble() - 0.5) * 0.5);
        }
    }
}
