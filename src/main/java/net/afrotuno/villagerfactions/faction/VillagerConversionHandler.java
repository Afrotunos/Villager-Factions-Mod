package net.afrotuno.villagerfactions.faction;

import net.minecraft.Util;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;

import java.util.UUID;

@EventBusSubscriber(modid = "villagerfactions")
public class VillagerConversionHandler {

    @SubscribeEvent
    public static void onConversion(LivingConversionEvent.Post event) {
        LivingEntity original = event.getEntity();
        LivingEntity converted = event.getOutcome();

        UUID factionId = original.getData(ModAttachments.VILLAGER_FACTION);
        if (factionId.equals(Util.NIL_UUID)) return; // el original no tenia facción, nada que copiar

        converted.setData(ModAttachments.VILLAGER_FACTION, factionId);
    }
}