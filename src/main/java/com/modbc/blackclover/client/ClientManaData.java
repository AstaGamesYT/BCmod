package com.modbc.blackclover.client;

/** Cópia da mana do jogador local, recebida do servidor. Sem imports de cliente de propósito. */
public final class ClientManaData {
    private static float mana = 100.0F;
    private static float maxMana = 100.0F;

    public static void set(float value, float max) {
        mana = value;
        maxMana = max;
    }

    public static float get() { return mana; }
    public static float getMax() { return maxMana; }

    private ClientManaData() {}
}
