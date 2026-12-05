package net.uozzi.crazyspawners.compatmixin.twilightforest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.uozzi.crazyspawners.mechanic.SpawnerValues;
import net.uozzi.crazyspawners.mixin.BaseSpawnerAccessor;

@Pseudo
@Mixin(targets = "twilightforest.block.entity.spawner.SinisterSpawnerLogic")
public abstract class SinisterSpawnerLogicMixin extends BaseSpawner {
    @Inject(method = "serverTick", at = @At("HEAD"))
    private void crazyspawners$beforeServerTick(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        SpawnerValues.beforeServerTick((BaseSpawnerAccessor) this, level, pos);
    }

    @Inject(method = "serverTick", at = @At("RETURN"))
    private void crazyspawners$afterServerTick(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        SpawnerValues.afterServerTick((BaseSpawnerAccessor) this);
    }
}
