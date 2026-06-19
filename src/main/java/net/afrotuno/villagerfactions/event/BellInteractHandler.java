package net.afrotuno.villagerfactions.event;

import net.afrotuno.villagerfactions.faction.FactionData;
import net.afrotuno.villagerfactions.faction.ModAttachments;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@EventBusSubscriber(modid = "villagerfactions")
public class BellInteractHandler {

    private static final int WELCOME_RADIUS = 24;
    private static final double BELL_SEARCH_RADIUS = 64.0;

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = (ServerLevel) player.level();

        if (!level.getBlockState(event.getPos()).is(Blocks.BELL)) return;

        System.out.println("[DEBUG] Click en campana detectado en " + event.getPos());

        UUID playerFaction = player.getData(ModAttachments.PLAYER_FACTION);
        System.out.println("[DEBUG] Faccion actual del jugador: " + playerFaction);

        if (!playerFaction.equals(Util.NIL_UUID)) {
            System.out.println("[DEBUG] Jugador YA tiene faccion asignada, dejamos pasar vanilla");
            return;
        }

        FactionData factionData = FactionData.get(level);
        Optional<UUID> villageFactionId = factionData.findNearestVillageFaction(
                event.getPos(), BELL_SEARCH_RADIUS
        );

        System.out.println("[DEBUG] Faccion de aldea encontrada: " + villageFactionId);

        if (villageFactionId.isEmpty()) {
            System.out.println("[DEBUG] No hay faccion registrada cerca, abortamos");
            return;
        }

        UUID factionId = villageFactionId.get();

        // Cancelamos el evento (no suena la campana vanilla, aldeanos no huyen)
        event.setCanceled(true);

        // Asignamos facción al jugador
        player.setData(ModAttachments.PLAYER_FACTION, factionId);

        // Action bar (idioma vanilla, sin chat)
        String factionName = factionData.getFaction(factionId)
                .map(f -> f.getName())
                .orElse("Desconocida");

        player.displayClientMessage(
                Component.literal("§6Has sido aceptado en: §f" + factionName),
                true
        );

        // Recopilamos aldeanos de la facción en radio y lanzamos el ritual
        List<Villager> nearby = level.getEntitiesOfClass(
                Villager.class,
                player.getBoundingBox().inflate(WELCOME_RADIUS),
                v -> {
                    UUID vf = v.getData(ModAttachments.VILLAGER_FACTION);
                    return !vf.equals(Util.NIL_UUID) && vf.equals(factionId);
                }
        );

        System.out.println("[DEBUG] Aldeanos encontrados para el ritual: " + nearby.size());

        WelcomeRitualTracker.startRitual(player.getUUID(), nearby, player.blockPosition());
    }
}