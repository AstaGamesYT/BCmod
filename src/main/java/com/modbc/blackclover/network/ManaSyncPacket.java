package com.modbc.blackclover.network;

import com.modbc.blackclover.client.ClientManaData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ManaSyncPacket {
    private final float mana;
    private final float maxMana;

    public ManaSyncPacket(float mana, float maxMana) {
        this.mana = mana;
        this.maxMana = maxMana;
    }

    public ManaSyncPacket(FriendlyByteBuf buf) {
        this.mana = buf.readFloat();
        this.maxMana = buf.readFloat();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(mana);
        buf.writeFloat(maxMana);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        // ClientManaData é só um armazenamento estático, seguro de carregar em qualquer lado.
        ClientManaData.set(mana, maxMana);
    }
}
