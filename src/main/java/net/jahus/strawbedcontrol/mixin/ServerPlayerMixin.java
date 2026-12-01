package net.jahus.strawbedcontrol.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.jahus.strawbedcontrol.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Unique private BlockPos strawbedcontrol$sleepPos;
    @Unique private float strawbedcontrol$yRot;
    @Unique private float strawbedcontrol$xRot;

    // getSleepingPos() is emptied by LivingEntity.stopSleeping(); we capture it beforehand.
    @Inject(
            method = "stopSleepInBed(ZZ)V",
            at = @At("HEAD")
    )
    private void strawbedcontrol$captureSleepPos(boolean forcefulWakeUp, boolean updateLevelList, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        this.strawbedcontrol$sleepPos = self.getSleepingPos().orElse(null);
        this.strawbedcontrol$yRot = self.getYRot();
        this.strawbedcontrol$xRot = self.getXRot();
    }

    // After onStopSleeping: if the bed has survived, set the spawn point
    @Inject(method = "stopSleepInBed(ZZ)V", at = @At("TAIL"))
    private void strawbedcontrol$setSpawnOnWake(boolean forcefulWakeUp, boolean updateLevelList, CallbackInfo ci) {
        BlockPos pos = this.strawbedcontrol$sleepPos;
        this.strawbedcontrol$sleepPos = null;
        if (pos == null || forcefulWakeUp || !ModConfig.setSpawnPoint) {
            // optional or hardcoded forcefulWakeUp? we leave it hardcoded.
            // if the player is woken by a mob or damage, no need to set the spawn point
            // however, if the player exits the straw bed, this doesn't count and the spawn point is set
            // should we prevent that? (by checking isSleepingLongEnough or similar)
            return;
        }
        // Check if it's a straw bed
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (!self.level().getBlockState(pos).is(Blocks.STRAW_BED)) {
            return;
        }
        self.setRespawnPosition(
            new ServerPlayer.RespawnConfig(
                LevelData.RespawnData.of(self.level().dimension(), pos, this.strawbedcontrol$yRot, this.strawbedcontrol$xRot),
                false),
            true);
    }

    // Respawn: vanilla rereads BedRule.canSetSpawn (always NEVER for straw bed).
    @ModifyExpressionValue(
            method = "findRespawnAndUseSpawnBlock(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)Ljava/util/Optional;",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/attribute/BedRule;canSetSpawn(Lnet/minecraft/world/level/Level;)Z"
            )
    )
    private static boolean strawbedcontrol$allowStrawBedRespawn(
        boolean original,
        @Local(argsOnly = true) ServerLevel level,
        @Local(argsOnly = true) ServerPlayer.RespawnConfig config
    ) {
        // if already decided (true) or we don't set the spawn point
        if (original || !ModConfig.setSpawnPoint) {
            return original;
        }
        // if original == false and we want to set the spawn point
        return level.getBlockState(config.respawnData().pos()).is(Blocks.STRAW_BED);
    }
}
