package com.example.servertransfer;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class Network {
    private static final String PROTOCOL = "1";
    public static SimpleChannel CHANNEL;

    public static void register() {
        // Accept any version (including "absent") so that players WITHOUT the mod can still join the server.
        CHANNEL = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(ServerTransferMod.MODID, "main"))
                .networkProtocolVersion(() -> PROTOCOL)
                .clientAcceptedVersions(v -> true)
                .serverAcceptedVersions(v -> true)
                .simpleChannel();

        CHANNEL.registerMessage(
                0,
                TransferPacket.class,
                TransferPacket::encode,
                TransferPacket::decode,
                TransferPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
}
