package com.modbc.blackclover.entity;

import com.modbc.blackclover.magic.SpellUtil;
import com.modbc.blackclover.registry.ModEntities;
import com.modbc.blackclover.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Projétil genérico das magias (bola de fogo, lâmina de vento, corte antimagia...). */
public class MagicProjectile extends ThrowableItemProjectile {
    private float power = 6.0F;
    private float explosionRadius = 0.0F;

    public MagicProjectile(EntityType<? extends MagicProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public MagicProjectile(Level level, LivingEntity shooter, Element element, float power) {
        super(ModEntities.MAGIC_PROJECTILE.get(), shooter, level);
        this.setItem(new ItemStack(element.orb()));
        this.power = power;
        this.setNoGravity(true);
    }

    public MagicProjectile explosive(float radius) {
        this.explosionRadius = radius;
        return this;
    }

    public Element getElement() {
        return Element.fromItem(getItem().getItem());
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ORB_FIRE.get();
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            Element el = getElement();
            for (int i = 0; i < 3; i++) {
                level().addParticle(el.trail(),
                        getX() + (random.nextDouble() - 0.5) * 0.4,
                        getY() + (random.nextDouble() - 0.5) * 0.4,
                        getZ() + (random.nextDouble() - 0.5) * 0.4,
                        0, 0, 0);
            }
            if (el == Element.ANTI) {
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 0, 0, 0);
            }
        } else if (tickCount > 100) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) return;

        Entity target = result.getEntity();
        Entity owner = getOwner();
        Element el = getElement();

        float damage = power;
        if (el == Element.ANTI && target instanceof LivingEntity l && SpellUtil.isMagical(l)) {
            damage *= 1.5F; // antimagia é especialmente forte contra criaturas mágicas
        }
        target.hurt(damageSources().indirectMagic(this, owner), damage);

        if (!(target instanceof LivingEntity living)) return;
        switch (el) {
            case FIRE -> living.setSecondsOnFire(6);
            case WIND -> {
                Vec3 dir = getDeltaMovement().normalize();
                living.setDeltaMovement(living.getDeltaMovement().add(dir.x * 1.6, 0.5, dir.z * 1.6));
                living.hurtMarked = true;
            }
            case WATER -> {
                living.clearFire();
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            }
            case DARK -> {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            }
            case ANTI -> SpellUtil.stripBeneficial(living);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;

        if (level() instanceof ServerLevel server) {
            server.sendParticles(getElement().trail(), getX(), getY(), getZ(), 25, 0.4, 0.4, 0.4, 0.08);
        }
        if (explosionRadius > 0) {
            boolean fire = getElement() == Element.FIRE;
            level().explode(this, getX(), getY(), getZ(), explosionRadius, fire, Level.ExplosionInteraction.NONE);
        }
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Power", power);
        tag.putFloat("Explosion", explosionRadius);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        power = tag.getFloat("Power");
        explosionRadius = tag.getFloat("Explosion");
    }
}
