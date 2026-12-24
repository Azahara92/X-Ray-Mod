package de.xray.mixin;

import de.xray.XrayClient;
import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext", remap = false)
public abstract class SodiumModelMixin {
    @Shadow @Final protected QuadLightData quadLightData;
    @Inject(method = "isFaceCulled", at = @At("HEAD"), cancellable = true, remap = false)
    private void xray$showFaces(Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (XrayClient.enabled) cir.setReturnValue(false);
    }
    @ModifyVariable(method = "shadeQuad", at = @At("HEAD"), argsOnly = true, remap = false)
    private boolean xray$brightModels(boolean emissive) { return emissive || (XrayClient.enabled && XrayClient.fullBright); }
    @Inject(method = "shadeQuad", at = @At("RETURN"), remap = false)
    private void xray$noAmbientDarkening(CallbackInfo ci) {
        if (XrayClient.enabled && XrayClient.fullBright) Arrays.fill(quadLightData.br, 1.0f);
    }
}
