package com.modbc.blackclover.item;

import com.modbc.blackclover.entity.Element;
import com.modbc.blackclover.magic.SpellUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Destruidora de Demônios: enfraquece o alvo e, no clique direito, purifica e cura o portador. */
public class DemonDestroyerSword extends SwordItem {
    public DemonDestroyerSword(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        SpellUtil.stripBeneficial(target);
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel server) {
            SpellUtil.stripHarmful(player);
            player.clearFire();
            player.heal(6.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            server.sendParticles(Element.BLACK_DUST, player.getX(), player.getY() + 1, player.getZ(), 60, 0.5, 1.0, 0.5, 0.05);
            SpellUtil.sound(server, player, SoundEvents.TOTEM_USE, 0.6F, 1.6F);
        }
        player.getCooldowns().addCooldown(this, 200);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackclover.demon_destroyer_sword.1").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.blackclover.demon_destroyer_sword.2").withStyle(ChatFormatting.GRAY));
    }
}
