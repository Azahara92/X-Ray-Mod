package de.xray.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.xray.XrayClient;
import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer", remap = false)
public abstract class SodiumFluidMixin {
    @Shadow @Final private QuadLightData quadLightData;
    @Shadow @Final private float[] brightness;
    @Inject(method = "updateQuad", at = @At("RETURN"), remap = false)
    private void xray$brightFluid(CallbackInfo ci) {
        if (XrayClient.enabled && XrayClient.fullBright) {
            Arrays.fill(quadLightData.lm, 0xF000F0);
            Arrays.fill(brightness, 1.0f);
        }
    }
    @Inject(method = "isFullBlockFluidSideVisible", at = @At("HEAD"), cancellable = true, remap = false)
    private void xray$showHiddenFluidSide(BlockGetter world, BlockPos pos, Direction direction, FluidState fluid, CallbackInfoReturnable<Boolean> cir) {
        if (!XrayClient.enabled) return;
        BlockState neighbor = world.getBlockState(pos.relative(direction));
        if (!XrayClient.isVisible(neighbor) && !neighbor.getFluidState().getType().isSame(fluid.getType())) cir.setReturnValue(true);
    }
    @Inject(method = "isFluidSideExposed", at = @At("HEAD"), cancellable = true, remap = false)
    private void xray$showFluidAgainstHiddenBlock(BlockAndTintGetter world, BlockState own, BlockPos neighborPos, Direction direction, float height, CallbackInfoReturnable<Boolean> cir) {
        if (XrayClient.enabled && height > 0 && !XrayClient.isVisible(world.getBlockState(neighborPos))) cir.setReturnValue(true);
    }
    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;hiddenFluidCulling:Z"), remap = false)
    private boolean xray$disableHiddenFluidCulling(boolean original) { return original && !XrayClient.enabled; }
}
