package com.modbc.blackclover.magic;

import com.modbc.blackclover.entity.Element;
import com.modbc.blackclover.entity.MagicProjectile;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class SpellUtil {

    /** Criaturas que "usam magia" — a antimagia causa dano extra nelas. */
    public static boolean isMagical(LivingEntity e) {
        return e instanceof Witch || e instanceof Blaze || e instanceof SpellcasterIllager || e instanceof Vex
                || e instanceof WitherBoss || e instanceof EnderMan || e instanceof Ghast || e instanceof Shulker
                || e instanceof EnderDragon;
    }

    public static void stripBeneficial(LivingEntity e) {
        for (MobEffectInstance inst : new ArrayList<>(e.getActiveEffects())) {
            if (inst.getEffect().isBeneficial()) e.removeEffect(inst.getEffect());
        }
    }

    public static void stripHarmful(LivingEntity e) {
        for (MobEffectInstance inst : new ArrayList<>(e.getActiveEffects())) {
            if (inst.getEffect().getCategory() == MobEffectCategory.HARMFUL) e.removeEffect(inst.getEffect());
        }
    }

    public static DamageSource magic(ServerLevel level, Player player) {
        return level.damageSources().indirectMagic(player, player);
    }

    public static boolean isEnemyOf(LivingEntity e, Player player) {
        if (e == player || !e.isAlive() || e.isSpectator()) return false;
        if (e.isAlliedTo(player)) return false;
        return !(e instanceof TamableAnimal t && t.isOwnedBy(player));
    }

    public static List<LivingEntity> enemiesAround(ServerLevel level, Player player, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> isEnemyOf(e, player) && e.distanceToSqr(player) <= radius * radius);
    }

    public static void sound(ServerLevel level, Entity at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.getX(), at.getY(), at.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static MagicProjectile shoot(ServerLevel level, ServerPlayer player, Element element, float power, float speed) {
        MagicProjectile proj = new MagicProjectile(level, player, element, power);
        proj.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, speed, 0.5F);
        level.addFreshEntity(proj);
        return proj;
    }

    public static void ring(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = (Math.PI * 2 * i) / points;
            level.sendParticles(particle, center.x + Math.cos(a) * radius, center.y, center.z + Math.sin(a) * radius,
                    1, 0, 0.05, 0, 0.01);
        }
    }

    /**
     * Raio em linha reta a partir dos olhos do jogador. Causa dano a tudo no caminho.
     * @return quantas entidades foram atingidas
     */
    public static int beam(ServerLevel level, ServerPlayer player, double range, boolean throughBlocks, float damage,
                           ParticleOptions particle, Consumer<LivingEntity> extra) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(range));
        if (!throughBlocks) {
            end = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        }

        double length = start.distanceTo(end);
        Vec3 step = end.subtract(start).normalize().scale(0.4);
        Vec3 pos = start.add(player.getLookAngle().scale(1.0));
        for (double d = 1.0; d < length; d += 0.4) {
            level.sendParticles(particle, pos.x, pos.y, pos.z, 2, 0.08, 0.08, 0.08, 0.0);
            pos = pos.add(step);
        }

        final Vec3 a = start;
        final Vec3 b = end;
        List<LivingEntity> hits = level.getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(1.5),
                e -> isEnemyOf(e, player) && distanceToSegment(e.getBoundingBox().getCenter(), a, b) < 1.3 + e.getBbWidth() / 2);
        for (LivingEntity e : hits) {
            e.hurt(magic(level, player), damage);
            if (extra != null) extra.accept(e);
        }
        return hits.size();
    }

    /** Primeira criatura na mira do jogador, ou null. */
    public static LivingEntity lookTarget(ServerLevel level, ServerPlayer player, double range) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(range));
        HitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, start, end, box,
                e -> e instanceof LivingEntity l && isEnemyOf(l, player));
        return hit != null ? (LivingEntity) hit.getEntity() : null;
    }

    private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double lenSq = ab.lengthSqr();
        if (lenSq < 1.0E-6) return p.distanceTo(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / lenSq, 0.0, 1.0);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    private SpellUtil() {}
}
