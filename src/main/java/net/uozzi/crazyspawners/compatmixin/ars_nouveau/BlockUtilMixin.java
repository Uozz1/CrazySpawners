package net.uozzi.crazyspawners.compatmixin.ars_nouveau;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hollingsworth.arsnouveau.api.util.BlockUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.uozzi.crazyspawners.compat.ArsNouveauCompat;

@Mixin(value = BlockUtil.class, remap = false)
public abstract class BlockUtilMixin {
    @Inject(method = "breakExtraBlock", at = @At("HEAD"), cancellable = true)
    private static void crazyspawners$keepSpawner(ServerLevel level, BlockPos pos, ItemStack mainhand, UUID source,
                                                  boolean bypassTool, CallbackInfoReturnable<Boolean> cir) {
        if (ArsNouveauCompat.blockSpellBreak(level, pos)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "destroyBlockSafely", at = @At("HEAD"), cancellable = true)
    private static void crazyspawners$keepSpawnerSafely(Level level, BlockPos pos, boolean dropBlock, LivingEntity caster,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (ArsNouveauCompat.blockSpellBreak(level, pos)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "destroyBlockSafelyWithoutSound(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void crazyspawners$keepSpawnerSilently(Level level, BlockPos pos, boolean dropBlock, LivingEntity caster,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (ArsNouveauCompat.blockSpellBreak(level, pos)) {
            cir.setReturnValue(false);
        }
    }
}
