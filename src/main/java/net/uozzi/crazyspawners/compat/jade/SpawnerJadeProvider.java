package net.uozzi.crazyspawners.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.mechanic.SpawnerBlocks;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakHandler;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakProgress;
import net.uozzi.crazyspawners.mechanic.SpawnerMobs;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum SpawnerJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(CrazySpawners.MODID, "spawner");
    private static final String DATA = CrazySpawners.MODID;
    private static final String PROGRESS = "progress";
    private static final String LOOT_LEFT = "loot_left";
    private static final String LOOT_LIMIT = "loot_limit";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity spawnerEntity = accessor.getBlockEntity();
        if (!Config.SPEC.isLoaded() || !SpawnerBlocks.isSpawnerEntity(spawnerEntity)) {
            return;
        }
        CompoundTag saved = spawnerEntity.getPersistentData();
        CompoundTag out = new CompoundTag();

        out.putFloat(PROGRESS, saved.getFloat(SpawnerBreakProgress.PROGRESS_KEY));
        int limit = Config.SPAWNER_LOOT_LIMIT.get();
        if (limit > 0) {
            out.putInt(LOOT_LEFT, Math.max(0, limit - saved.getInt(SpawnerMobs.SPAWNED_COUNT_KEY)));
            out.putInt(LOOT_LIMIT, limit);
        }
        data.put(DATA, out);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!accessor.getBlockState().is(SpawnerBreakHandler.SPAWNERS)) {
            return;
        }
        CompoundTag data = accessor.getServerData().getCompound(DATA);
        if (data.isEmpty()) {
            return;
        }

        float progress = data.getFloat(PROGRESS);
        if (progress > 0.0F) {
            tooltip.add(Component.translatable("jade.crazyspawners.progress",
                    value(Math.round(progress * 100.0F) + "%", ChatFormatting.YELLOW)));
        }
        if (data.contains(LOOT_LEFT)) {
            int left = data.getInt(LOOT_LEFT);
            tooltip.add(Component.translatable("jade.crazyspawners.loot",
                    value(left + "/" + data.getInt(LOOT_LIMIT), left > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    private static Component value(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(color);
    }
}
