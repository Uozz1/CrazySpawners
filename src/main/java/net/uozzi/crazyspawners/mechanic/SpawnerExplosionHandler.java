package net.uozzi.crazyspawners.mechanic;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.uozzi.crazyspawners.Config;
import net.uozzi.crazyspawners.CrazySpawners;

@EventBusSubscriber(modid = CrazySpawners.MODID)
public final class SpawnerExplosionHandler {
    private SpawnerExplosionHandler() {
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide() || !Config.SPAWNER_EXPLOSION_IMMUNE.get()) {
            return;
        }
        event.getAffectedBlocks().removeIf(pos -> event.getLevel().getBlockState(pos).is(SpawnerBreakHandler.SPAWNERS));
    }
}
