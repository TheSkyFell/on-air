package com.mintmachine.onair.client;

import com.mintmachine.onair.AirStatus;
import com.mintmachine.onair.KnownTags;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client side: the tag in the name above each player's head, and two keybinds (unbound by default). */
public final class OnAirClient {
    private static final String CATEGORY = "key.categories.on_air";
    private static final KeyMapping REC_KEY =
            new KeyMapping("key.on_air.rec", InputConstants.UNKNOWN.getValue(), CATEGORY);
    private static final KeyMapping LIVE_KEY =
            new KeyMapping("key.on_air.live", InputConstants.UNKNOWN.getValue(), CATEGORY);

    private OnAirClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(OnAirClient::onRegisterKeys);
        NeoForge.EVENT_BUS.addListener(OnAirClient::onClientTick);
        // LOW, so the tag goes after any change another mod makes to the name tag
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, OnAirClient::onNameTag);
        NeoForge.EVENT_BUS.addListener(OnAirClient::onLoggingOut);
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

    /** The keys run the same commands as typing them, so the server decides and answers as usual. */
    private static void sendCommand(String command) {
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
