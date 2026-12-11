package com.modbc.blackclover.registry;

import com.modbc.blackclover.BlackCloverMod;
import com.modbc.blackclover.entity.MagicProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BlackCloverMod.MODID);

    public static final RegistryObject<EntityType<MagicProjectile>> MAGIC_PROJECTILE = ENTITIES.register("magic_projectile",
            () -> EntityType.Builder.<MagicProjectile>of(MagicProjectile::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .build("magic_projectile"));

    private ModEntities() {}
}
