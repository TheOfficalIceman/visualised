package com.topplugins.visualisedpvp;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

    static String experience(Minecraft c) {
        return "Level " + c.player.experienceLevel + " (" + (int) (c.player.experienceProgress * 100) + "%)";
    }
}
