package com.modbc.blackclover.network;

import com.modbc.blackclover.BlackCloverMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            BlackCloverMod.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private static boolean registered = false;

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.messageBuilder(ManaSyncPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ManaSyncPacket::encode)
                .decoder(ManaSyncPacket::new)
                .consumerMainThread(ManaSyncPacket::handle)
                .add();
    }

    public static void sendTo(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    private ModNetwork() {}
}
