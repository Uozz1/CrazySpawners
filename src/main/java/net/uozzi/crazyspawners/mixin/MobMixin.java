package net.uozzi.crazyspawners.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Mob;
import net.uozzi.crazyspawners.mechanic.SpawnerMobs;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "isSunBurnTick", at = @At("RETURN"), cancellable = true)
    private void crazyspawners$ignoreSunForSpawnerMobs(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && SpawnerMobs.ignoresSunBurn((Mob) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
