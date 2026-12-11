package com.modbc.blackclover.item;

import com.modbc.blackclover.magic.Spell;
import com.modbc.blackclover.mana.Mana;
import com.modbc.blackclover.mana.ManaEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Grimório: clique direito lança a magia selecionada; Shift + clique direito troca de magia.
 * Cada magia tem sua própria recarga, guardada no NBT do item.
 */
public class GrimoireItem extends Item {
    private static final String TAG_SELECTED = "SelectedSpell";
    private static final String TAG_COOLDOWN = "Cooldown_";

    private final GrimoireAttribute attribute;

    public GrimoireItem(GrimoireAttribute attribute, Properties properties) {
        super(properties);
        this.attribute = attribute;
    }

    public GrimoireAttribute getAttribute() { return attribute; }

    public static int getSelectedIndex(ItemStack stack, int size) {
        CompoundTag tag = stack.getTag();
        int idx = tag == null ? 0 : tag.getInt(TAG_SELECTED);
        return Mth.clamp(idx, 0, size - 1);
    }

    public Spell getSelectedSpell(ItemStack stack) {
        List<Spell> spells = attribute.spells();
        return spells.get(getSelectedIndex(stack, spells.size()));
    }

    /** Ticks restantes de recarga da magia (0 = pronta). */
    public static long cooldownLeft(ItemStack stack, Spell spell, long gameTime) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return 0;
        return Math.max(0, tag.getLong(TAG_COOLDOWN + spell.id()) - gameTime);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        List<Spell> spells = attribute.spells();

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                int next = (getSelectedIndex(stack, spells.size()) + 1) % spells.size();
                stack.getOrCreateTag().putInt(TAG_SELECTED, next);
                player.displayClientMessage(Component.translatable("msg.blackclover.selected",
                        spells.get(next).displayName().copy().withStyle(attribute.color())), true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (level.isClientSide || !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel server)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        Spell spell = getSelectedSpell(stack);
        long now = level.getGameTime();
        long left = cooldownLeft(stack, spell, now);
        if (left > 0) {
            sp.displayClientMessage(Component.translatable("msg.blackclover.cooldown",
                    spell.displayName(), String.format("%.1f", left / 20.0)).withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }

        boolean creative = sp.getAbilities().instabuild;

        if (attribute.usesMana()) {
            Mana mana = ManaEvents.get(sp);
            if (mana == null) return InteractionResultHolder.fail(stack);
            if (!creative && mana.get() < spell.manaCost()) {
                sp.displayClientMessage(Component.translatable("msg.blackclover.no_mana", spell.manaCost())
                        .withStyle(ChatFormatting.BLUE), true);
                return InteractionResultHolder.fail(stack);
            }
            if (!spell.action().cast(server, sp)) return InteractionResultHolder.fail(stack);
            if (!creative) mana.consume(spell.manaCost());
            mana.train(spell.manaCost() * 0.02F);
            ManaEvents.sync(sp);
        } else {
            // Antimagia: não usa mana, cansa o corpo (fome).
            if (!creative && sp.getFoodData().getFoodLevel() <= 6) {
                sp.displayClientMessage(Component.translatable("msg.blackclover.exhausted")
                        .withStyle(ChatFormatting.DARK_RED), true);
                return InteractionResultHolder.fail(stack);
            }
            if (!spell.action().cast(server, sp)) return InteractionResultHolder.fail(stack);
            if (!creative) sp.causeFoodExhaustion(spell.hungerCost());
        }

        stack.getOrCreateTag().putLong(TAG_COOLDOWN + spell.id(), now + spell.cooldown());
        sp.swing(hand, true);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return attribute.leaves() >= 4;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(attribute.displayName());
        tooltip.add(Component.translatable("tooltip.blackclover.leaves", attribute.leaves()).withStyle(ChatFormatting.GOLD));
        List<Spell> spells = attribute.spells();
        int selected = getSelectedIndex(stack, spells.size());
        for (int i = 0; i < spells.size(); i++) {
            Spell s = spells.get(i);
            Component cost = attribute.usesMana()
                    ? Component.translatable("tooltip.blackclover.mana_cost", s.manaCost())
                    : Component.translatable("tooltip.blackclover.stamina_cost");
            Component line = Component.literal(i == selected ? "▶ " : "  ")
                    .append(s.displayName())
                    .append(Component.literal(" ("))
                    .append(cost)
                    .append(Component.literal(")"));
            tooltip.add(line.copy().withStyle(i == selected ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY));
        }
        tooltip.add(spells.get(selected).description().copy().withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.blackclover.grimoire_help").withStyle(ChatFormatting.DARK_AQUA));
    }
}
