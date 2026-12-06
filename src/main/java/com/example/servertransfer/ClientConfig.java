package com.example.servertransfer;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ISOLATE_MODS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ISOLATE_MODS = builder
                .comment(
                        "Hide your other mods' network channels while connecting to a server you were transferred to,",
                        "so Forge does not refuse with 'mismatched mod channel list'. They are restored when you leave.",
                        "Set to false if you are transferring to a server that runs the same mods as you.")
                .define("isolateMods", true);
        SPEC = builder.build();
    }
}
