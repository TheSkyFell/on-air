package com.mintmachine.onair;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** Whether a player is showing a tag, and which one. */
public enum AirStatus implements StringRepresentable {
    OFF("off", ""),
    REC("rec", "REC"),
    LIVE("live", "LIVE");

    public static final Codec<AirStatus> CODEC = StringRepresentable.fromEnum(AirStatus::values);
    public static final StreamCodec<ByteBuf, AirStatus> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(AirStatus::byId, AirStatus::ordinal);

    private final String name;
    private final String label;

    AirStatus(String name, String label) {
        this.name = name;
        this.label = label;
    }

    public boolean isOn() {
        return this != OFF;
    }

    /** "REC" or "LIVE"; also the command name in lower case. */
    public String label() {
        return label;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** The red "[REC]" or "[LIVE]", with a hover note in chat. */
    public MutableComponent tag() {
        Component hover = this == LIVE
                ? Component.translatableWithFallback("on_air.hover.live",
                        "Streaming live: what you say and do near them may be broadcast")
                : Component.translatableWithFallback("on_air.hover.rec",
                        "Recording: what you say and do near them may be recorded");
        return Component.literal("[" + label + "]")
                .withStyle(style -> style.withColor(ChatFormatting.RED)
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
    }

    /** A space, then the tag: what goes after a name. */
    public MutableComponent suffix() {
        return Component.literal(" ").append(tag());
    }

    static AirStatus byId(int id) {
        AirStatus[] all = values();
        return id >= 0 && id < all.length ? all[id] : OFF;
    }
}
