package net.uozzi.crazyspawners.mechanic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerBreakProgress {
    public static final String PROGRESS_KEY = CrazySpawners.MODID + ":break_progress";
    private static final int RESEND_INTERVAL = 100;

    private static final Map<UUID, Mining> MINING = new HashMap<>();
    private static final Set<Crack> CRACKS = new HashSet<>();

    private record Mining(ServerLevel level, BlockPos pos) {
    }

    private record Crack(ServerLevel level, BlockPos pos) {
    }

    private SpawnerBreakProgress() {
    }

    public static float getProgress(BlockEntity spawnerEntity) {
        return spawnerEntity.getPersistentData().getFloat(PROGRESS_KEY);
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
            MINING.remove(player.getUUID());
            return;
        }
        if (!Config.SPAWNER_KEEP_BREAK_PROGRESS.get() || player.isCreative() || player.isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos().immutable();
        BlockEntity spawnerEntity = SpawnerBlocks.getSpawnerEntity(level, pos);
        if (spawnerEntity == null) {
            return;
        }
        MINING.put(player.getUUID(), new Mining(level, pos));
        float progress = getProgress(spawnerEntity);
        if (progress > 0.0F) {
            sendCrack(level, pos, progress);
            CRACKS.add(new Crack(level, pos));
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (MINING.isEmpty() && CRACKS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Mining>> it = MINING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Mining> entry = it.next();
            if (!tickMining(event, entry.getKey(), entry.getValue())) {
                it.remove();
            }
        }

        if (event.getServer().getTickCount() % RESEND_INTERVAL == 0) {
            CRACKS.removeIf(crack -> {
                if (!crack.level().isLoaded(crack.pos())) {
                    return false;
                }
                BlockEntity spawnerEntity = SpawnerBlocks.getSpawnerEntity(crack.level(), crack.pos());
                if (spawnerEntity == null) {
                    return true;
                }
                float progress = getProgress(spawnerEntity);
                if (progress <= 0.0F) {
                    return true;
                }
                sendCrack(crack.level(), crack.pos(), progress);
                return false;
            });
        }
    }

    @SubscribeEvent
    public static void onChunkSent(ChunkWatchEvent.Sent event) {
        if (!Config.SPAWNER_KEEP_BREAK_PROGRESS.get()) {
            return;
        }
        for (BlockEntity blockEntity : event.getChunk().getBlockEntities().values()) {
            if (SpawnerBlocks.isSpawnerEntity(blockEntity)) {
                float progress = getProgress(blockEntity);
                if (progress > 0.0F) {
                    BlockPos pos = blockEntity.getBlockPos();
                    event.getPlayer().connection.send(new ClientboundBlockDestructionPacket(crackId(pos), pos, stage(progress)));
                    CRACKS.add(new Crack(event.getLevel(), pos));
                }
            }
        }
    }

    private static boolean tickMining(ServerTickEvent.Post event, UUID uuid, Mining mining) {
        ServerPlayer player = event.getServer().getPlayerList().getPlayer(uuid);
        ServerLevel level = mining.level();
        BlockPos pos = mining.pos();
        if (player == null || player.level() != level || player.isCreative() || player.isSpectator()
                || !player.canInteractWithBlock(pos, 1.0)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        BlockEntity spawnerEntity = SpawnerBlocks.getSpawnerEntity(level, pos);
        if (spawnerEntity == null) {
            return false;
        }

        float progress = getProgress(spawnerEntity) + state.getDestroyProgress(player, level, pos);
        if (progress >= 1.0F) {
            spawnerEntity.getPersistentData().remove(PROGRESS_KEY);
            level.destroyBlockProgress(crackId(pos), pos, -1);
            CRACKS.remove(new Crack(level, pos));
            player.gameMode.destroyBlock(pos);
            return false;
        }
        spawnerEntity.getPersistentData().putFloat(PROGRESS_KEY, progress);
        spawnerEntity.setChanged();
        sendCrack(level, pos, progress);
        if (event.getServer().getTickCount() % Config.MINING_SOUND_INTERVAL_TICKS.get() == 0) {
            playMiningSound(level, pos, progress);
        }
        CRACKS.add(new Crack(level, pos));
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level) || !event.getState().is(SpawnerBreakHandler.SPAWNERS)) {
            return;
        }
        int particles = Config.BREAK_SOUL_PARTICLES.get();
        if (particles > 0) {
            BlockPos pos = event.getPos();
            SpawnerParticles.send(level, SpawnerParticles.of(level.getBlockEntity(pos)), ParticleTypes.SOUL,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, particles, 0.3, 0.3, 0.3, 0.15);
        }
        SoundEvent sound = soundFromConfig(Config.BREAK_SOUND.get());
        if (sound != null) {
            level.playSound(null, event.getPos(), sound, SoundSource.BLOCKS,
                    Config.BREAK_SOUND_VOLUME.get().floatValue(), Config.BREAK_SOUND_PITCH.get().floatValue());
        }
    }

    public static SoundEvent soundFromConfig(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null || name.isEmpty() ? null : BuiltInRegistries.SOUND_EVENT.get(id);
    }

    private static void playMiningSound(ServerLevel level, BlockPos pos, float progress) {
        SoundEvent sound = soundFromConfig(Config.MINING_SOUND.get());
        if (sound == null) {
            return;
        }
        float minPitch = Config.MINING_SOUND_MIN_PITCH.get().floatValue();
        float maxPitch = Config.MINING_SOUND_MAX_PITCH.get().floatValue();
        float pitch = Mth.lerp(progress, minPitch, maxPitch);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, Config.MINING_SOUND_VOLUME.get().floatValue(), pitch);
    }

    private static void sendCrack(ServerLevel level, BlockPos pos, float progress) {
        level.destroyBlockProgress(crackId(pos), pos, stage(progress));
    }

    private static int stage(float progress) {
        return Mth.clamp((int) (progress * 10.0F), 0, 9);
    }

    private static int crackId(BlockPos pos) {
        return -1 - (int) (pos.asLong() & Integer.MAX_VALUE);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        MINING.clear();
        CRACKS.clear();
    }
}
