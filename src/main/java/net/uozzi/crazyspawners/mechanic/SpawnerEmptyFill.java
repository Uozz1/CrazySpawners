package net.uozzi.crazyspawners.mechanic;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerEmptyFill {
    public static final TagKey<EntityType<?>> EMPTY_SPAWNER_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(CrazySpawners.MODID, "empty_spawner_mobs"));

    private static boolean warnedEmptyTag;

    private SpawnerEmptyFill() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START || !Config.EMPTY_SPAWNER_FILL_ENABLED.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = SpawnerBlocks.getSpawnerEntity(level, pos);
        if (!(blockEntity instanceof Spawner spawnerEntity) || !isEmpty(SpawnerBlocks.getSpawner(blockEntity))) {
            return;
        }

        Optional<Holder<EntityType<?>>> mob = BuiltInRegistries.ENTITY_TYPE.getTag(EMPTY_SPAWNER_MOBS)
                .flatMap(set -> set.getRandomElement(level.random));
        if (mob.isEmpty()) {
            if (!warnedEmptyTag) {
                warnedEmptyTag = true;
                CrazySpawners.LOGGER.warn("Entity type tag {} is empty, empty spawners will stay empty", EMPTY_SPAWNER_MOBS.location());
            }
            return;
        }
        spawnerEntity.setEntityId(mob.get().value(), level.random);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
    }

    public static boolean isEmpty(BaseSpawner spawner) {
        CompoundTag tag = spawner.save(new CompoundTag());
        if (!tag.getList("SpawnPotentials", Tag.TAG_COMPOUND).isEmpty()) {
            return false;
        }
        String id = tag.getCompound("SpawnData").getCompound("entity").getString("id");
        return id.isEmpty() || EntityType.byString(id).isEmpty();
    }
}
