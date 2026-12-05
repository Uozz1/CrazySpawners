package net.uozzi.crazyspawners.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakHandler;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakProgress;
import net.uozzi.crazyspawners.mechanic.SpawnerParticles;
import net.uozzi.crazyspawners.mechanic.SpawnerMobs;

public final class ArsNouveauCompat {
    public static final String MODID = "ars_nouveau";
    private static final boolean LOADED = ModList.get().isLoaded(MODID);

    private static long lastSoundTick = -1;
    private static long lastSoundPos;

    private ArsNouveauCompat() {
    }

    public static boolean isLoaded() {
        return LOADED;
    }

    public static boolean blockSpellBreak(Level level, BlockPos pos) {
        if (!Config.SPEC.isLoaded() || !Config.ARS_BLOCK_SPELL_BREAK.get() || !level.getBlockState(pos).is(SpawnerBreakHandler.SPAWNERS)) {
            return false;
        }
        if (level instanceof ServerLevel serverLevel) {
            playBlockedEffect(serverLevel, pos);
        }
        return true;
    }

    private static void playBlockedEffect(ServerLevel level, BlockPos pos) {
        long now = level.getGameTime();
        if (now == lastSoundTick && pos.asLong() == lastSoundPos) {
            return;
        }
        lastSoundTick = now;
        lastSoundPos = pos.asLong();
        SoundEvent sound = SpawnerBreakProgress.soundFromConfig(Config.ARS_BLOCKED_SOUND.get());
        if (sound != null) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS,
                    Config.ARS_BLOCKED_SOUND_VOLUME.get().floatValue(), Config.ARS_BLOCKED_SOUND_PITCH.get().floatValue());
        }
        SpawnerParticles.send(level, SpawnerParticles.of(level.getBlockEntity(pos)), ParticleTypes.SOUL_FIRE_FLAME,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.4, 0.4, 0.4, 0.02);
    }

    public static boolean drygmyIgnoresNoDropMobs() {
        return Config.SPEC.isLoaded() && Config.ARS_DRYGMY_RESPECTS_NO_DROPS.get();
    }

    public static boolean hasNoDrops(Entity entity) {
        return SpawnerMobs.hasNoDrops(entity);
    }
}
