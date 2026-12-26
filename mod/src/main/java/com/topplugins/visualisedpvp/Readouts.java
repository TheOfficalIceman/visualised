package com.topplugins.visualisedpvp;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Text for the one-line HUD modules. Only called while the player is in a world. */
final class Readouts {
    private Readouts() {}

    private static String format(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }

    static String precise(Minecraft c) {
        return format("%.2f / %.2f / %.2f", c.player.getX(), c.player.getY(), c.player.getZ());
    }

    static String axis(Minecraft c) {
        return switch (c.player.getDirection()) {
            case NORTH -> "Looking -Z";
            case SOUTH -> "Looking +Z";
            case WEST -> "Looking -X";
            default -> "Looking +X";
        };
    }

    static String movement(Minecraft c) {
        LocalPlayer p = c.player;
        if (p.getAbilities().flying || p.isFallFlying()) return "Flying";
        if (p.isSwimming()) return "Swimming";
        if (p.isShiftKeyDown()) return "Sneaking";
        return p.isSprinting() ? "Sprinting" : "Walking";
    }

    static String fall(Minecraft c) {
        return c.player.fallDistance > 1.5 ? format("Fall %.1f", (double) c.player.fallDistance) : null;
    }

    static String air(Minecraft c) {
        int air = c.player.getAirSupply();
        return air < c.player.getMaxAirSupply() ? "Air " + Math.max(0, air / 20) + "s" : null;
    }

    static String absorption(Minecraft c) {
        float extra = c.player.getAbsorptionAmount();
        return extra > 0 ? format("+%.1f hearts", extra / 2.0) : null;
    }

    static String hunger(Minecraft c) {
        return "Food " + c.player.getFoodData().getFoodLevel() + "/20";
    }

    static String slot(Minecraft c) {
        return "Slot " + (c.player.getInventory().getSelectedSlot() + 1);
    }

