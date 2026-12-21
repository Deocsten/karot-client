package dev.karot.client.hud;

import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;

public class PotionStatusHud extends HudModule {
    public PotionStatusHud() {
        super("potions", "Potion Status", "Active potion effects with time left.", true, 4, 320, false);
    }

    private List<String> lines() {
        List<String> out = new ArrayList<String>();
        if (mc.thePlayer != null) {
            for (PotionEffect e : mc.thePlayer.getActivePotionEffects()) {
                out.add(I18n.format(e.getEffectName()) + " " + (e.getAmplifier() + 1) + "  " + Potion.getDurationString(e));
            }
        }
        if (out.isEmpty()) out.add("Potion Status");
        return out;
    }

    @Override
    public int width() {
        int w = 0;
        for (String s : lines()) w = Math.max(w, mc.fontRendererObj.getStringWidth(s));
        return w + 8;
    }

    @Override public int height() { return lines().size() * 11 + 4; }

    @Override
    protected void draw() {
        int y = 3;
        for (String s : lines()) {
            drawText(s, 4, y);
            y += 11;
        }
    }
}
