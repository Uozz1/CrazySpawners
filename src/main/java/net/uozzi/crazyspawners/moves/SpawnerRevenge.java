package net.uozzi.crazyspawners.moves;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakHandler;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakProgress;
import net.uozzi.crazyspawners.mechanic.SpawnerParticles;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerRevenge {
    private static final int PARTICLE_INTERVAL_TICKS = 4;

    private static final List<Soul> ACTIVE = new ArrayList<>();

    private SpawnerRevenge() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !Config.REVENGE_ENABLED.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getState().is(SpawnerBreakHandler.SPAWNERS)) {
            return;
        }
        Player player = event.getPlayer();
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (level.getRandom().nextDouble() >= Config.REVENGE_CHANCE.get()) {
            return;
        }
        BlockPos pos = event.getPos().immutable();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        SpawnerBurst burst = SpawnerBurst.create(level, pos, blockEntity);
        if (burst == null) {
            return;
        }

        SoundEvent lament = SpawnerBreakProgress.soundFromConfig(Config.REVENGE_SOUND.get());
        if (lament != null) {
            level.playSound(null, pos, lament, SoundSource.HOSTILE,
                    Config.REVENGE_SOUND_VOLUME.get().floatValue(), Config.REVENGE_SOUND_PITCH.get().floatValue());
        }
        ACTIVE.add(new Soul(level, pos, burst));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ACTIVE.isEmpty()) {
            ACTIVE.removeIf(Soul::tick);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }

    private static final class Soul {
        private final ServerLevel level;
        private final BlockPos pos;
        private final double x;
        private final double y;
        private final double z;
        private final SpawnerBurst burst;
        private final int interval;
        private int ticksUntilNext;
        private int spawnsLeft;
        private int age;

        private Soul(ServerLevel level, BlockPos pos, SpawnerBurst burst) {
            this.level = level;
            this.pos = pos;
            this.x = pos.getX() + 0.5;
            this.y = pos.getY() + 0.5;
            this.z = pos.getZ() + 0.5;
            this.burst = burst;
            this.interval = Config.REVENGE_INTERVAL_TICKS.get();
            this.ticksUntilNext = Config.REVENGE_DELAY_TICKS.get();
            this.spawnsLeft = Config.REVENGE_SPAWN_COUNT.get();
        }

        boolean tick() {
            if (!level.shouldTickBlocksAt(pos)) {
                return false;
            }
            age++;
            if (age % PARTICLE_INTERVAL_TICKS == 0) {
                showSoul();
            }
            if (!level.hasNearbyAlivePlayer(x, y, z, Config.REVENGE_PLAYER_RANGE.get())) {
                return false;
            }
            if (--ticksUntilNext > 0) {
                return false;
            }
            ticksUntilNext = interval;
            double minDistance = Config.REVENGE_MIN_DISTANCE.get();
            boolean skip = !Config.REVENGE_IGNORES_MAX_NEARBY.get()
                    && burst.tooManyNearby(new AABB(pos).inflate(minDistance + burst.spawnRange()));
            if (!skip) {
                burst.spawnAround(x, pos.getY(), z, minDistance, level.getRandom());
            }
            if (--spawnsLeft <= 0) {
                vanish();
                return true;
            }
            return false;
        }

        private void showSoul() {
            int count = Config.REVENGE_PARTICLES.get();
            if (count > 0) {
                SpawnerParticles.send(level, burst.particles(), ParticleTypes.SOUL, x, y, z, count, 0.25, 0.35, 0.25, 0.02);
                SpawnerParticles.send(level, burst.particles(), ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.2, 0.3, 0.2, 0.01);
            }
        }

        private void vanish() {
            SpawnerParticles.send(level, burst.particles(), ParticleTypes.SOUL, x, y, z, 40, 0.3, 0.4, 0.3, 0.12);
            SpawnerParticles.send(level, burst.particles(), ParticleTypes.SCULK_SOUL, x, y, z, 15, 0.3, 0.4, 0.3, 0.05);
            SoundEvent sound = SpawnerBreakProgress.soundFromConfig("minecraft:particle.soul_escape");
            if (sound != null) {
                level.playSound(null, pos, sound, SoundSource.HOSTILE, 2.0F, 0.6F);
            }
        }
    }
}
