package com.modbc.blackclover.magic;

import com.modbc.blackclover.entity.Element;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import static com.modbc.blackclover.magic.SpellUtil.*;

/** Todas as magias do mod. Cada grimório (GrimoireAttribute) lista as suas. */
public final class Spells {

    // =====================================================================
    //  FOGO — inspirado na família Vermillion (Fuegoleon, Mereoleona)
    // =====================================================================
    public static final Spell FIRE_BALL = new Spell("fire_ball", 10, 0, 15, (level, p) -> {
        shoot(level, p, Element.FIRE, 7.0F, 1.8F);
        sound(level, p, SoundEvents.BLAZE_SHOOT, 1.0F, 1.0F);
        return true;
    });

    public static final Spell FLAME_LION = new Spell("flame_lion", 35, 0, 80, (level, p) -> {
        shoot(level, p, Element.FIRE, 14.0F, 1.2F).explosive(2.5F);
        sound(level, p, SoundEvents.BLAZE_SHOOT, 1.5F, 0.6F);
        sound(level, p, SoundEvents.FIRECHARGE_USE, 1.0F, 0.7F);
        return true;
    });

    public static final Spell SOLAR_CROWN = new Spell("solar_crown", 25, 0, 60, (level, p) -> {
        for (int r = 1; r <= 5; r++) ring(level, ParticleTypes.FLAME, p.position().add(0, 0.2, 0), r, r * 10);
        for (LivingEntity e : enemiesAround(level, p, 5.0)) {
            e.hurt(magic(level, p), 6.0F);
            e.setSecondsOnFire(6);
        }
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
        sound(level, p, SoundEvents.FIRECHARGE_USE, 1.2F, 0.8F);
        return true;
    });

    // =====================================================================
    //  VENTO — inspirado no Yuno (grimório de 4 folhas)
    // =====================================================================
    public static final Spell WIND_BLADE = new Spell("wind_blade", 8, 0, 10, (level, p) -> {
        shoot(level, p, Element.WIND, 6.0F, 2.4F);
        sound(level, p, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.4F);
        return true;
    });

    public static final Spell TORNADO = new Spell("tornado", 30, 0, 80, (level, p) -> {
        Vec3 c = p.position();
        for (int h = 0; h < 12; h++) ring(level, ParticleTypes.CLOUD, c.add(0, h * 0.4, 0), 1.0 + h * 0.5, 16);
        for (LivingEntity e : enemiesAround(level, p, 7.0)) {
            Vec3 away = e.position().subtract(c).normalize();
            e.setDeltaMovement(away.x * 1.8, 1.1, away.z * 1.8);
            e.hurtMarked = true;
            e.hurt(magic(level, p), 4.0F);
        }
        sound(level, p, SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
        return true;
    });

    public static final Spell WIND_FLIGHT = new Spell("wind_flight", 15, 0, 30, (level, p) -> {
        Vec3 look = p.getLookAngle();
        p.setDeltaMovement(look.x * 1.6, Math.max(look.y * 1.6, 0.9), look.z * 1.6);
        p.hurtMarked = true;
        p.fallDistance = 0;
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
        level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 30, 0.5, 0.2, 0.5, 0.05);
        sound(level, p, SoundEvents.PHANTOM_FLAP, 1.0F, 1.5F);
        return true;
    });

    // =====================================================================
    //  ÁGUA — inspirado na Noelle Silva
    // =====================================================================
    public static final Spell SEA_DRAGON = new Spell("sea_dragon", 25, 0, 40, (level, p) -> {
        shoot(level, p, Element.WATER, 9.0F, 1.6F);
        sound(level, p, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F, 1.0F);
        return true;
    });

