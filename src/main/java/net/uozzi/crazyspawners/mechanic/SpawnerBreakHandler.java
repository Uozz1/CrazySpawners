package net.uozzi.crazyspawners.mechanic;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerBreakHandler {
    public static final TagKey<Block> SPAWNERS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(CrazySpawners.MODID, "spawners"));

    private static String warnedEffectId;

    private SpawnerBreakHandler() {
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!event.getState().is(SPAWNERS)) {
            return;
        }
        if (Config.SPEC.isLoaded()) {
            if (Config.SPAWNER_FIXED_BREAK_TIME_ENABLED.get()) {
                event.getPosition().ifPresent(pos -> event.setNewSpeed(fixedSpeed(player, event.getState(), pos)));
            } else {
                event.setNewSpeed(event.getNewSpeed() / Config.SPAWNER_BREAK_TIME_MULTIPLIER.get().floatValue());
            }
        }
        if (player.level().isClientSide() || player.isCreative() || player.isSpectator()) {
            return;
        }

        Holder<MobEffect> effect = resolveEffect();
        if (effect == null) {
            return;
        }

        int durationTicks = Config.BREAK_EFFECT_SECONDS.get() * 20;

        int refreshBelowTicks = Math.max(durationTicks - 20, 0);
        MobEffectInstance current = player.getEffect(effect);
        if (current != null && (current.isInfiniteDuration() || current.getDuration() > refreshBelowTicks)) {
            return;
        }
        player.addEffect(new MobEffectInstance(effect, durationTicks, Config.BREAK_EFFECT_LEVEL.get() - 1));
    }

    public static float fixedSpeed(Player player, BlockState state, BlockPos pos) {
        float hardness = state.getDestroySpeed(player.level(), pos);
        boolean rightTool = EventHooks.doPlayerHarvestCheck(player, state, player.level(), pos);
        double seconds = !rightTool && Config.SPAWNER_FIXED_BREAK_TIME_REQUIRES_TOOL.get()
                ? Config.SPAWNER_WRONG_TOOL_BREAK_TIME_SECONDS.get()
                : Config.SPAWNER_FIXED_BREAK_TIME_SECONDS.get();
        float ticks = (float) (seconds * 20.0);
        int divisor = rightTool ? 30 : 100;
        return hardness * divisor / ticks;
    }

    private static Holder<MobEffect> resolveEffect() {
        String id = Config.BREAK_EFFECT.get();
        Optional<? extends Holder<MobEffect>> holder = Optional.ofNullable(ResourceLocation.tryParse(id))
                .flatMap(BuiltInRegistries.MOB_EFFECT::getHolder);
        if (holder.isEmpty()) {
            if (!id.equals(warnedEffectId)) {
                warnedEffectId = id;
                CrazySpawners.LOGGER.warn("Unknown effect '{}' in breakEffect config, no effect will be applied", id);
            }
            return null;
        }
        return holder.get();
    }
}
