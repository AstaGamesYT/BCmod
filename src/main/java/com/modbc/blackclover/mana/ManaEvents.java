package com.modbc.blackclover.mana;

import com.modbc.blackclover.BlackCloverMod;
import com.modbc.blackclover.network.ManaSyncPacket;
import com.modbc.blackclover.network.ModNetwork;
import com.modbc.blackclover.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID)
public final class ManaEvents {
    public static final Capability<Mana> MANA = CapabilityManager.get(new CapabilityToken<>() {});

    /** Registrado manualmente no barramento do mod (ver BlackCloverMod). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(Mana.class);
    }

    public static Mana get(Player player) {
        return player.getCapability(MANA).resolve().orElse(null);
    }

    public static void sync(ServerPlayer player) {
        Mana mana = get(player);
        if (mana != null) {
            ModNetwork.sendTo(player, new ManaSyncPacket(mana.get(), mana.getMax()));
        }
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(BlackCloverMod.id("mana"), new ManaProvider());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        Mana oldMana = get(event.getOriginal());
        Mana newMana = get(event.getEntity());
        if (oldMana != null && newMana != null) {
            newMana.copyFrom(oldMana);
            if (event.isWasDeath()) {
                newMana.set(newMana.getMax() * 0.5F); // renasce com metade da mana
            }
        }
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0) return;

        Mana mana = get(player);
        if (mana == null) return;

        float before = mana.get();
        if (before < mana.getMax()) {
            float regen = 1.0F + mana.getMax() / 200.0F;
            if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.BLACK_BULL_ROBE.get())) {
                regen *= 2.0F; // o manto dos Touros Negros dobra a regeneração
            }
            mana.add(regen);
        }
        if (mana.get() != before || player.tickCount % 100 == 0) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) sync(sp);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) sync(sp);
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) sync(sp);
    }

    private ManaEvents() {}
}
