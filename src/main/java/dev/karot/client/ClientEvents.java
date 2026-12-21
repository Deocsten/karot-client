package dev.karot.client;

import dev.karot.client.gui.HudEditorScreen;
import dev.karot.client.gui.ModMenuScreen;
import dev.karot.client.hud.HudModule;
import dev.karot.client.module.Module;
import dev.karot.client.module.ModuleManager;
import dev.karot.client.module.impl.EffectsModule;
import dev.karot.client.module.impl.PerformanceModule;
import dev.karot.client.util.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** All Forge event hooks live here so modules stay small. */
public class ClientEvents {
    private static final int KAROT_BUTTON_ID = 0x4B41;
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Module m : ModuleManager.all()) {
            if (m.isEnabled()) m.onTick();
        }
        if (KarotClient.menuKey.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ModMenuScreen());
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        for (Module m : ModuleManager.all()) {
            if (m.isEnabled()) m.onRenderTick(e.renderTickTime);
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.gameSettings.showDebugInfo || mc.currentScreen instanceof HudEditorScreen) return;
        for (HudModule h : ModuleManager.hudModules()) {
            if (h.isEnabled()) h.render();
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.buttonstate) CpsTracker.click(e.button);
    }

    @SubscribeEvent
    public void onBlockOverlay(RenderBlockOverlayEvent e) {
        EffectsModule fx = EffectsModule.instance;
        if (fx == null || !fx.isEnabled()) return;
        if (e.overlayType == RenderBlockOverlayEvent.OverlayType.FIRE && !fx.fireOverlay()) {
            e.setCanceled(true);
        } else if (e.overlayType == RenderBlockOverlayEvent.OverlayType.WATER && !fx.waterOverlay()) {
            e.setCanceled(true);
        }
    }

    @SuppressWarnings("rawtypes")
    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre e) {
        PerformanceModule p = PerformanceModule.instance;
        if (p != null && p.shouldCull(e.entity)) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post e) {
        if (e.gui instanceof GuiMainMenu || e.gui instanceof GuiIngameMenu) {
            e.buttonList.add(new GuiButton(KAROT_BUTTON_ID, 6, 6, 84, 20, "Karot Menu"));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Post e) {
        if (e.button != null && e.button.id == KAROT_BUTTON_ID) {
            mc.displayGuiScreen(new ModMenuScreen());
        }
    }
}
