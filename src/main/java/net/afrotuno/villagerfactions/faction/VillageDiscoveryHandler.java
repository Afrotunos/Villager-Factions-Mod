package net.afrotuno.villagerfactions.faction;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

@EventBusSubscriber(modid = "villagerfactions")
public class VillageDiscoveryHandler {

    private static final int SEARCH_RADIUS = 24;

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        BlockPos chunkCenter = event.getChunk().getPos().getMiddleBlockPosition(level.getSeaLevel());
        PoiManager poiManager = level.getPoiManager();

        poiManager.getInRange(
                holder -> holder.is(PoiTypes.MEETING),
                chunkCenter,
                SEARCH_RADIUS,
                PoiManager.Occupancy.ANY
        ).forEach(poiRecord -> {
            BlockPos bellPos = poiRecord.getPos();
            FactionData data = FactionData.get(level);
            if (!data.hasVillageAt(bellPos)) {
                discoverVillage(level, data, bellPos);
            }
        });
    }

    private static void discoverVillage(ServerLevel level, FactionData data, BlockPos bellPos) {
        // De momento, valores de prueba. Aqui ira luego: bioma -> arquetipo,
        // generador de nombres real, y paleta de color por arquetipo.
        FactionArchetype archetype = FactionArchetype.FOREST;
        String name = "Faccion de prueba";
        int color = 0x2ECC71;

        Faction faction = data.createFaction(archetype, name, color);
        data.registerVillageBell(bellPos, faction.getId());

        System.out.println("[VillagerFactions] Nueva faccion creada: " + name + " en " + bellPos);
    }
}