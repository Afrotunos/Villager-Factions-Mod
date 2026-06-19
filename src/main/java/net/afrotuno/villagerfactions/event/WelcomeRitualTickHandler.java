package net.afrotuno.villagerfactions.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = "villagerfactions")
public class WelcomeRitualTickHandler {

    private static final double MOVE_SPEED = 0.6;

    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {

        Map<UUID, WelcomeRitualTracker.RitualState> rituals = WelcomeRitualTracker.getActiveRituals();
        Iterator<Map.Entry<UUID, WelcomeRitualTracker.RitualState>> it = rituals.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<UUID, WelcomeRitualTracker.RitualState> entry = it.next();
            WelcomeRitualTracker.RitualState state = entry.getValue();

            state.ticksRemaining--;
            if (state.ticksRemaining <= 0) {
                it.remove();
                continue;
            }

            ServerPlayer player = event.getServer()
                    .getPlayerList()
                    .getPlayer(entry.getKey());

            if (player == null) {
                it.remove();
                continue;
            }

            for (Villager villager : state.villagers) {
                if (!villager.isAlive()) continue;
                villager.getNavigation().moveTo(player, MOVE_SPEED);
                villager.getLookControl().setLookAt(player, 30f, 30f);
            }
        }
    }
}