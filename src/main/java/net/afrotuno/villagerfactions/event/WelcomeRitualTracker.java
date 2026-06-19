package net.afrotuno.villagerfactions.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.Villager;

import java.util.*;

public class WelcomeRitualTracker {

    private static final int RITUAL_DURATION_TICKS = 100; // 5 segundos

    private static final Map<UUID, RitualState> activeRituals = new HashMap<>();

    public static void startRitual(UUID playerUUID, List<Villager> villagers, BlockPos target) {
        activeRituals.put(playerUUID, new RitualState(new ArrayList<>(villagers), target, RITUAL_DURATION_TICKS));
    }

    public static Map<UUID, RitualState> getActiveRituals() {
        return activeRituals;
    }

    public static void removeRitual(UUID playerUUID) {
        activeRituals.remove(playerUUID);
    }

    public static class RitualState {
        public final List<Villager> villagers;
        public final BlockPos target;
        public int ticksRemaining;

        public RitualState(List<Villager> villagers, BlockPos target, int ticksRemaining) {
            this.villagers = villagers;
            this.target = target;
            this.ticksRemaining = ticksRemaining;
        }
    }
}