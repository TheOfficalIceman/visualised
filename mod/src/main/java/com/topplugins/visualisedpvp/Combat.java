package com.topplugins.visualisedpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Counters and cosmetic feedback for attacks and totem pops. It never changes what you send. */
public final class Combat {
    static int ownPops;
    static int otherPops;
    private static int combo;
    private static long lastAttack;

    private Combat() {}

    static int combo() {
        return System.currentTimeMillis() - lastAttack > 4000 ? 0 : combo;
    }

    static void attack(Minecraft client, Entity target) {
        if (!(target instanceof LivingEntity) || client.player == null) return;
        combo = combo() + 1;
        lastAttack = System.currentTimeMillis();
        Module particles = Modules.HIT_PARTICLES;
        if (particles.enabled()) {
            for (int i = 0; i < (int) particles.get("amount"); i++) {
                if (particles.flag("crit")) client.particleEngine.createTrackingEmitter(target, ParticleTypes.CRIT);
                if (particles.flag("magic")) client.particleEngine.createTrackingEmitter(target, ParticleTypes.ENCHANTED_HIT);
            }
        }
        Module sound = Modules.HIT_SOUND;
        if (sound.enabled()) {
            client.player.playSound(SoundEvents.ARROW_HIT_PLAYER, (float) sound.get("volume"), (float) sound.get("pitch"));
        }
    }

    static void tick(Minecraft client) {
        if (client.player != null && client.player.hurtTime > 0) combo = 0;
    }

    public static void totemPopped(Minecraft client, Entity entity) {
        if (!(entity instanceof Player)) return;
        if (entity == client.player) ownPops++;
        else otherPops++;
        if (Modules.POP_SOUND.enabled() && client.player != null) {
            client.player.playSound(SoundEvents.PLAYER_LEVELUP, (float) Modules.POP_SOUND.get("volume"), 1.4f);
        }
    }
}