    public static final Spell WATER_BUBBLE = new Spell("water_bubble", 30, 0, 300, (level, p) -> {
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 2));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 1));
        level.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 1, p.getZ(), 80, 0.8, 1.0, 0.8, 0.1);
        sound(level, p, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.5F, 1.0F);
        return true;
    });

    public static final Spell HEALING_WATER = new Spell("healing_water", 30, 0, 160, (level, p) -> {
        for (Player ally : level.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(6.0))) {
            ally.heal(6.0F);
            ally.clearFire();
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + 2, ally.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        }
        ring(level, ParticleTypes.FALLING_WATER, p.position().add(0, 2.5, 0), 3.0, 40);
        sound(level, p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.2F);
        return true;
    });

    // =====================================================================
    //  RAIO — inspirado no Luck Voltia
    // =====================================================================
    public static final Spell LIGHTNING_STEP = new Spell("lightning_step", 15, 0, 20, (level, p) -> {
        Vec3 start = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(start, start.add(look.scale(12)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 dest = hit.getLocation().subtract(look.scale(0.8));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 30, 0.3, 0.6, 0.3, 0.2);
        p.teleportTo(dest.x, dest.y - p.getEyeHeight() + 0.2, dest.z);
        p.fallDistance = 0;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 30, 0.3, 0.6, 0.3, 0.2);
        sound(level, p, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4F, 2.0F);
        return true;
    });

    public static final Spell THUNDER_SPEAR = new Spell("thunder_spear", 30, 0, 60, (level, p) -> {
        Vec3 pos;
        LivingEntity target = lookTarget(level, p, 40);
        if (target != null) {
            pos = target.position();
        } else {
            HitResult hit = p.pick(40, 1.0F, false);
            if (hit.getType() == HitResult.Type.MISS) {
                p.displayClientMessage(Component.translatable("msg.blackclover.no_target"), true);
                return false;
            }
            pos = hit.getLocation();
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return false;
        bolt.moveTo(pos);
        bolt.setCause(p);
        level.addFreshEntity(bolt);
        if (target != null) target.hurt(magic(level, p), 6.0F);
        return true;
    });

    public static final Spell THUNDER_FISTS = new Spell("thunder_fists", 20, 0, 200, (level, p) -> {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 2));
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 300, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 0));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 1.0, 0.5, 0.3);
        sound(level, p, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.3F, 2.0F);
        return true;
    });

    // =====================================================================
    //  ESPAÇO — inspirado no Finral Roulacase
    // =====================================================================
    public static final Spell SPATIAL_PORTAL = new Spell("spatial_portal", 40, 0, 60, (level, p) -> {
        HitResult hit = p.pick(64, 1.0F, false);
        if (!(hit instanceof BlockHitResult bhr) || hit.getType() != HitResult.Type.BLOCK) {
            p.displayClientMessage(Component.translatable("msg.blackclover.no_target"), true);
            return false;
        }
        BlockPos dest = bhr.getBlockPos().relative(bhr.getDirection());
        level.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 80, 0.5, 1.0, 0.5, 0.5);
        p.teleportTo(dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5);
        p.fallDistance = 0;
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 1, p.getZ(), 80, 0.5, 1.0, 0.5, 0.1);
        sound(level, p, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        return true;
    });

    public static final Spell SPATIAL_DISTORTION = new Spell("spatial_distortion", 35, 0, 120, (level, p) -> {
        int moved = 0;
        for (LivingEntity e : enemiesAround(level, p, 8.0)) {
            if (!(e instanceof Enemy)) continue;
            level.sendParticles(ParticleTypes.PORTAL, e.getX(), e.getY() + 1, e.getZ(), 30, 0.4, 0.8, 0.4, 0.4);
            for (int tries = 0; tries < 16; tries++) {
                double x = e.getX() + (level.random.nextDouble() - 0.5) * 32;
                double z = e.getZ() + (level.random.nextDouble() - 0.5) * 32;
                if (e.randomTeleport(x, e.getY(), z, true)) { moved++; break; }
            }
        }
        sound(level, p, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.5F, 0.8F);
        return true;
    });

    public static final Spell SPATIAL_POCKET = new Spell("spatial_pocket", 10, 0, 20, (level, p) -> {
        p.openMenu(new SimpleMenuProvider(
                (id, inv, player) -> ChestMenu.threeRows(id, inv, player.getEnderChestInventory()),
                Component.translatable("spell.blackclover.spatial_pocket")));
        sound(level, p, SoundEvents.ENDER_CHEST_OPEN, 1.0F, 1.2F);
        return true;
    });

    // =====================================================================
    //  TREVAS — inspirado no Yami Sukehiro
    // =====================================================================
    public static final Spell DIMENSION_SLASH = new Spell("dimension_slash", 40, 0, 60, (level, p) -> {
        beam(level, p, 30, true, 14.0F, ParticleTypes.SQUID_INK, e -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0)));
        sound(level, p, SoundEvents.WARDEN_SONIC_BOOM, 1.0F, 0.6F);
        sound(level, p, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
        return true;
    });

    public static final Spell DARK_CLOAK = new Spell("dark_cloak", 20, 0, 200, (level, p) -> {
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 600, 0));
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0));
        level.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 1.0, 0.5, 0.05);
        sound(level, p, SoundEvents.WITHER_AMBIENT, 0.5F, 1.5F);
        return true;
    });

    public static final Spell BLACK_VOID = new Spell("black_void", 20, 0, 30, (level, p) -> {
        shoot(level, p, Element.DARK, 8.0F, 1.5F);
        sound(level, p, SoundEvents.WITHER_SHOOT, 0.8F, 1.0F);
        return true;
    });

    // =====================================================================
    //  ANTIMAGIA — inspirado no Asta (grimório de 5 folhas). Gasta fome, não mana.
    // =====================================================================
    public static final Spell BLACK_FORM = new Spell("black_form", 0, 12.0F, 600, (level, p) -> {
        stripHarmful(p);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 1));
        level.sendParticles(Element.BLACK_DUST, p.getX(), p.getY() + 1, p.getZ(), 120, 0.6, 1.2, 0.6, 0.05);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 30, 0.5, 1.0, 0.5, 0.02);
        sound(level, p, SoundEvents.WITHER_SPAWN, 0.4F, 1.6F);
        return true;
    });

    public static final Spell ANTI_MAGIC_SLASH = new Spell("anti_magic_slash", 0, 6.0F, 25, (level, p) -> {
        shoot(level, p, Element.ANTI, 12.0F, 2.2F);
        sound(level, p, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
        return true;
    });

    public static final Spell BLACK_METEORITE = new Spell("black_meteorite", 0, 16.0F, 160, (level, p) -> {
        Vec3 c = p.position();
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        for (int r = 1; r <= 6; r++) ring(level, Element.BLACK_DUST, c.add(0, 0.2, 0), r, r * 12);
        for (LivingEntity e : enemiesAround(level, p, 6.0)) {
            float dmg = isMagical(e) ? 21.0F : 14.0F;
            e.hurt(magic(level, p), dmg);
            stripBeneficial(e);
            Vec3 away = e.position().subtract(c).normalize();
            e.setDeltaMovement(away.x * 1.2, 1.0, away.z * 1.2);
            e.hurtMarked = true;
        }
        sound(level, p, SoundEvents.GENERIC_EXPLODE, 1.5F, 0.7F);
        return true;
    });

    private Spells() {}
}
