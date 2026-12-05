package net.uozzi.crazyspawners.moves;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.uozzi.crazyspawners.*;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakHandler;
import net.uozzi.crazyspawners.mechanic.SpawnerMobs;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerAmbush {
    private static final String TRIGGERED_KEY = CrazySpawners.MODID + ":ambush_triggered";
    private static final String AMBUSH_MOB_KEY = CrazySpawners.MODID + ":ambush_mob";

    private static final List<Ambush> ACTIVE = new ArrayList<>();

    private SpawnerAmbush() {
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START || !Config.AMBUSH_ENABLED.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos).is(SpawnerBreakHandler.SPAWNERS)) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null || blockEntity.getPersistentData().getBoolean(TRIGGERED_KEY)) {
            return;
        }

        Ambush ambush = Ambush.create(level, pos, blockEntity, player);
        if (ambush == null) {
            return;
        }
        blockEntity.getPersistentData().putBoolean(TRIGGERED_KEY, true);
        blockEntity.setChanged();
        if (level.getRandom().nextDouble() >= Config.AMBUSH_CHANCE.get()) {
            return;
        }
        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F);
        ACTIVE.add(ambush);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ACTIVE.isEmpty()) {
            ACTIVE.removeIf(Ambush::tick);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }

    public static boolean isAmbushMob(Entity entity) {
        return entity.getPersistentData().getBoolean(AMBUSH_MOB_KEY);
    }

    static void markAmbushMob(Entity entity) {
        boolean noDrops = !Config.AMBUSH_MOBS_DROP_LOOT.get();
        entity.getSelfAndPassengers().forEach(e -> {
            e.getPersistentData().putBoolean(AMBUSH_MOB_KEY, true);
            if (noDrops) {
                SpawnerMobs.markNoDrops(e);
            }
        });
    }

    private static final class Ambush {
        private final ServerLevel level;
        private final UUID playerId;
        private final SpawnerBurst burst;
        private final int interval;
        private int ticksUntilNext;
        private int mobsLeft;

        private Ambush(ServerLevel level, ServerPlayer player, SpawnerBurst burst) {
            this.level = level;
            this.playerId = player.getUUID();
            this.burst = burst;
            this.interval = Config.AMBUSH_INTERVAL_TICKS.get();
            this.ticksUntilNext = Config.AMBUSH_DELAY_TICKS.get();
            this.mobsLeft = Config.AMBUSH_MOB_COUNT.get();
        }

        static Ambush create(ServerLevel level, BlockPos pos, BlockEntity blockEntity, ServerPlayer player) {
            SpawnerBurst burst = SpawnerBurst.create(level, pos, blockEntity);
            return burst == null ? null : new Ambush(level, player, burst);
        }

        boolean tick() {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null || !player.isAlive() || player.level() != level) {
                return true;
            }
            if (--ticksUntilNext > 0) {
                return false;
            }
            ticksUntilNext = interval;
            double minDistance = Config.AMBUSH_MIN_DISTANCE.get();
            if (!Config.AMBUSH_IGNORES_MAX_NEARBY.get()
                    && burst.tooManyNearby(player.getBoundingBox().inflate(minDistance + burst.spawnRange()))) {
                return --mobsLeft <= 0;
            }
            burst.spawnAround(player.getX(), player.getBlockY(), player.getZ(), minDistance, level.getRandom());
            return --mobsLeft <= 0;
        }
    }
}
