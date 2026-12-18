package com.mintmachine.onair;

import java.util.UUID;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Server to client: this player's tag is now this. Clients use it for the name above the player's head.
 * The channel is optional, so players without the mod can still join; they just don't get these.
 */
public record StatusPayload(UUID player, AirStatus status) implements CustomPacketPayload {
    public static final Type<StatusPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OnAirMod.MOD_ID, "status"));
    public static final StreamCodec<ByteBuf, StatusPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, StatusPayload::player,
            AirStatus.STREAM_CODEC, StatusPayload::status,
            StatusPayload::new);

    @Override
    public Type<StatusPayload> type() {
        return TYPE;
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> KnownTags.set(payload.player(), payload.status())));
    }

    /** Sends it if that player's client has the mod. */
    void sendTo(ServerPlayer to) {
        if (to.connection != null && to.connection.hasChannel(TYPE)) {
            PacketDistributor.sendToPlayer(to, this);
        }
    }
}
