package com.leadcounter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;

public class LeadCounterClient implements ClientModInitializer {

    public static final LeadCounterConfig CONFIG = LeadCounterConfig.load();

    private static volatile int leadCount = 0;

    public static int getLeadCount() {
        return leadCount;
    }

    @Override
    public void onInitializeClient() {
        // Jeder Tick wird der Stand neu berechnet: nichts wird gezaehlt oder abgezogen, es wird
        // immer aus den aktuell geladenen Entities abgeleitet. Dadurch stimmt die Anzeige nach
        // jedem Anleinen oder Loesen spaetestens 50 ms spaeter.
        ClientTickEvents.END_CLIENT_TICK.register(client -> leadCount = countLeads(client));
        HudRenderCallback.EVENT.register(LeadCounterHud::render);
    }

    /** Zaehlt alle geladenen Mobs, deren Leine beim lokalen Spieler haengt. */
    static int countLeads(MinecraftClient client) {
        if (!CONFIG.enabled || client.world == null || client.player == null) return 0;
        int n = 0;
        for (Entity entity : client.world.getEntities()) {
            if (entity instanceof MobEntity mob && mob.getHoldingEntity() == client.player) {
                n++;
            }
        }
        return n;
    }
}
