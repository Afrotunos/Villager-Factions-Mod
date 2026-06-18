package net.afrotuno.villagerfactions.faction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class FactionData extends SavedData {

    private static final String DATA_NAME = "villagerfactions_data";

    private final Map<UUID, Faction> factions = new HashMap<>();
    private final Map<BlockPos, UUID> villageBells = new HashMap<>();

    public static FactionData create() {
        return new FactionData();
    }

    public static FactionData load(CompoundTag tag, HolderLookup.Provider provider) {
        FactionData data = create();

        ListTag factionList = tag.getList("factions", Tag.TAG_COMPOUND);
        for (int i = 0; i < factionList.size(); i++) {
            CompoundTag factionTag = factionList.getCompound(i);
            Faction.CODEC.parse(NbtOps.INSTANCE, factionTag)
                    .resultOrPartial(error -> System.err.println("Error cargando faccion: " + error))
                    .ifPresent(faction -> data.factions.put(faction.getId(), faction));
        }

        ListTag villageList = tag.getList("villages", Tag.TAG_COMPOUND);
        for (int i = 0; i < villageList.size(); i++) {
            CompoundTag entry = villageList.getCompound(i);
            BlockPos pos = BlockPos.of(entry.getLong("pos"));
            UUID factionId = entry.getUUID("faction");
            data.villageBells.put(pos, factionId);
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag factionList = new ListTag();
        for (Faction faction : factions.values()) {
            Faction.CODEC.encodeStart(NbtOps.INSTANCE, faction)
                    .resultOrPartial(error -> System.err.println("Error guardando faccion: " + error))
                    .ifPresent(factionList::add);
        }
        tag.put("factions", factionList);

        ListTag villageList = new ListTag();
        villageBells.forEach((pos, factionId) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("pos", pos.asLong());
            entry.putUUID("faction", factionId);
            villageList.add(entry);
        });
        tag.put("villages", villageList);

        return tag;
    }

    public static FactionData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(FactionData::create, FactionData::load),
                DATA_NAME
        );
    }

    public boolean hasVillageAt(BlockPos bellPos) {
        return villageBells.containsKey(bellPos);
    }

    public void registerVillageBell(BlockPos bellPos, UUID factionId) {
        villageBells.put(bellPos, factionId);
        setDirty();
    }

    public Faction createFaction(FactionArchetype archetype, String name, int colorRgb) {
        UUID id = UUID.randomUUID();
        Faction faction = new Faction(id, name, archetype, colorRgb);
        factions.put(id, faction);
        setDirty();
        return faction;
    }

    public Optional<Faction> getFaction(UUID factionId) {
        return Optional.ofNullable(factions.get(factionId));
    }

    public Optional<UUID> findNearestVillageFaction(BlockPos pos, double maxDistance) {
        double maxDistSq = maxDistance * maxDistance;
        BlockPos closest = null;
        double closestDistSq = Double.MAX_VALUE;

        for (BlockPos bellPos : villageBells.keySet()) {
            double distSq = bellPos.distSqr(pos);
            if (distSq <= maxDistSq && distSq < closestDistSq) {
                closestDistSq = distSq;
                closest = bellPos;
            }
        }

        return closest == null ? Optional.empty() : Optional.ofNullable(villageBells.get(closest));
    }
}