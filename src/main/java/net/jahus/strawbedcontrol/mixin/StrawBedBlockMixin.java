package net.jahus.strawbedcontrol.mixin;

import net.jahus.strawbedcontrol.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StrawBedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla straw beds always call {@code destroyOnLeave} after sleep.
 * We cancel that when the configured break chance roll fails (or chance is 0).
 */
@Mixin(StrawBedBlock.class)
public abstract class StrawBedBlockMixin {

	@Inject(
			method = "destroyOnLeave(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void strawbedcontrol$onDestroyOnLeave(Level level, BlockPos pos, CallbackInfo ci) {
		if (level.isClientSide()) {
			return;
		}
		// break_chance 1.0 : always allow vanilla destroy; 0.0 : never destroy
		if (level.getRandom().nextDouble() >= ModConfig.breakChance) {
			ci.cancel();
		}
	}
}
