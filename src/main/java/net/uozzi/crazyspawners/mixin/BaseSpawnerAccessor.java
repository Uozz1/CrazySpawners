package net.uozzi.crazyspawners.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.level.BaseSpawner;

@Mixin(BaseSpawner.class)
public interface BaseSpawnerAccessor {
    @Accessor("spawnDelay")
    int crazyspawners$getSpawnDelay();

    @Accessor("spawnDelay")
    void crazyspawners$setSpawnDelay(int delay);

    @Accessor("minSpawnDelay")
    int crazyspawners$getMinSpawnDelay();

    @Accessor("minSpawnDelay")
    void crazyspawners$setMinSpawnDelay(int delay);

    @Accessor("maxSpawnDelay")
    int crazyspawners$getMaxSpawnDelay();

    @Accessor("maxSpawnDelay")
    void crazyspawners$setMaxSpawnDelay(int delay);

    @Accessor("spawnCount")
    void crazyspawners$setSpawnCount(int count);

    @Accessor("requiredPlayerRange")
    int crazyspawners$getRequiredPlayerRange();

    @Accessor("requiredPlayerRange")
    void crazyspawners$setRequiredPlayerRange(int range);

    @Accessor("spawnRange")
    void crazyspawners$setSpawnRange(int range);

    @Accessor("maxNearbyEntities")
    int crazyspawners$getMaxNearbyEntities();

    @Accessor("maxNearbyEntities")
    void crazyspawners$setMaxNearbyEntities(int max);
}
