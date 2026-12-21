package dev.karot.client.mixin;

import dev.karot.client.input.MenuNavigator;
import dev.karot.client.module.impl.ArrowControlsModule;
import dev.karot.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.List;

/** Arrow keys + Enter navigate any button-based menu (Bedrock style). */
@Mixin(GuiScreen.class)
public abstract class MixinGuiScreen {
    @Shadow protected List<GuiButton> buttonList;

    @Shadow protected abstract void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException;

    @Shadow protected abstract void mouseReleased(int mouseX, int mouseY, int state);

    @Unique private GuiButton karot$focus;
    @Unique private boolean karot$active;
    @Unique private int karot$lastMouseX;
    @Unique private int karot$lastMouseY;

    @Inject(method = "handleKeyboardInput", at = @At("HEAD"), cancellable = true)
    private void karot$arrowNavigation(CallbackInfo ci) throws IOException {
        if (!ArrowControlsModule.menuNavigation() || !Keyboard.getEventKeyState()) return;
        if (buttonList == null || buttonList.isEmpty()) return;
        if (!MenuNavigator.isNavigable((GuiScreen) (Object) this)) return;

        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN || key == Keyboard.KEY_LEFT || key == Keyboard.KEY_RIGHT) {
            GuiButton target = MenuNavigator.next(buttonList, karot$focus, key);
            if (target != null) {
                karot$focus = target;
                karot$active = true;
                Minecraft.getMinecraft().getSoundHandler()
                        .playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
            }
            ci.cancel();
        } else if ((key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER)
                && karot$active && karot$focus != null && buttonList.contains(karot$focus)
                && karot$focus.enabled && karot$focus.visible && !MenuNavigator.isSlider(karot$focus)) {
            // simulate a real click so Forge's button events fire as usual
            int x = karot$focus.xPosition + 1;
            int y = karot$focus.yPosition + 1;
            mouseClicked(x, y, 0);
            mouseReleased(x, y, 0);
            ci.cancel();
        }
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    private void karot$drawFocus(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!karot$active) {
            karot$lastMouseX = mouseX;
            karot$lastMouseY = mouseY;
            return;
        }
        if (mouseX != karot$lastMouseX || mouseY != karot$lastMouseY) { // mouse moved -> hand control back to it
            karot$active = false;
            return;
        }
        GuiButton b = karot$focus;
        if (!ArrowControlsModule.menuNavigation() || b == null || buttonList == null || !buttonList.contains(b)) return;
        RenderUtil.outline(b.xPosition - 2, b.yPosition - 2, b.width + 4, b.height + 4, 1, 0xFFFF8A1F);
    }
}
