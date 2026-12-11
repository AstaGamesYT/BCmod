package com.modbc.blackclover.item;

import com.modbc.blackclover.entity.Element;
import com.modbc.blackclover.magic.SpellUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Matadora de Demônios: a espadona do Asta. Anula magias e corta à distância. */
public class DemonSlayerSword extends SwordItem {
    public DemonSlayerSword(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        SpellUtil.stripBeneficial(target);
        if (SpellUtil.isMagical(target) && attacker instanceof Player p) {
            target.invulnerableTime = 0;
            target.hurt(target.damageSources().playerAttack(p), 6.0F);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp && level instanceof ServerLevel server) {
            SpellUtil.shoot(server, sp, Element.ANTI, 10.0F, 2.0F);
            SpellUtil.sound(server, sp, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
            if (!sp.getAbilities().instabuild) sp.causeFoodExhaustion(4.0F);
            stack.hurtAndBreak(2, sp, e -> e.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackclover.demon_slayer_sword.1").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.blackclover.demon_slayer_sword.2").withStyle(ChatFormatting.GRAY));
    }
}
