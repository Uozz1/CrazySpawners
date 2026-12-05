package net.uozzi.crazyspawners.compatmixin.ars_nouveau;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hollingsworth.arsnouveau.common.block.tile.DrygmyTile;

import net.minecraft.world.entity.LivingEntity;
import net.uozzi.crazyspawners.compat.ArsNouveauCompat;

@Mixin(value = DrygmyTile.class, remap = false)
public abstract class DrygmyTileMixin {
    @Shadow
    private List<LivingEntity> nearbyEntities;

    @Inject(method = "refreshEntitiesAndBonus",
            at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;", ordinal = 1))
    private void crazyspawners$skipNoDropMobs(CallbackInfo ci) {
        if (ArsNouveauCompat.drygmyIgnoresNoDropMobs()) {
            this.nearbyEntities.removeIf(ArsNouveauCompat::hasNoDrops);
        }
    }
}
