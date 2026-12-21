package dev.karot.client.mixin;

import dev.karot.client.module.impl.PerformanceModule;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    /** glGetError() after every draw call is a classic 1.8.9 CPU sink. */
    @Inject(method = "checkGLError", at = @At("HEAD"), cancellable = true)
    private void karot$skipGlCheck(String message, CallbackInfo ci) {
        if (PerformanceModule.skipGlErrorCheck()) ci.cancel();
    }

    /** Throttle the frame rate while the window is in the background. */
    @Inject(method = "getLimitFramerate", at = @At("HEAD"), cancellable = true)
    private void karot$unfocusedFps(CallbackInfoReturnable<Integer> cir) {
        int limit = PerformanceModule.unfocusedFpsLimit();
        if (limit > 0 && !Display.isActive()) cir.setReturnValue(limit);
    }
}
