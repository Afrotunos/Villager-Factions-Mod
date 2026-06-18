package net.afrotuno.villagerfactions.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Faction {

    public static final Codec<Faction> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(Faction::getId),
            Codec.STRING.fieldOf("name").forGetter(Faction::getName),
            Codec.STRING.fieldOf("archetype").forGetter(f -> f.archetype.name()),
            Codec.INT.fieldOf("color_rgb").forGetter(Faction::getColorRgb),
            UUIDUtil.CODEC.listOf().fieldOf("allies").forGetter(f -> List.copyOf(f.allies)),
            UUIDUtil.CODEC.listOf().fieldOf("enemies").forGetter(f -> List.copyOf(f.enemies))
    ).apply(instance, Faction::fromSavedData));

    private final UUID id;
    private final String name;
    private final FactionArchetype archetype;
    private final int colorRgb;
    private final Set<UUID> allies = new HashSet<>();
    private final Set<UUID> enemies = new HashSet<>();

    public Faction(UUID id, String name, FactionArchetype archetype, int colorRgb) {
        this.id = id;
        this.name = name;
        this.archetype = archetype;
        this.colorRgb = colorRgb;
    }

    private static Faction fromSavedData(UUID id, String name, String archetypeName, int colorRgb,
                                         List<UUID> allies, List<UUID> enemies) {
        Faction faction = new Faction(id, name, FactionArchetype.valueOf(archetypeName), colorRgb);
        faction.allies.addAll(allies);
        faction.enemies.addAll(enemies);
        return faction;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public FactionArchetype getArchetype() { return archetype; }
    public int getColorRgb() { return colorRgb; }

    public boolean isAllyOf(UUID otherFactionId) { return allies.contains(otherFactionId); }
    public boolean isEnemyOf(UUID otherFactionId) { return enemies.contains(otherFactionId); }

    public void addAlly(UUID otherFactionId) {
        allies.add(otherFactionId);
        enemies.remove(otherFactionId);
    }

    public void addEnemy(UUID otherFactionId) {
        enemies.add(otherFactionId);
        allies.remove(otherFactionId);
    }
}