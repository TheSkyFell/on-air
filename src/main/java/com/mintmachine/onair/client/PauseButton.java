package com.mintmachine.onair.client;

import com.mintmachine.onair.AirStatus;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/**
 * The pause menu button: shows your tag and switches Off → [REC] → [LIVE] → Off.
 * <p>
 * It shows the tag you picked straight away. The server confirms it a moment later, or, in singleplayer, once the game
 * is unpaused (a paused singleplayer world runs no commands).
 */
final class PauseButton extends Button {
    static final int WIDTH = 100;
    static final int HEIGHT = 20;

    private AirStatus pending;

    PauseButton(int x, int y) {
        super(x, y, WIDTH, HEIGHT, Component.empty(), button -> ((PauseButton) button).cycle(), DEFAULT_NARRATION);
        setTooltip(Tooltip.create(Component.translatable("on_air.pause.tooltip")));
    }

    private AirStatus shown() {
        AirStatus known = OnAirClient.ownStatus();
        if (pending == known) {
            pending = null;
        }
        return pending != null ? pending : known;
    }

    private void cycle() {
        AirStatus next = switch (shown()) {
            case OFF -> AirStatus.REC;
            case REC -> AirStatus.LIVE;
            case LIVE -> AirStatus.OFF;
        };
        pending = next;
        // Exact on/off commands, so quick clicks can't toggle the wrong way
        OnAirClient.sendCommand(next.isOn() ? next.getSerializedName() + " on" : "rec off");
    }

    @Override
    public Component getMessage() {
        AirStatus status = shown();
        return Component.translatable("on_air.pause.button",
                status.isOn() ? status.tag() : Component.translatable("on_air.pause.off"));
    }
}
