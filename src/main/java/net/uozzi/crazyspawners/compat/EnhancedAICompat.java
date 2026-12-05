package net.uozzi.crazyspawners.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.mechanic.SpawnerMobs;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class EnhancedAICompat {
    private static final boolean LOADED = ModList.get().isLoaded("enhancedai");
    private static final String TOOL_GIVEN_KEY = CrazySpawners.MODID + ":miner_tool_given";

    private EnhancedAICompat() {
    }

    public static void rollMiner(Mob mob) {
        double chance = Config.ENHANCED_AI_MINER_CHANCE.get();
        if (!LOADED || chance < 0.0) {
            return;
        }
        CompoundTag minerData = minerData(mob);
        if (!minerData.contains("miner")) {
            minerData.putBoolean("miner", mob.getRandom().nextDouble() < chance);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!LOADED || event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
                || !Config.ENHANCED_AI_MINER_FORCE_TOOL.get() || !SpawnerMobs.isFromSpawner(mob)) {
            return;
        }
        CompoundTag data = mob.getPersistentData();
        if (data.getBoolean(TOOL_GIVEN_KEY) || !minerData(mob).getBoolean("miner")) {
            return;
        }
        Item tool = configuredTool(mob.getRandom());
        if (tool == null) {
            return;
        }
        CompoundTag minerData = minerData(mob);
        boolean offhand = !minerData.contains("offhand") || minerData.getBoolean("offhand");
        EquipmentSlot slot = offhand ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
        ItemStack current = mob.getItemBySlot(slot);
        if (!current.isEmpty() && !current.is(Items.STONE_PICKAXE)) {
            return;
        }
        mob.setItemSlot(slot, new ItemStack(tool));
        mob.setDropChance(slot, -1.0F);
        data.putBoolean(TOOL_GIVEN_KEY, true);
    }

    private static Item configuredTool(RandomSource random) {
        String value = Config.ENHANCED_AI_MINER_TOOL.get();
        boolean isTag = value.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(isTag ? value.substring(1) : value);
        if (id == null) {
            return null;
        }
        if (isTag) {
            return BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, id))
                    .flatMap(tag -> tag.getRandomElement(random))
                    .map(Holder::value)
                    .filter(item -> item != Items.AIR)
                    .orElse(null);
        }
        return BuiltInRegistries.ITEM.getOptional(id).filter(item -> item != Items.AIR).orElse(null);
    }

    private static CompoundTag minerData(Mob mob) {
        return child(child(mob.getPersistentData(), "enhancedai"), "miner_mobs");
    }

    private static CompoundTag child(CompoundTag parent, String key) {
        CompoundTag tag = parent.getCompound(key);
        parent.put(key, tag);
        return tag;
    }
}
