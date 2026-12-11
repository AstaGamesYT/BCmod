package com.modbc.blackclover.magic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Uma magia de grimório.
 *
 * @param manaCost   mana gasta (grimórios comuns)
 * @param hungerCost exaustão de fome gasta (antimagia, que não usa mana)
 * @param cooldown   recarga em ticks (20 ticks = 1 s)
 */
public record Spell(String id, int manaCost, float hungerCost, int cooldown, Action action) {

    @FunctionalInterface
    public interface Action {
        /** @return true se a magia foi lançada (gasta custo e entra em recarga) */
        boolean cast(ServerLevel level, ServerPlayer player);
    }

    public Component displayName() {
        return Component.translatable("spell.blackclover." + id);
    }

    public Component description() {
        return Component.translatable("spell.blackclover." + id + ".desc");
    }
}
