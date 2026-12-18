package com.mintmachine.onair.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/on_air-client.toml: where the pause menu button sits. */
public final class OnAirClientConfig {
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, HIDDEN }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<Corner> PAUSE_BUTTON;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        PAUSE_BUTTON = builder
                .comment("Which corner of the pause menu the On Air button sits in, or HIDDEN for no button.",
                        "It only shows on servers (and singleplayer worlds) that have On Air.")
                .defineEnum("pause_button", Corner.TOP_LEFT);
        SPEC = builder.build();
    }

    private OnAirClientConfig() {}

    static Corner corner() {
        return SPEC.isLoaded() ? PAUSE_BUTTON.get() : Corner.TOP_LEFT;
    }
}
