package com.modbc.blackclover.entity;

import com.modbc.blackclover.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import org.joml.Vector3f;

/** Elemento de um projétil mágico. Define visual, partículas e efeito ao acertar. */
public enum Element {
    FIRE, WIND, WATER, DARK, ANTI;

    public static final DustParticleOptions BLACK_DUST = new DustParticleOptions(new Vector3f(0.05F, 0.05F, 0.05F), 1.8F);

    public Item orb() {
        return switch (this) {
            case FIRE -> ModItems.ORB_FIRE.get();
            case WIND -> ModItems.ORB_WIND.get();
            case WATER -> ModItems.ORB_WATER.get();
            case DARK -> ModItems.ORB_DARK.get();
            case ANTI -> ModItems.ORB_ANTI.get();
        };
    }

    public ParticleOptions trail() {
        return switch (this) {
            case FIRE -> ParticleTypes.FLAME;
            case WIND -> ParticleTypes.CLOUD;
            case WATER -> ParticleTypes.SPLASH;
            case DARK -> ParticleTypes.SQUID_INK;
            case ANTI -> BLACK_DUST;
        };
    }

    public static Element fromItem(Item item) {
        for (Element e : values()) {
            if (e.orb() == item) return e;
        }
        return FIRE;
    }
}
