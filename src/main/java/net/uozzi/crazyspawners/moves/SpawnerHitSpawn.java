package net.uozzi.crazyspawners.moves;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.mechanic.SpawnerBlocks;
import net.uozzi.crazyspawners.mechanic.SpawnerValues;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerHitSpawn {
    private static final String READY_AT_KEY = CrazySpawners.MODID + ":hit_spawn_ready_at";

    private static final List<Pending> PENDING = new ArrayList<>();

    private record Pending(ServerLevel level, BlockPos pos, long spawnAt) {
    }

    private SpawnerHitSpawn() {
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START || !Config.HIT_SPAWN_ENABLED.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockEntity spawnerEntity = SpawnerBlocks.getSpawnerEntity(level, pos);
        if (spawnerEntity == null) {
            return;
        }

        CompoundTag data = spawnerEntity.getPersistentData();
        long now = level.getGameTime();
        if (now < data.getLong(READY_AT_KEY)) {
            return;
        }
        data.putLong(READY_AT_KEY, now + Config.HIT_SPAWN_COOLDOWN_TICKS.get());

        int warning = SpawnerValues.warningTicks();
        if (warning > 0) {
            SpawnerValues.playWarning(level, pos);
            PENDING.add(new Pending(level, pos.immutable(), now + warning));
        } else {
            forceSpawn(level, pos, spawnerEntity);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) {
            return;
        }
        PENDING.removeIf(pending -> {
            if (pending.level().getGameTime() < pending.spawnAt()) {
                return false;
            }
            if (pending.level().isLoaded(pending.pos())) {
                BlockEntity spawnerEntity = SpawnerBlocks.getSpawnerEntity(pending.level(), pending.pos());
                if (spawnerEntity != null) {
                    forceSpawn(pending.level(), pending.pos(), spawnerEntity);
                }
            }
            return true;
        });
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }

    private static void forceSpawn(ServerLevel level, BlockPos pos, BlockEntity spawnerEntity) {
        BaseSpawner spawner = SpawnerBlocks.getSpawner(spawnerEntity);
        CompoundTag tag = spawner.save(new CompoundTag());
        tag.putShort("Delay", (short) 0);
        spawner.load(level, pos, tag);
        SpawnerValues.setIgnoreNearbyLimit(Config.HIT_SPAWN_IGNORES_MAX_NEARBY.get());
        try {
            spawner.serverTick(level, pos);
        } finally {
            SpawnerValues.setIgnoreNearbyLimit(false);
        }
        spawnerEntity.setChanged();
        level.playSound(null, pos, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F);
    }
}
