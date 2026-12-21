package dev.karot.client.mixin;

import dev.karot.client.module.impl.EffectsModule;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {
    /** Camera shake when you take damage. */
    @Inject(method = "hurtCameraEffect", at = @At("HEAD"), cancellable = true)
    private void karot$noHurtShake(float partialTicks, CallbackInfo ci) {
        if (!EffectsModule.hurtShake()) ci.cancel();
    }
}
