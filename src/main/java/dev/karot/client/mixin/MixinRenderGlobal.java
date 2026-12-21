package dev.karot.client.mixin;

import dev.karot.client.module.impl.EffectsModule;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal {
    /** The crack texture that grows on a block while you mine it. */
    @Inject(method = "drawBlockDamageTexture", at = @At("HEAD"), cancellable = true)
    private void karot$noCrack(Tessellator tessellator, WorldRenderer worldRenderer, Entity entity, float partialTicks, CallbackInfo ci) {
        if (!EffectsModule.blockCrack()) ci.cancel();
    }
}
