package com.example.servertransfer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record TransferPacket(String address) {

    public static void encode(TransferPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.address(), 255);
    }

    public static TransferPacket decode(FriendlyByteBuf buf) {
        return new TransferPacket(buf.readUtf(255));
    }

    public static void handle(TransferPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.handle(packet.address())));
        ctx.get().setPacketHandled(true);
    }
}
