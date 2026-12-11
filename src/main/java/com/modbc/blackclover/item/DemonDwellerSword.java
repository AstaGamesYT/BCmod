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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Habitante de Demônios: espada fina e rápida. Clique direito = investida cortante. */
public class DemonDwellerSword extends SwordItem {
    public DemonDwellerSword(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        SpellUtil.stripBeneficial(target);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp && level instanceof ServerLevel server) {
            SpellUtil.beam(server, sp, 7, false, 10.0F, Element.BLACK_DUST, SpellUtil::stripBeneficial);
            Vec3 look = sp.getLookAngle();
            sp.setDeltaMovement(look.x * 2.2, 0.25, look.z * 2.2);
            sp.hurtMarked = true;
            sp.fallDistance = 0;
            SpellUtil.sound(server, sp, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.3F);
            stack.hurtAndBreak(1, sp, e -> e.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackclover.demon_dweller_sword.1").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.blackclover.demon_dweller_sword.2").withStyle(ChatFormatting.GRAY));
    }
}
