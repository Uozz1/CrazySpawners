package net.uozzi.crazyspawners.compat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakHandler;
import net.uozzi.crazyspawners.mechanic.SpawnerBreakProgress;
import net.uozzi.crazyspawners.mechanic.SpawnerParticles;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class ApotheosisCompat {
    public static final String MODID = "apothic_enchanting";
    private static final boolean LOADED = ModList.get().isLoaded(MODID);
    private static final ResourceLocation FERVOR_EFFECT = ResourceLocation.fromNamespaceAndPath(MODID, "miners_fervor");

    private static final Map<UUID, Long> LAST_PUSH = new HashMap<>();

    private static DataComponentType<?> fervorEffect;

    private ApotheosisCompat() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!LOADED || !Config.SPEC.isLoaded() || !Config.APOTH_FERVOR_NERF.get()) {
            return;
        }
        Player player = event.getEntity();
        BlockState state = event.getState();
        if (!state.is(SpawnerBreakHandler.SPAWNERS) || !hasFervor(player.getMainHandItem(), state)) {
            return;
        }
        float bonus = Config.APOTH_FERVOR_SPEED_BONUS.get().floatValue();
        if (Config.SPAWNER_FIXED_BREAK_TIME_ENABLED.get()) {
            event.getPosition().ifPresent(pos -> event.setNewSpeed(SpawnerBreakHandler.fixedSpeed(player, state, pos) * bonus));
        } else {
            event.setNewSpeed(event.getOriginalSpeed() / Config.SPAWNER_BREAK_TIME_MULTIPLIER.get().floatValue() * bonus);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!LOADED || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START
                || !(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)
                || player.isCreative() || player.isSpectator() || !Config.APOTH_FERVOR_NERF.get()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(SpawnerBreakHandler.SPAWNERS) || !hasFervor(player.getMainHandItem(), state)) {
            return;
        }
        playBlockedEffect(level, pos);

        double strength = Config.APOTH_FERVOR_KNOCKBACK.get();
        long now = level.getGameTime();
        Long last = LAST_PUSH.get(player.getUUID());
        long cooldown = Config.APOTH_FERVOR_KNOCKBACK_COOLDOWN_SECONDS.get() * 20L;
        if (strength <= 0.0 || (last != null && now - last < cooldown && now >= last)) {
            return;
        }
        LAST_PUSH.put(player.getUUID(), now);
        player.knockback(strength, pos.getX() + 0.5 - player.getX(), pos.getZ() + 0.5 - player.getZ());
        player.hurtMarked = true;
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }

    private static boolean hasFervor(ItemStack stack, BlockState state) {
        if (stack.isEmpty() || stack.getDestroySpeed(state) <= 1.0F) {
            return false;
        }
        if (fervorEffect == null) {
            fervorEffect = BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.get(FERVOR_EFFECT);
            if (fervorEffect == null) {
                return false;
            }
        }
        return EnchantmentHelper.has(stack, fervorEffect);
    }

    private static void playBlockedEffect(ServerLevel level, BlockPos pos) {
        SoundEvent sound = SpawnerBreakProgress.soundFromConfig(Config.APOTH_FERVOR_BLOCKED_SOUND.get());
        if (sound != null) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS,
                    Config.APOTH_FERVOR_BLOCKED_SOUND_VOLUME.get().floatValue(),
                    Config.APOTH_FERVOR_BLOCKED_SOUND_PITCH.get().floatValue());
        }
        SpawnerParticles.send(level, SpawnerParticles.of(level.getBlockEntity(pos)), ParticleTypes.SOUL_FIRE_FLAME,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.4, 0.4, 0.4, 0.02);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LAST_PUSH.clear();
    }
}
