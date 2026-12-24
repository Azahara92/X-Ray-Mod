package de.xray.mixin;

import de.xray.XrayClient;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderState.class)
public abstract class BlockEntityLightMixin {
    @Inject(method = "extractBase", at = @At("RETURN"))
    private static void xray$brightBlockEntities(BlockEntity entity, BlockEntityRenderState state, ModelFeatureRenderer.CrumblingOverlay overlay, CallbackInfo ci) {
        if (XrayClient.enabled && XrayClient.fullBright) state.lightCoords = 0xF000F0;
    }
}
