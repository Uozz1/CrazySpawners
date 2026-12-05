package net.uozzi.crazyspawners.mechanic;

import com.mojang.datafixers.util.Either;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.compat.EnhancedAICompat;
import net.uozzi.crazyspawners.moves.SpawnerAmbush;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerMobs {
    private static final String FROM_SPAWNER_KEY = CrazySpawners.MODID + ":from_spawner";
    private static final String NO_DROPS_KEY = CrazySpawners.MODID + ":no_drops";
    public static final String SPAWNED_COUNT_KEY = CrazySpawners.MODID + ":spawned_count";

    private SpawnerMobs() {
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.SPAWNER) {
            return;
        }
        Mob mob = event.getEntity();
        mark(mob);
        for (Entity passenger : mob.getIndirectPassengers()) {
            mark(passenger);
        }
        EnhancedAICompat.rollMiner(mob);
        if (!SpawnerAmbush.isAmbushMob(mob)) {
            countSpawn(event.getSpawner(), mob);
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (hasNoDrops(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (hasNoDrops(event.getEntity())) {
            event.setDroppedExperience(0);
        }
    }

    public static boolean isFromSpawner(Entity entity) {
        return entity.getPersistentData().getBoolean(FROM_SPAWNER_KEY);
    }

    public static boolean ignoresSunBurn(Entity entity) {
        return Config.SPAWNER_MOBS_IGNORE_SUN.get() && isFromSpawner(entity);
    }

    public static boolean hasNoDrops(Entity entity) {
        return entity.getPersistentData().getBoolean(NO_DROPS_KEY);
    }

    public static void markNoDrops(Entity entity) {
        entity.getPersistentData().putBoolean(NO_DROPS_KEY, true);
    }

    private static void countSpawn(Either<BlockEntity, Entity> spawner, Mob mob) {
        if (spawner == null) {
            return;
        }
        CompoundTag data = spawner.map(BlockEntity::getPersistentData, Entity::getPersistentData);
        int count = data.getInt(SPAWNED_COUNT_KEY) + 1;
        data.putInt(SPAWNED_COUNT_KEY, count);
        spawner.left().ifPresent(BlockEntity::setChanged);

        int limit = Config.SPAWNER_LOOT_LIMIT.get();
        if (limit > 0 && count > limit) {
            mob.getSelfAndPassengers().forEach(SpawnerMobs::markNoDrops);
        }
    }

    private static void mark(Entity entity) {
        entity.getPersistentData().putBoolean(FROM_SPAWNER_KEY, true);
    }
}
