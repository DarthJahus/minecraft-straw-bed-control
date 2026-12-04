package net.jahus.strawbedcontrol.mixin;

import net.jahus.strawbedcontrol.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StrawBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
		if (level.getRandom().nextDouble() >= ModConfig.breakChance) {
			ci.cancel();
		}
	}

	// Forge only: IForgeBlock#isBed defaults to "instanceof BedBlock", which excludes StrawBedBlock
	// (it extends AbstractBedBlock). LivingEntity#stopSleeping and #getBedOrientation depend on it.
	@Unique
    public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, Entity sleeper) {
		return true;
	}
}
