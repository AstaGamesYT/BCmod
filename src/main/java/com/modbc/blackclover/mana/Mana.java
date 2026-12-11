package com.modbc.blackclover.mana;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/** Mana de um jogador. O máximo cresce conforme ele treina (lança magias). */
public class Mana {
    public static final float START_MAX = 100.0F;
    public static final float CAP_MAX = 1000.0F;

    private float mana = START_MAX;
    private float maxMana = START_MAX;

    public float get() { return mana; }
    public float getMax() { return maxMana; }

    public void set(float value) { mana = Mth.clamp(value, 0.0F, maxMana); }
    public void add(float value) { set(mana + value); }

    public boolean consume(float amount) {
        if (mana < amount) return false;
        mana -= amount;
        return true;
    }

    /** Treino: cada magia lançada aumenta um pouco a mana máxima. */
    public void train(float amount) {
        maxMana = Math.min(CAP_MAX, maxMana + amount);
    }

    public void setMax(float value) {
        maxMana = Mth.clamp(value, 1.0F, CAP_MAX);
        set(mana);
    }

    public void copyFrom(Mana other) {
        this.maxMana = other.maxMana;
        this.mana = other.mana;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Mana", mana);
        tag.putFloat("MaxMana", maxMana);
        return tag;
    }

    public void load(CompoundTag tag) {
        maxMana = tag.contains("MaxMana") ? tag.getFloat("MaxMana") : START_MAX;
        mana = Mth.clamp(tag.getFloat("Mana"), 0.0F, maxMana);
    }
}
