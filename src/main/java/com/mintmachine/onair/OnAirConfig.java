package com.mintmachine.onair;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/on_air-common.toml. Only the server's copy matters. */
public final class OnAirConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ANNOUNCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ANNOUNCE = builder
                .comment("Tell everyone in chat when a player turns their [REC] or [LIVE] tag on or off.")
                .define("announce", true);
        SPEC = builder.build();
    }

    private OnAirConfig() {}

    static boolean announce() {
        // The config loads at startup; if it somehow hasn't, fall back to the default
        return !SPEC.isLoaded() || ANNOUNCE.get();
    }
}
