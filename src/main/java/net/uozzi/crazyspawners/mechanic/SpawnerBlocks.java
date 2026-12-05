package net.uozzi.crazyspawners.mechanic;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

public final class SpawnerBlocks {
    private static final ClassValue<Method> GET_SPAWNER = new ClassValue<>() {
        @Override
        protected Method computeValue(Class<?> type) {
            try {
                Method method = type.getMethod("getSpawner");
                if (!Modifier.isStatic(method.getModifiers()) && BaseSpawner.class.isAssignableFrom(method.getReturnType())) {
                    return method;
                }
            } catch (NoSuchMethodException | SecurityException ignored) {
            }
            return null;
        }
    };

    private SpawnerBlocks() {
    }

    // check if block in the tag is a spawner block.

    public static BlockEntity getSpawnerEntity(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(SpawnerBreakHandler.SPAWNERS)) {
            return null;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return getSpawner(blockEntity) != null ? blockEntity : null;
    }

    public static boolean isSpawnerEntity(BlockEntity blockEntity) {
        return blockEntity != null && blockEntity.getBlockState().is(SpawnerBreakHandler.SPAWNERS)
                && getSpawner(blockEntity) != null;
    }

    // first checks for vanilla spawner, then for public "getSpawner()" methods

    public static BaseSpawner getSpawner(BlockEntity blockEntity) {
        if (blockEntity == null) {
            return null;
        }
        if (blockEntity instanceof SpawnerBlockEntity spawnerEntity) {
            return spawnerEntity.getSpawner();
        }
        Method method = GET_SPAWNER.get(blockEntity.getClass());
        if (method == null) {
            return null;
        }
        try {
            return (BaseSpawner) method.invoke(blockEntity);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
