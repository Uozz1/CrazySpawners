package net.uozzi.crazyspawners.moves;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import net.uozzi.crazyspawners.mechanic.SpawnerBlocks;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakHandler;
import net.uozzi.crazyspawners.mechanic.SpawnerParticles;

final class SpawnerBurst {
    private static final int ATTEMPTS_PER_MOB = 10;

    private final ServerLevel level;
    private final BlockPos spawnerPos;
    private final SpawnData spawnData;
    private final EntityType<?> type;
    private final int spawnRange;
    private final int maxNearbyEntities;
    private final BaseSpawner spawner;
    private final List<ParticleOptions> particles;

    private SpawnerBurst(ServerLevel level, BlockPos spawnerPos, SpawnData spawnData, EntityType<?> type,
            int spawnRange, int maxNearbyEntities, BaseSpawner spawner, List<ParticleOptions> particles) {
        this.level = level;
        this.spawnerPos = spawnerPos.immutable();
        this.spawnData = spawnData;
        this.type = type;
        this.spawnRange = spawnRange;
        this.maxNearbyEntities = maxNearbyEntities;
        this.spawner = spawner;
        this.particles = particles;
    }

    static SpawnerBurst create(ServerLevel level, BlockPos pos, BlockEntity blockEntity) {
        BaseSpawner spawner = SpawnerBlocks.getSpawner(blockEntity);
        if (spawner == null) {
            return null;
        }
        CompoundTag tag = spawner.save(new CompoundTag());
        if (!tag.contains("SpawnData", Tag.TAG_COMPOUND)) {
            return null;
        }
        return SpawnData.CODEC.parse(NbtOps.INSTANCE, tag.get("SpawnData")).result()
                .flatMap(data -> EntityType.by(data.getEntityToSpawn())
                        .map(type -> new SpawnerBurst(level, pos, data, type, tag.getShort("SpawnRange"),
                                tag.getShort("MaxNearbyEntities"), spawner, SpawnerParticles.of(tag))))
                .orElse(null);
    }

    int spawnRange() {
        return spawnRange;
    }

    List<ParticleOptions> particles() {
        return particles;
    }

    boolean spawnAround(double centerX, double centerY, double centerZ, double minDistance, RandomSource random) {
        return trySpawnFar(centerX, centerY, centerZ, minDistance, random)
                || trySpawnNear(centerX, centerY, centerZ, random);
    }

    boolean tooManyNearby(AABB area) {
        return level.getEntities(type, area, EntitySelector.NO_SPECTATORS).size() >= maxNearbyEntities;
    }

    private boolean trySpawnFar(double centerX, double centerY, double centerZ, double minDistance, RandomSource random) {
        int baseY = Mth.floor(centerY);
        for (int attempt = 0; attempt < ATTEMPTS_PER_MOB; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = minDistance + random.nextDouble() * spawnRange;
            double x = Math.floor(centerX + Math.cos(angle) * distance) + 0.5;
            double z = Math.floor(centerZ + Math.sin(angle) * distance) + 0.5;
            for (int dy : new int[] {0, 1, -1, 2, -2}) {
                double y = baseY + dy;
                if (hasRoomOnGround(x, y, z)) {
                    if (trySpawnAt(x, y, z, random)) {
                        return true;
                    }
                    break;
                }
            }
        }
        return false;
    }

    private boolean trySpawnNear(double centerX, double centerY, double centerZ, RandomSource random) {
        BlockPos center = BlockPos.containing(centerX, centerY, centerZ);
        for (int attempt = 0; attempt < ATTEMPTS_PER_MOB; attempt++) {
            double x = center.getX() + (random.nextDouble() - random.nextDouble()) * spawnRange + 0.5;
            double y = center.getY() + random.nextInt(3) - 1;
            double z = center.getZ() + (random.nextDouble() - random.nextDouble()) * spawnRange + 0.5;
            if (trySpawnAt(x, y, z, random)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasRoomOnGround(double x, double y, double z) {
        BlockPos below = BlockPos.containing(x, y - 1, z);
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                && level.noCollision(type.getSpawnAABB(x, y, z));
    }

    private boolean trySpawnAt(double x, double y, double z, RandomSource random) {
        if (!level.noCollision(type.getSpawnAABB(x, y, z))) {
            return false;
        }
        BlockPos blockPos = BlockPos.containing(x, y, z);
        if (spawnData.getCustomSpawnRules().isPresent()) {
            if (!type.getCategory().isFriendly() && level.getDifficulty() == Difficulty.PEACEFUL) {
                return false;
            }
            if (!spawnData.getCustomSpawnRules().get().isValidPosition(blockPos, level)) {
                return false;
            }
        } else if (!SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.SPAWNER, blockPos, random)) {
            return false;
        }

        CompoundTag entityTag = spawnData.getEntityToSpawn();
        Entity entity = EntityType.loadEntityRecursive(entityTag, level, e -> {
            e.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
            return e;
        });
        if (entity == null) {
            return false;
        }
        SpawnerAmbush.markAmbushMob(entity);
        if (entity instanceof Mob mob) {
            if (!EventHooks.checkSpawnPositionSpawner(mob, level, MobSpawnType.SPAWNER, spawnData, spawner)) {
                return false;
            }
            boolean vanillaFinalize = entityTag.size() == 1 && entityTag.contains("id", Tag.TAG_STRING);
            EventHooks.finalizeMobSpawnSpawner(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.SPAWNER, null, spawner, vanillaFinalize);
            spawnData.getEquipment().ifPresent(mob::equip);
        }
        SpawnerAmbush.markAmbushMob(entity);
        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            return false;
        }

        playSpawnEffects(entity);
        level.gameEvent(entity, GameEvent.ENTITY_PLACE, blockPos);
        return true;
    }

    private void playSpawnEffects(Entity entity) {
        double halfWidth = entity.getBbWidth() / 2.0;
        double halfHeight = entity.getBbHeight() / 2.0;
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F);
        SpawnerParticles.send(level, particles, ParticleTypes.SOUL, entity.getX(), entity.getY() + halfHeight, entity.getZ(),
                20, halfWidth, halfHeight, halfWidth, 0.05);

        if (level.getBlockState(spawnerPos).is(SpawnerBreakHandler.SPAWNERS)) {
            if (particles.isEmpty()) {
                level.levelEvent(LevelEvent.PARTICLES_MOBBLOCK_SPAWN, spawnerPos, 0);
            } else {
                SpawnerParticles.send(level, particles, ParticleTypes.FLAME, spawnerPos.getX() + 0.5, spawnerPos.getY() + 0.5,
                        spawnerPos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.02);
            }
        }
        if (entity instanceof Mob mob) {
            mob.spawnAnim();
        }
    }
}
