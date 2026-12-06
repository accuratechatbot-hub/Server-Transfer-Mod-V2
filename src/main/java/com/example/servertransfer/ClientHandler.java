package com.example.servertransfer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientHandler {

    public static void handle(String address) {
        Minecraft mc = Minecraft.getInstance();
        if (!ServerAddress.isValidAddress(address)) {
            return;
        }

        // Always ask first, so a server can never silently move you to another one.
        String note = ClientConfig.ISOLATE_MODS.get() ? "\n\nYour other mods will be hidden from that server." : "";
        Screen previous = mc.screen;
        mc.setScreen(new ConfirmScreen(
                yes -> {
                    if (yes) {
                        connect(mc, address);
                    } else {
                        mc.setScreen(previous);
                    }
                },
                Component.literal("Server transfer"),
                Component.literal("This server wants to send you to:\n" + address + note + "\n\nDisconnect and connect?"),
                Component.literal("Connect"),
                Component.literal("Stay here")));
    }

    private static void connect(Minecraft mc, String address) {
        ServerAddress parsed = ServerAddress.parseString(address);
        ServerData data = new ServerData("Transfer", address, false);

        // Same sequence the vanilla pause menu's "Disconnect" button uses in 1.20.1.
        boolean local = mc.isLocalServer();
        if (mc.level != null) {
            mc.level.disconnect();
        }
        if (local) {
            mc.clearLevel(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
        } else {
            mc.clearLevel();
        }

        // Must come after clearLevel(): leaving the old server restores any channels hidden earlier.
        if (ClientConfig.ISOLATE_MODS.get()) {
            ModIsolation.isolate();
        }

        ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), mc, parsed, data, false);
    }
}
