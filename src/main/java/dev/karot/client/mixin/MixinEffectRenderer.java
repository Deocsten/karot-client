package dev.karot.client.mixin;

import dev.karot.client.module.impl.EffectsModule;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
public abstract class MixinEffectRenderer {
    /** Particles shown while mining a block (vanilla signature). */
    @Inject(method = "addBlockHitEffects(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/EnumFacing;)V",
            at = @At("HEAD"), cancellable = true)
    private void karot$diggingVanilla(BlockPos pos, EnumFacing side, CallbackInfo ci) {
        if (!EffectsModule.diggingParticles()) ci.cancel();
    }

    /** Same, but the overload Forge adds and actually calls. Forge-added, so it has no obfuscation mapping (remap = false). */
    @Inject(method = "addBlockHitEffects(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/MovingObjectPosition;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void karot$diggingForge(BlockPos pos, MovingObjectPosition target, CallbackInfo ci) {
        if (!EffectsModule.diggingParticles()) ci.cancel();
    }

    /** Particles when a block finally breaks. */
    @Inject(method = "addBlockDestroyEffects", at = @At("HEAD"), cancellable = true)
    private void karot$breaking(BlockPos pos, IBlockState state, CallbackInfo ci) {
        if (!EffectsModule.breakParticles()) ci.cancel();
    }

    /** Critical / sharpness particles when hitting an entity. */
    @Inject(method = "emitParticleAtEntity", at = @At("HEAD"), cancellable = true)
    private void karot$hitParticles(Entity entity, EnumParticleTypes type, CallbackInfo ci) {
        if ((type == EnumParticleTypes.CRIT || type == EnumParticleTypes.CRIT_MAGIC) && !EffectsModule.hitParticles()) {
            ci.cancel();
        }
    }
}
