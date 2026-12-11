package com.modbc.blackclover.item;

import com.modbc.blackclover.magic.Spell;
import com.modbc.blackclover.magic.Spells;
import com.modbc.blackclover.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

import java.util.List;

/** Atributo mágico de um grimório: quais magias tem, quantas folhas o trevo tem e quão raro é. */
public enum GrimoireAttribute {
    FIRE("fire", 3, 18, ChatFormatting.RED, true),
    WIND("wind", 4, 8, ChatFormatting.GREEN, true),
    WATER("water", 3, 18, ChatFormatting.AQUA, true),
    LIGHTNING("lightning", 3, 18, ChatFormatting.YELLOW, true),
    SPATIAL("spatial", 3, 17, ChatFormatting.LIGHT_PURPLE, true),
    DARK("dark", 3, 17, ChatFormatting.DARK_GRAY, true),
    ANTI_MAGIC("anti_magic", 5, 4, ChatFormatting.DARK_RED, false);

    private final String id;
    private final int leaves;
    private final int weight;
    private final ChatFormatting color;
    private final boolean usesMana;

    GrimoireAttribute(String id, int leaves, int weight, ChatFormatting color, boolean usesMana) {
        this.id = id;
        this.leaves = leaves;
        this.weight = weight;
        this.color = color;
        this.usesMana = usesMana;
    }

    public int leaves() { return leaves; }
    public ChatFormatting color() { return color; }
    public boolean usesMana() { return usesMana; }

    public Component displayName() {
        return Component.translatable("attribute.blackclover." + id).withStyle(color);
    }

    public List<Spell> spells() {
        return switch (this) {
            case FIRE -> List.of(Spells.FIRE_BALL, Spells.FLAME_LION, Spells.SOLAR_CROWN);
            case WIND -> List.of(Spells.WIND_BLADE, Spells.TORNADO, Spells.WIND_FLIGHT);
            case WATER -> List.of(Spells.SEA_DRAGON, Spells.WATER_BUBBLE, Spells.HEALING_WATER);
            case LIGHTNING -> List.of(Spells.LIGHTNING_STEP, Spells.THUNDER_SPEAR, Spells.THUNDER_FISTS);
            case SPATIAL -> List.of(Spells.SPATIAL_PORTAL, Spells.SPATIAL_DISTORTION, Spells.SPATIAL_POCKET);
            case DARK -> List.of(Spells.DIMENSION_SLASH, Spells.DARK_CLOAK, Spells.BLACK_VOID);
            case ANTI_MAGIC -> List.of(Spells.ANTI_MAGIC_SLASH, Spells.BLACK_FORM, Spells.BLACK_METEORITE);
        };
    }

    public Item item() {
        return switch (this) {
            case FIRE -> ModItems.FIRE_GRIMOIRE.get();
            case WIND -> ModItems.WIND_GRIMOIRE.get();
            case WATER -> ModItems.WATER_GRIMOIRE.get();
            case LIGHTNING -> ModItems.LIGHTNING_GRIMOIRE.get();
            case SPATIAL -> ModItems.SPATIAL_GRIMOIRE.get();
            case DARK -> ModItems.DARK_GRIMOIRE.get();
            case ANTI_MAGIC -> ModItems.ANTI_MAGIC_GRIMOIRE.get();
        };
    }

    /** Sorteio da Torre do Grimório: antimagia (5 folhas) é a mais rara. */
    public static GrimoireAttribute random(RandomSource random) {
        int total = 0;
        for (GrimoireAttribute a : values()) total += a.weight;
        int roll = random.nextInt(total);
        for (GrimoireAttribute a : values()) {
            roll -= a.weight;
            if (roll < 0) return a;
        }
        return FIRE;
    }
}
