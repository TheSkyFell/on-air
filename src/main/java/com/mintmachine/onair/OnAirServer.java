package com.mintmachine.onair;

import java.util.List;
import java.util.function.Supplier;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The server side: the commands, the tag after the player's name (chat, join and death messages) and in the tab list,
 * and keeping clients told who has a tag.
 */
public final class OnAirServer {
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, OnAirMod.MOD_ID);

    /** Saved with the player while a tag is on, and kept through death, so it stays on until they turn it off. */
    public static final Supplier<AttachmentType<AirStatus>> STATUS = ATTACHMENTS.register("status",
            () -> AttachmentType.builder(() -> AirStatus.OFF)
                    .serialize(AirStatus.CODEC, AirStatus::isOn)
                    .copyOnDeath()
                    .build());

    private enum Mode { TOGGLE, ON, OFF }

    private OnAirServer() {}

    static void register(IEventBus bus) {
        bus.addListener(OnAirServer::onRegisterCommands);
        // LOW, so the tag goes after any name change another mod makes (nicknames and the like)
        bus.addListener(EventPriority.LOW, OnAirServer::onNameFormat);
        bus.addListener(EventPriority.LOW, OnAirServer::onTabListName);
        bus.addListener(OnAirServer::onLoggedIn);
        bus.addListener(OnAirServer::onRespawn);
    }

    public static AirStatus statusOf(Player player) {
        AirStatus status = player.getExistingDataOrNull(STATUS);
        return status == null ? AirStatus.OFF : status;
    }

    /** Sets a player's tag and tells everyone: name, tab list, clients, and chat if announcing is on. */
    public static void setStatus(ServerPlayer player, AirStatus next) {
        AirStatus before = statusOf(player);
        if (before == next) {
            return;
        }
        player.setData(STATUS, next);
        player.refreshDisplayName();
        player.refreshTabListName();

        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        StatusPayload payload = new StatusPayload(player.getUUID(), next);
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            payload.sendTo(other);
        }
        if (OnAirConfig.announce()) {
            server.getPlayerList().broadcastSystemMessage(announcement(player, before, next), false);
        }
    }

    // ---- Commands: /rec, /rec on, /rec off, and the same for /live ----

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        for (AirStatus status : new AirStatus[] {AirStatus.REC, AirStatus.LIVE}) {
            event.getDispatcher().register(Commands.literal(status.getSerializedName())
                    .executes(ctx -> run(ctx.getSource(), status, Mode.TOGGLE))
                    .then(Commands.literal("on").executes(ctx -> run(ctx.getSource(), status, Mode.ON)))
                    .then(Commands.literal("off").executes(ctx -> run(ctx.getSource(), status, Mode.OFF))));
        }
    }

    private static int run(CommandSourceStack source, AirStatus wanted, Mode mode) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        AirStatus now = statusOf(player);
        AirStatus next = switch (mode) {
            case TOGGLE -> now == wanted ? AirStatus.OFF : wanted;
            case ON -> wanted;
            case OFF -> AirStatus.OFF;
        };
        setStatus(player, next);
        source.sendSuccess(() -> selfMessage(next), false);
        return 1;
    }

    // ---- The tag after the name ----

    private static void onNameFormat(PlayerEvent.NameFormat event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AirStatus status = statusOf(player);
            if (status.isOn()) {
                event.setDisplayname(event.getDisplayname().copy().append(status.suffix()));
            }
        }
    }

    private static void onTabListName(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        AirStatus status = statusOf(player);
        if (!status.isOn()) {
            return;
        }
        Component current = event.getDisplayName();
        // With no tab list name set, the game shows the account name in the team's colours: start from the same
        MutableComponent base = current != null
                ? current.copy()
                : Component.empty().append(PlayerTeam.formatNameForTeam(player.getTeam(),
                        Component.literal(player.getGameProfile().getName())));
        event.setDisplayName(base.append(status.suffix()));
    }

    // ---- Joining and respawning ----

    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getServer() == null) {
            return;
        }
        AirStatus status = statusOf(player);
        player.refreshDisplayName();
        player.refreshTabListName();

        List<ServerPlayer> everyone = player.getServer().getPlayerList().getPlayers();
        for (ServerPlayer other : everyone) {
            AirStatus theirs = statusOf(other);
            if (other != player && theirs.isOn()) {
                new StatusPayload(other.getUUID(), theirs).sendTo(player);
            }
        }
        // Sent even when off, so no client keeps an old tag for this player
        StatusPayload mine = new StatusPayload(player.getUUID(), status);
        for (ServerPlayer other : everyone) {
            mine.sendTo(other);
        }

        if (status.isOn()) {
            player.sendSystemMessage(Component.translatableWithFallback("on_air.reminder",
                    "Your %s tag is still on. Type /%s off to turn it off.",
                    status.tag(), status.getSerializedName()).withStyle(ChatFormatting.GRAY));
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // A respawned player is a new player object; make sure its name and tab list name carry the tag
        if (event.getEntity() instanceof ServerPlayer player && statusOf(player).isOn()) {
            player.refreshDisplayName();
            player.refreshTabListName();
        }
    }

    // ---- Messages ----

    private static Component selfMessage(AirStatus status) {
        if (status.isOn()) {
            return Component.translatableWithFallback("on_air.self.on",
                    "Your %s tag is on. Type /%s again to turn it off.",
                    status.tag(), status.getSerializedName());
        }
        return Component.translatableWithFallback("on_air.self.off", "Your tag is off.");
    }

    private static Component announcement(ServerPlayer player, AirStatus before, AirStatus next) {
        Component name = player.getName();
        MutableComponent message;
        if (next == AirStatus.LIVE) {
            message = Component.translatableWithFallback("on_air.announce.on.live", "%s %s is now live",
                    next.tag(), name);
        } else if (next == AirStatus.REC) {
            message = Component.translatableWithFallback("on_air.announce.on.rec", "%s %s is now recording",
                    next.tag(), name);
        } else if (before == AirStatus.LIVE) {
            message = Component.translatableWithFallback("on_air.announce.off.live", "%s is no longer live", name);
        } else {
            message = Component.translatableWithFallback("on_air.announce.off.rec", "%s stopped recording", name);
        }
        return message.withStyle(ChatFormatting.YELLOW);
    }
}
