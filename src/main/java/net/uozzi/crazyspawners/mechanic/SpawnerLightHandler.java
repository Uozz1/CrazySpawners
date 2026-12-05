package net.uozzi.crazyspawners.mechanic;

import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerLightHandler {
    private SpawnerLightHandler() {
    }

    @SubscribeEvent
    public static void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (event.getDefaultResult() || event.getResult() != MobSpawnEvent.SpawnPlacementCheck.Result.DEFAULT
                || !appliesTo(event.getSpawnType(), event.getEntityType())) {
            return;
        }
        if (event.getLevel().getDifficulty() != Difficulty.PEACEFUL) {
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.SUCCEED);
        }
    }

    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        Mob mob = event.getEntity();
        if (event.getResult() != MobSpawnEvent.PositionCheck.Result.DEFAULT || !appliesTo(event.getSpawnType(), mob.getType())) {
            return;
        }
        if (mob.checkSpawnObstruction(event.getLevel())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.SUCCEED);
        }
    }

    private static boolean appliesTo(MobSpawnType spawnType, EntityType<?> type) {
        return spawnType == MobSpawnType.SPAWNER
                && Config.SPAWNER_IGNORE_LIGHT.get()
                && type.getCategory() == MobCategory.MONSTER
                && SpawnPlacements.getPlacementType(type) != SpawnPlacementTypes.IN_WATER;
    }
}
