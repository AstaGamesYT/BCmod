package com.modbc.blackclover.item;

import com.modbc.blackclover.registry.ModItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public enum ModTiers implements Tier {
    /** Metal das espadas demoníacas do Asta. */
    ANTI_MAGIC(4, 3000, 9.0F, 5.0F, 10),
    /** Aço da katana do Yami. */
    DARK_STEEL(4, 2200, 8.5F, 4.0F, 15);

    private final int level;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantability;

    ModTiers(int level, int uses, float speed, float damage, int enchantability) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.enchantability = enchantability;
    }

    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return damage; }
    @Override public int getLevel() { return level; }
    @Override public int getEnchantmentValue() { return enchantability; }

    @Override
    public Ingredient getRepairIngredient() {
        return this == ANTI_MAGIC ? Ingredient.of(Items.NETHERITE_SCRAP) : Ingredient.of(ModItems.MANA_CRYSTAL.get());
    }
}
