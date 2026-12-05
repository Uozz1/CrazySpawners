package net.uozzi.crazyspawners.mechanic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.mixin.BaseSpawnerAccessor;

public final class SpawnerValues {
    private static final String INITIAL_DELAY_KEY = CrazySpawners.MODID + ":initial_delay_applied";

    private static boolean ignoreNearbyLimit;
    private static int savedMaxNearby = -1;

    private SpawnerValues() {
    }

    public static boolean isIgnoringNearbyLimit() {
        return ignoreNearbyLimit;
    }

    public static void setIgnoreNearbyLimit(boolean value) {
        ignoreNearbyLimit = value;
    }

    public static void beforeServerTick(BaseSpawnerAccessor spawner, ServerLevel level, BlockPos pos) {
        if (appliesTo(level, pos)) {
            applyConfigValues(spawner, level, pos);
        }
        if (spawner.crazyspawners$getSpawnDelay() == warningTicks()
                && shouldWarn(level, pos, spawner.crazyspawners$getRequiredPlayerRange())) {
            playWarning(level, pos);
        }
        if (ignoreNearbyLimit && savedMaxNearby < 0) {
            savedMaxNearby = spawner.crazyspawners$getMaxNearbyEntities();
            spawner.crazyspawners$setMaxNearbyEntities(Integer.MAX_VALUE);
        }
    }

    public static void afterServerTick(BaseSpawnerAccessor spawner) {
        if (savedMaxNearby >= 0) {
            spawner.crazyspawners$setMaxNearbyEntities(savedMaxNearby);
            savedMaxNearby = -1;
        }
    }

    private static void applyConfigValues(BaseSpawnerAccessor spawner, ServerLevel level, BlockPos pos) {
        spawner.crazyspawners$setMaxNearbyEntities(Config.SPAWNER_MAX_NEARBY_ENTITIES.get());
        spawner.crazyspawners$setRequiredPlayerRange(Config.SPAWNER_REQUIRED_PLAYER_RANGE.get());
        spawner.crazyspawners$setSpawnRange(Config.SPAWNER_SPAWN_RANGE.get());
        spawner.crazyspawners$setMinSpawnDelay(minSpawnDelay());
        spawner.crazyspawners$setMaxSpawnDelay(maxSpawnDelay());
        if (takeInitialDelay(level, pos)) {
            spawner.crazyspawners$setSpawnDelay(Config.SPAWNER_INITIAL_DELAY.get());
        }
        if (spawner.crazyspawners$getSpawnDelay() == 0) {
            spawner.crazyspawners$setSpawnCount(rollSpawnCount(level.getRandom()));
        }
    }

    public static boolean appliesTo(ServerLevel level, BlockPos pos) {
        return Config.SPEC.isLoaded() && Config.SPAWNER_VALUES_ENABLED.get() && isSpawner(level, pos);
    }

    public static boolean isSpawner(ServerLevel level, BlockPos pos) {
        return SpawnerBlocks.getSpawnerEntity(level, pos) != null;
    }

    public static int warningTicks() {
        return Config.SPEC.isLoaded() && Config.SPAWN_WARNING_ENABLED.get() ? Config.SPAWN_WARNING_DELAY_TICKS.get() : -1;
    }

    public static boolean shouldWarn(ServerLevel level, BlockPos pos, int requiredPlayerRange) {
        return isSpawner(level, pos)
                && level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, requiredPlayerRange);
    }

    public static void playWarning(ServerLevel level, BlockPos pos) {
        SoundEvent sound = SpawnerBreakProgress.soundFromConfig(Config.SPAWN_WARNING_SOUND.get());
        if (sound != null) {
            level.playSound(null, pos, sound, SoundSource.HOSTILE, Config.SPAWN_WARNING_VOLUME.get().floatValue(), 1.0F);
        }
    }

    public static boolean takeInitialDelay(ServerLevel level, BlockPos pos) {
        BlockEntity spawnerEntity = level.getBlockEntity(pos);
        if (spawnerEntity == null) {
            return false;
        }
        CompoundTag data = spawnerEntity.getPersistentData();
        if (data.getBoolean(INITIAL_DELAY_KEY)) {
            return false;
        }
        data.putBoolean(INITIAL_DELAY_KEY, true);
        spawnerEntity.setChanged();
        return true;
    }

    public static int minSpawnDelay() {
        return Math.min(Config.SPAWNER_MIN_SPAWN_DELAY.get(), Config.SPAWNER_MAX_SPAWN_DELAY.get());
    }

    public static int maxSpawnDelay() {
        return Math.max(Config.SPAWNER_MIN_SPAWN_DELAY.get(), Config.SPAWNER_MAX_SPAWN_DELAY.get());
    }

    public static int rollSpawnCount(RandomSource random) {
        int min = Math.min(Config.SPAWNER_SPAWN_COUNT_MIN.get(), Config.SPAWNER_SPAWN_COUNT_MAX.get());
        int max = Math.max(Config.SPAWNER_SPAWN_COUNT_MIN.get(), Config.SPAWNER_SPAWN_COUNT_MAX.get());
        return random.nextIntBetweenInclusive(min, max);
    }
}
