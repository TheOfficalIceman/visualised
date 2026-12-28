package com.topplugins.visualisedpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Counters and cosmetic feedback for attacks and totem pops. It never changes what you send. */
public final class Combat {
    static int ownPops;
    static int otherPops;
    static double distance;
    static int jumps;
    static int attacks;
    private static boolean wasOnGround;
    private static long lastBeat;
    private static int combo;
    private static long lastAttack;

    private Combat() {}

    static int combo() {
        return System.currentTimeMillis() - lastAttack > 4000 ? 0 : combo;
    }

    static void attack(Minecraft client, Entity target) {
        if (!(target instanceof LivingEntity) || client.player == null) return;
        attacks++;
        HudAnim.hit();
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
        LocalPlayer p = client.player;
        if (p == null || client.isPaused()) return;
        if (p.hurtTime > 0) combo = 0;
        double moved = Math.hypot(p.getX() - p.xo, p.getZ() - p.zo);
        // Ignore teleports.
        if (moved < 10) distance += moved;
        if (wasOnGround && !p.onGround() && p.getDeltaMovement().y > 0) jumps++;
        wasOnGround = p.onGround();
        Module beat = Modules.HEARTBEAT;
        if (beat.enabled() && p.isAlive() && p.getHealth() <= beat.get("health") * 2
                && System.currentTimeMillis() - lastBeat > 1000) {
            lastBeat = System.currentTimeMillis();
            p.playSound(SoundEvents.WARDEN_HEARTBEAT, (float) beat.get("volume"), 1);
        }
    }

    public static void totemPopped(Minecraft client, Entity entity) {
        if (!(entity instanceof Player)) return;
        if (entity == client.player) {
            ownPops++;
            HudAnim.pop();
        } else {
            otherPops++;
        }
        if (Modules.POP_SOUND.enabled() && client.player != null) {
            client.player.playSound(SoundEvents.PLAYER_LEVELUP, (float) Modules.POP_SOUND.get("volume"), 1.4f);
        }
    }
}
