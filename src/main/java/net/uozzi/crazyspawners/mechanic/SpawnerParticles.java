package net.uozzi.crazyspawners.mechanic;

import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class SpawnerParticles {
    private static final String KEY = "ParticleOptions";
    private static final Codec<List<ParticleOptions>> CODEC = ParticleTypes.CODEC.listOf();

    private SpawnerParticles() {
    }

    public static List<ParticleOptions> of(BlockEntity blockEntity) {
        BaseSpawner spawner = SpawnerBlocks.getSpawner(blockEntity);
        return spawner == null ? List.of() : of(spawner.save(new CompoundTag()));
    }

    public static List<ParticleOptions> of(CompoundTag spawnerTag) {
        if (!spawnerTag.contains(KEY)) {
            return List.of();
        }
        return CODEC.parse(NbtOps.INSTANCE, spawnerTag.get(KEY)).result().orElse(List.of());
    }

    public static void send(ServerLevel level, List<ParticleOptions> spawnerParticles, ParticleOptions fallback,
            double x, double y, double z, int count, double spreadX, double spreadY, double spreadZ, double speed) {
        if (spawnerParticles.isEmpty()) {
            level.sendParticles(fallback, x, y, z, count, spreadX, spreadY, spreadZ, speed);
            return;
        }
        int each = Math.max(1, count / spawnerParticles.size());
        for (ParticleOptions particle : spawnerParticles) {
            level.sendParticles(particle, x, y, z, each, spreadX, spreadY, spreadZ, speed);
        }
    }
}