    static String blockDistance(Minecraft c) {
        HitResult hit = c.hitResult;
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) return null;
        return format("%.1f blocks away", hit.getLocation().distanceTo(c.player.getEyePosition()));
    }

    static String weather(Minecraft c) {
        return c.level.isThundering() ? "Thunder" : c.level.isRaining() ? "Rain" : "Clear";
    }

    static String dimension(Minecraft c) {
        return c.level.dimension().identifier().getPath().replace('_', ' ');
    }

    static String worldTime(Minecraft c) {
        long time = (c.level.getDayTime() + 6000) % 24000;
        return format("World %02d:%02d", time / 1000, time % 1000 * 60 / 1000);
    }

    static String gameMode(Minecraft c) {
        return c.gameMode == null ? null : c.gameMode.getPlayerMode().getName();
    }

    static String elytra(Minecraft c) {
        ItemStack chest = c.player.getItemBySlot(EquipmentSlot.CHEST);
        return chest.is(Items.ELYTRA) ? "Elytra " + (chest.getMaxDamage() - chest.getDamageValue()) : null;
    }

    static String distance(Minecraft c) {
        return format("Moved %.0f blocks", Combat.distance);
    }

    static String jumps(Minecraft c) {
        return "Jumps " + Combat.jumps;
    }

    static String attacks(Minecraft c) {
        return "Attacks " + Combat.attacks;
    }

    static String memory(Minecraft c) {
        Runtime r = Runtime.getRuntime();
        return "Memory " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB";
    }

    static String frameTime(Minecraft c) {
        return format("%.1f ms/frame", 1000.0 / Math.max(1, c.getFps()));
    }

    static String date(Minecraft c) {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    static String server(Minecraft c) {
        ServerData data = c.getCurrentServer();
        return data == null ? null : data.ip;
    }

    static String players(Minecraft c) {
        return c.getConnection() == null ? null : c.getConnection().getOnlinePlayers().size() + " online";
    }

    static String health(Minecraft c) {
        return format("%.1f hearts", (c.player.getHealth() + c.player.getAbsorptionAmount()) / 2);
    }

    static String saturation(Minecraft c) {
        return format("Saturation %.1f", c.player.getFoodData().getSaturationLevel());
    }

    static String armorPoints(Minecraft c) {
        return "Armor " + c.player.getArmorValue();
    }

    static String combo(Minecraft c) {
        return Combat.combo() == 0 ? null : "Combo " + Combat.combo();
    }

    static String pops(Minecraft c) {
        return "Pops: you " + Combat.ownPops + ", others " + Combat.otherPops;
    }

    static String count(Minecraft c, String label, Item... items) {
        return label + " " + Hud.count(c.player, items);
    }

    static String food(Minecraft c) {
        int total = 0;
        for (int i = 0; i < c.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = c.player.getInventory().getItem(i);
            if (stack.has(DataComponents.FOOD)) total += stack.getCount();
        }
        return "Food " + total;
    }

    static String blocks(Minecraft c) {
        int total = 0;
        for (int i = 0; i < c.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = c.player.getInventory().getItem(i);
            if (stack.getItem() instanceof BlockItem) total += stack.getCount();
        }
        return "Blocks " + total;
    }

    static String freeSlots(Minecraft c) {
        int free = 0;
        for (int i = 0; i < 36; i++) {
            if (c.player.getInventory().getItem(i).isEmpty()) free++;
        }
        return free + " free slots";
    }

    static String day(Minecraft c) {
        return "Day " + c.level.getDayTime() / 24000;
    }

    static String biome(Minecraft c) {
        return c.level.getBiome(c.player.blockPosition()).unwrapKey()
                .map(key -> key.identifier().getPath().replace('_', ' ')).orElse(null);
    }

    static String light(Minecraft c) {
        return "Light " + c.level.getMaxLocalRawBrightness(c.player.blockPosition());
    }

    static String angles(Minecraft c) {
        return format("Yaw %.1f  Pitch %.1f", Mth.wrapDegrees(c.player.getYRot()), c.player.getXRot());
    }

    static String chunk(Minecraft c) {
        return "Chunk " + (c.player.getBlockX() >> 4) + " " + (c.player.getBlockZ() >> 4);
    }

    static String nether(Minecraft c) {
        LocalPlayer p = c.player;
        if (c.level.dimension() == Level.NETHER) return "Overworld " + p.getBlockX() * 8 + " " + p.getBlockZ() * 8;
        if (c.level.dimension() == Level.OVERWORLD) {
            return "Nether " + Math.floorDiv(p.getBlockX(), 8) + " " + Math.floorDiv(p.getBlockZ(), 8);
        }
        return null;
    }

    static String lookingAt(Minecraft c) {
        HitResult hit = c.hitResult;
        if (hit instanceof EntityHitResult entity) return entity.getEntity().getName().getString();
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            return c.level.getBlockState(block.getBlockPos()).getBlock().getName().getString();
        }
        return null;
    }

    static String held(Minecraft c) {
        ItemStack stack = c.player.getMainHandItem();
        return stack.isEmpty() ? null : stack.getHoverName().getString();
    }

    static String lastDeath(Minecraft c) {
        return c.player.getLastDeathLocation()
                .map(at -> "Died at " + at.pos().getX() + " " + at.pos().getY() + " " + at.pos().getZ()).orElse(null);
    }

    static String wear(Minecraft c, String label, EquipmentSlot slot) {
        ItemStack stack = c.player.getItemBySlot(slot);
        return stack.isDamageableItem() ? label + " " + (stack.getMaxDamage() - stack.getDamageValue()) : null;
    }

    static String charge(Minecraft c) {
        return "Swing " + Math.round(c.player.getAttackStrengthScale(0) * 100) + "%";
    }

    static String vertical(Minecraft c) {
        return format("%+.2f b/s up", (c.player.getY() - c.player.yo) * 20);
    }

    static String nightfall(Minecraft c) {
        if (c.level.dimension() != Level.OVERWORLD) return null;
        long time = c.level.getDayTime() % 24000;
        boolean day = time < 13000;
        long seconds = ((day ? 13000 : 24000) - time) / 20;
        return format("%s in %d:%02d", day ? "Night" : "Day", seconds / 60, seconds % 60);
    }

    static String experience(Minecraft c) {
        return "Level " + c.player.experienceLevel + " (" + (int) (c.player.experienceProgress * 100) + "%)";
    }
}
