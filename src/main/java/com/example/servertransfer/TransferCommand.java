package com.example.servertransfer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

public class TransferCommand {
    // hostname or IPv4, optional :port
    private static final Pattern ADDRESS =
            Pattern.compile("^[A-Za-z0-9]([A-Za-z0-9.-]{0,251}[A-Za-z0-9])?(:\\d{1,5})?$");

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("transfer")
                .requires(src -> src.hasPermission(0))
                // /transfer send <players> <address>   (ops only)
                .then(Commands.literal("send")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("players", EntityArgument.players())
                                .then(Commands.argument("address", StringArgumentType.greedyString())
                                        .executes(ctx -> send(
                                                ctx.getSource(),
                                                EntityArgument.getPlayers(ctx, "players"),
                                                StringArgumentType.getString(ctx, "address"))))))
                // /transfer <address>   (yourself)
                .then(Commands.argument("address", StringArgumentType.greedyString())
                        .executes(ctx -> send(
                                ctx.getSource(),
                                List.of(ctx.getSource().getPlayerOrException()),
                                StringArgumentType.getString(ctx, "address")))));
    }

    private static int send(CommandSourceStack source, Collection<ServerPlayer> players, String raw) {
        String address = raw.trim();
        if (!ADDRESS.matcher(address).matches()) {
            source.sendFailure(Component.literal("Invalid server address: " + address));
            return 0;
        }

        int sent = 0;
        List<String> missingMod = new ArrayList<>();
        for (ServerPlayer player : players) {
            if (!Network.CHANNEL.isRemotePresent(player.connection.connection)) {
                missingMod.add(player.getGameProfile().getName());
                continue;
            }
            Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TransferPacket(address));
            sent++;
        }

        if (!missingMod.isEmpty()) {
            source.sendFailure(Component.literal(
                    "These players don't have the Server Transfer mod installed on their client: "
                            + String.join(", ", missingMod)));
        }
        if (sent > 0) {
            final int count = sent;
            source.sendSuccess(() -> Component.literal(
                    "Sent a transfer request to " + count + " player(s) -> " + address), true);
        }
        return sent;
    }
}
