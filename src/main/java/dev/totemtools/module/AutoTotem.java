package dev.totemtools.module;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private final NumberSetting health = add(new NumberSetting("Health threshold", 1, 20, 20, 1));
    private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 0, 10, 1, 1));
    private int cooldown;

    public AutoTotem() {
        super("AutoTotem", "Keeps a totem of undying in your offhand.");
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (p.getHealth() + p.getAbsorptionAmount() > health.get()) return;
        if (p.currentScreenHandler != p.playerScreenHandler) return;

        int slot = findTotemSlot(p);
        if (slot == -1) return;
        // button 40 = swap with offhand
        mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
        cooldown = delay.getInt();
    }

    /** Returns a screen-handler slot id (9-35 main inventory, 36-44 hotbar) or -1. */
    private int findTotemSlot(ClientPlayerEntity p) {
        for (int i = 9; i < 36; i++)
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
        for (int i = 0; i < 9; i++)
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return 36 + i;
        return -1;
    }

    public int countTotems() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return 0;
        int n = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? 1 : 0;
        for (int i = 0; i < 36; i++)
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) n++;
        return n;
    }
}
