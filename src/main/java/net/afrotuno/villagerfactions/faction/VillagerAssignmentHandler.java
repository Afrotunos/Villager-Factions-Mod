package net.afrotuno.villagerfactions.faction;

import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.UUID;

@EventBusSubscriber(modid = "villagerfactions")
public class VillagerAssignmentHandler {

    private static final double SEARCH_RADIUS = 100.0;

    @SubscribeEvent
    public static void onVillagerJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Villager villager)) return;

        UUID currentFaction = villager.getData(ModAttachments.VILLAGER_FACTION);
        if (!currentFaction.equals(Util.NIL_UUID)) return; // ya tenia facción (cargado de guardado)

        ServerLevel level = (ServerLevel) event.getLevel();
        FactionData data = FactionData.get(level);

        data.findNearestVillageFaction(villager.blockPosition(), SEARCH_RADIUS)
                .ifPresent(factionId -> villager.setData(ModAttachments.VILLAGER_FACTION, factionId));
    }
}