package dev.karot.client.hud;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ArmorStatusHud extends HudModule {
    private static final int ROW = 17;

    public ArmorStatusHud() {
        super("armor", "Armor Status", "Armor and held item with durability.", true, 4, 226, false);
    }

    @Override public int width() { return 62; }

    @Override public int height() { return ROW * 5; }

    @Override
    protected void draw() {
        EntityPlayer p = mc.thePlayer;
        if (p == null) {
            drawText("Armor Status", 2, 4);
            return;
        }
        ItemStack[] items = {
                p.getHeldItem(), p.inventory.armorInventory[3], p.inventory.armorInventory[2],
                p.inventory.armorInventory[1], p.inventory.armorInventory[0]
        };
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < items.length; i++) {
            ItemStack s = items[i];
            if (s == null) continue;
            int y = i * ROW;
            mc.getRenderItem().renderItemAndEffectIntoGUI(s, 0, y);
            if (s.isItemStackDamageable()) {
                drawText(String.valueOf(s.getMaxDamage() - s.getItemDamage()), 20, y + 4);
            } else if (s.stackSize > 1) {
                drawText("x" + s.stackSize, 20, y + 4);
            }
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableLighting();
    }
}
