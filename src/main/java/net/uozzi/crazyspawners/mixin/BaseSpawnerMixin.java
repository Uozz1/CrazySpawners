package net.uozzi.crazyspawners.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.uozzi.crazyspawners.mechanic.SpawnerValues;

@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin {
    @Inject(method = "serverTick", at = @At("HEAD"))
    private void crazyspawners$beforeServerTick(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        SpawnerValues.beforeServerTick((BaseSpawnerAccessor) this, level, pos);
    }

    @Inject(method = "serverTick", at = @At("RETURN"))
    private void crazyspawners$restoreNearbyLimit(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        SpawnerValues.afterServerTick((BaseSpawnerAccessor) this);
    }
}
