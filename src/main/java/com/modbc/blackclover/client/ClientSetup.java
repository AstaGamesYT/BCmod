package com.modbc.blackclover.client;

import com.modbc.blackclover.BlackCloverMod;
import com.modbc.blackclover.item.GrimoireItem;
import com.modbc.blackclover.magic.Spell;
import com.modbc.blackclover.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MAGIC_PROJECTILE.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.6F, true));
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("mana_hud", MANA_HUD);
    }

    /** Barra de mana + magia selecionada, no canto inferior esquerdo da hotbar. */
    private static final IGuiOverlay MANA_HUD = (gui, graphics, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.level == null) return;

        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof GrimoireItem)) held = player.getOffhandItem();
        GrimoireItem grimoire = held.getItem() instanceof GrimoireItem g ? g : null;

        float mana = ClientManaData.get();
        float max = Math.max(1.0F, ClientManaData.getMax());
        if (grimoire == null && mana >= max) return;

        Font font = mc.font;
        int barWidth = 82;
        int x = Math.max(4, width / 2 - 91 - barWidth - 8);
        int y = height - 14;

        if (grimoire == null || grimoire.getAttribute().usesMana()) {
            int filled = (int) (barWidth * Math.min(1.0F, mana / max));
            graphics.fill(x - 1, y - 1, x + barWidth + 1, y + 6, 0xCC000000);
            graphics.fill(x, y, x + filled, y + 5, 0xFF2E86FF);
            graphics.fill(x, y, x + filled, y + 2, 0xFF7FC4FF);
            graphics.drawString(font, Component.translatable("hud.blackclover.mana", (int) mana, (int) max), x, y - 10, 0x9FD3FF, true);
        } else {
            graphics.fill(x - 1, y - 1, x + barWidth + 1, y + 6, 0xCC000000);
            graphics.fill(x, y, x + barWidth, y + 5, 0xFF1A1A1A);
            graphics.drawString(font, Component.translatable("hud.blackclover.anti_magic"), x, y - 10, 0xFF5555, true);
        }

        if (grimoire != null) {
            Spell spell = grimoire.getSelectedSpell(held);
            long left = GrimoireItem.cooldownLeft(held, spell, mc.level.getGameTime());
            Component name = left > 0
                    ? spell.displayName().copy().append(String.format(" (%.1fs)", left / 20.0))
                    : spell.displayName();
            graphics.drawString(font, name, x, y - 21, left > 0 ? 0x888888 : 0xFFD966, true);
        }
    };

    private ClientSetup() {}
}
