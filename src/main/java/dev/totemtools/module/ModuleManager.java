package dev.totemtools.module;

import net.minecraft.client.MinecraftClient;

import java.util.List;

public final class ModuleManager {
    public static final AutoTotem AUTO_TOTEM = new AutoTotem();
    public static final StorageFinder STORAGE = new StorageFinder();
    public static final Fullbright FULLBRIGHT = new Fullbright();
    public static final List<Module> ALL = List.of(AUTO_TOTEM, STORAGE, FULLBRIGHT);

    private ModuleManager() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        for (Module m : ALL) if (m.isEnabled()) m.onTick();
    }
}
