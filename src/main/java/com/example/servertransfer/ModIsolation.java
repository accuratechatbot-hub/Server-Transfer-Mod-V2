package com.example.servertransfer;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.network.NetworkRegistry;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Temporarily hides other mods' network channels from Forge's login handshake.
 *
 * Forge refuses to join a server when one of the client's channels does not accept "absent" on the
 * other side (that is the "mismatched mod channel list" screen). The check in
 * {@code HandshakeHandler#handleServerModListOnClient} only loops over the channels registered in
 * {@code NetworkRegistry.instances}, so while only Forge's own channels and ours are in that map,
 * there is nothing left to reject. The hidden channels are put back by {@link #restore()}.
 */
public final class ModIsolation {
    private static final Logger LOGGER = LogUtils.getLogger();

    // Forge's own infrastructure channels (fml:handshake, fml:play, forge:split, minecraft:register ...)
    // and this mod's channel must stay registered.
    private static final Set<String> KEEP = Set.of("fml", "forge", "minecraft", ServerTransferMod.MODID);

    private static final Map<ResourceLocation, Object> HIDDEN = new HashMap<>();
    private static Map<ResourceLocation, Object> registry;

    private ModIsolation() {
    }

    @SuppressWarnings("unchecked")
    private static Map<ResourceLocation, Object> registry() {
        if (registry == null) {
            try {
                Field field = ObfuscationReflectionHelper.findField(NetworkRegistry.class, "instances");
                registry = (Map<ResourceLocation, Object>) field.get(null);
            } catch (Exception | LinkageError e) {
                LOGGER.error("Server Transfer could not access Forge's channel registry, mods will not be isolated", e);
            }
        }
        return registry;
    }

    /**
     * Hides every non-core channel.
     *
     * @return how many channels are hidden, or -1 if the registry could not be reached
     */
    public static synchronized int isolate() {
        if (!HIDDEN.isEmpty()) {
            return HIDDEN.size();
        }
        Map<ResourceLocation, Object> reg = registry();
        if (reg == null) {
            return -1;
        }
        synchronized (reg) {
            Iterator<Map.Entry<ResourceLocation, Object>> it = reg.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<ResourceLocation, Object> entry = it.next();
                if (!KEEP.contains(entry.getKey().getNamespace())) {
                    HIDDEN.put(entry.getKey(), entry.getValue());
                    it.remove();
                }
            }
        }
        LOGGER.info("Server Transfer hid {} mod channel(s) from the server handshake: {}", HIDDEN.size(), HIDDEN.keySet());
        return HIDDEN.size();
    }

    /** Puts every hidden channel back. Safe to call at any time. */
    public static synchronized void restore() {
        if (HIDDEN.isEmpty()) {
            return;
        }
        Map<ResourceLocation, Object> reg = registry();
        if (reg != null) {
            synchronized (reg) {
                reg.putAll(HIDDEN);
            }
        }
        LOGGER.info("Server Transfer restored {} mod channel(s)", HIDDEN.size());
        HIDDEN.clear();
    }
}
