package dev.totemtools.module;

import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.*;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.*;

public class StorageFinder extends Module {
    public enum Kind {
        CHEST("Chest", 0xFFE0A04A), TRAPPED("Trapped", 0xFFE5604F), BARREL("Barrel", 0xFFB98A5E),
        SHULKER("Shulker", 0xFFB06BFF), ENDER("Ender", 0xFF3FD9B4), HOPPER("Hopper", 0xFF9AA4B5),
        DISPENSER("Dispenser", 0xFF7FA6FF), FURNACE("Furnace", 0xFFFF8A3D);

        public final String label; public final int color;
        Kind(String label, int color) { this.label = label; this.color = color; }
    }

    public record Hit(BlockPos pos, Kind kind, double dist) {}

    private final NumberSetting radius = add(new NumberSetting("Radius (blocks)", 16, 128, 64, 8));
    private final NumberSetting interval = add(new NumberSetting("Scan interval (ticks)", 5, 100, 20, 5));

    private int timer;
    private List<Hit> hits = List.of();
    private final EnumMap<Kind, Integer> counts = new EnumMap<>(Kind.class);

    public StorageFinder() {
        super("Storage Finder", "Scans loaded chunks and lists nearby containers.");
    }

    @Override
    protected void onEnable() { timer = 1000; }

    @Override
    protected void onDisable() { hits = List.of(); counts.clear(); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (++timer < interval.getInt()) return;
        timer = 0;
        scan(mc.world, mc.player);
    }

    private void scan(ClientWorld w, ClientPlayerEntity p) {
        int r = radius.getInt();
        int cr = (r >> 4) + 1;
        int pcx = p.getBlockPos().getX() >> 4, pcz = p.getBlockPos().getZ() >> 4;
        List<Hit> found = new ArrayList<>();
        EnumMap<Kind, Integer> c = new EnumMap<>(Kind.class);

        for (int dx = -cr; dx <= cr; dx++) {
            for (int dz = -cr; dz <= cr; dz++) {
                WorldChunk chunk = w.getChunkManager().getWorldChunk(pcx + dx, pcz + dz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    Kind k = classify(be);
                    if (k == null) continue;
                    BlockPos pos = be.getPos();
                    double ex = pos.getX() + 0.5 - p.getX();
                    double ey = pos.getY() + 0.5 - p.getY();
                    double ez = pos.getZ() + 0.5 - p.getZ();
                    double d = Math.sqrt(ex * ex + ey * ey + ez * ez);
                    if (d > r) continue;
                    found.add(new Hit(pos.toImmutable(), k, d));
                    c.merge(k, 1, Integer::sum);
                }
            }
        }
        found.sort(Comparator.comparingDouble(Hit::dist));
        hits = found;
        counts.clear();
        counts.putAll(c);
    }

    private Kind classify(BlockEntity be) {
        if (be instanceof ChestBlockEntity) {
            BlockState s = be.getCachedState();
            // count a double chest once
            if (s.contains(ChestBlock.CHEST_TYPE) && s.get(ChestBlock.CHEST_TYPE) == ChestType.RIGHT) return null;
            return be instanceof TrappedChestBlockEntity ? Kind.TRAPPED : Kind.CHEST;
        }
        if (be instanceof BarrelBlockEntity) return Kind.BARREL;
        if (be instanceof ShulkerBoxBlockEntity) return Kind.SHULKER;
        if (be instanceof EnderChestBlockEntity) return Kind.ENDER;
        if (be instanceof HopperBlockEntity) return Kind.HOPPER;
        if (be instanceof DispenserBlockEntity) return Kind.DISPENSER; // droppers extend this
        if (be instanceof AbstractFurnaceBlockEntity) return Kind.FURNACE;
        return null;
    }

    public List<Hit> nearest(int n) { return hits.subList(0, Math.min(n, hits.size())); }
    public int total() { return hits.size(); }
    public Map<Kind, Integer> counts() { return counts; }
}
