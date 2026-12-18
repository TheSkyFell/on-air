package com.mintmachine.onair.client;

import com.mintmachine.onair.AirStatus;
import com.mintmachine.onair.KnownTags;
import com.mintmachine.onair.StatusPayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client side: the tag in the name above each player's head, two keybinds (unbound by default), and a button in a
 * corner of the pause menu.
 */
public final class OnAirClient {
    private static final String CATEGORY = "key.categories.on_air";
    private static final KeyMapping REC_KEY =
            new KeyMapping("key.on_air.rec", InputConstants.UNKNOWN.getValue(), CATEGORY);
    private static final KeyMapping LIVE_KEY =
            new KeyMapping("key.on_air.live", InputConstants.UNKNOWN.getValue(), CATEGORY);
    private static final int MARGIN = 6;

    private OnAirClient() {}

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, OnAirClientConfig.SPEC);
        modBus.addListener(OnAirClient::onRegisterKeys);
        NeoForge.EVENT_BUS.addListener(OnAirClient::onClientTick);
        // LOW, so the tag goes after any change another mod makes to the name tag
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, OnAirClient::onNameTag);
        NeoForge.EVENT_BUS.addListener(OnAirClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(OnAirClient::onScreenInit);
    }

    /** Your own tag, as the server last said. */
    static AirStatus ownStatus() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? AirStatus.OFF : KnownTags.get(player.getUUID());
    }

    /**
     * Adds the button in a corner, away from the menu's own buttons (which other mods and pack scripts rearrange).
     * Only on servers that have On Air, where the commands exist.
     */
    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PauseScreen pause) || !pause.showsPauseMenu()) {
            return;
        }
        OnAirClientConfig.Corner corner = OnAirClientConfig.corner();
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (corner == OnAirClientConfig.Corner.HIDDEN || connection == null
                || !connection.hasChannel(StatusPayload.TYPE)) {
            return;
        }
        boolean left = corner == OnAirClientConfig.Corner.TOP_LEFT || corner == OnAirClientConfig.Corner.BOTTOM_LEFT;
        boolean top = corner == OnAirClientConfig.Corner.TOP_LEFT || corner == OnAirClientConfig.Corner.TOP_RIGHT;
        int x = left ? MARGIN : pause.width - PauseButton.WIDTH - MARGIN;
        int y = top ? MARGIN : pause.height - PauseButton.HEIGHT - MARGIN;
        event.addListener(new PauseButton(x, y));
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(REC_KEY);
        event.register(LIVE_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        while (REC_KEY.consumeClick()) {
            sendCommand("rec");
        }
        while (LIVE_KEY.consumeClick()) {
            sendCommand("live");
        }
    }

    /** The keys and the button run the same commands as typing them, so the server decides and answers as usual. */
    static void sendCommand(String command) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.connection.sendCommand(command);
        }
    }

    private static void onNameTag(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Player player) {
            AirStatus status = KnownTags.get(player.getUUID());
            if (status.isOn()) {
                event.setContent(event.getContent().copy().append(status.suffix()));
            }
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        KnownTags.clear();
    }
}
