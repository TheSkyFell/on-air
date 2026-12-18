package com.mintmachine.onair;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * On Air: players show a red [REC] or [LIVE] tag next to their name while they record or stream.
 * <ul>
 * <li>{@link AirStatus}: the three states and the tag each one shows.</li>
 * <li>{@link OnAirServer}: the /rec and /live commands, the tag in chat and the tab list, saving it with the player.</li>
 * <li>{@link StatusPayload}: tells clients who has a tag, for the name above each player's head.</li>
 * <li>{@code client.OnAirClient}: the name above the head, two keybinds (unbound by default) and a pause menu
 * button.</li>
 * </ul>
 */
@Mod(OnAirMod.MOD_ID)
public final class OnAirMod {
    public static final String MOD_ID = "on_air";

    public OnAirMod(IEventBus modBus, ModContainer container) {
        OnAirServer.ATTACHMENTS.register(modBus);
        modBus.addListener(StatusPayload::register);
        container.registerConfig(ModConfig.Type.COMMON, OnAirConfig.SPEC);
        OnAirServer.register(NeoForge.EVENT_BUS);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.mintmachine.onair.client.OnAirClient.register(modBus, container);
        }
    }
}
