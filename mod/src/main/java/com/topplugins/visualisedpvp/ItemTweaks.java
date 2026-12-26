package com.topplugins.visualisedpvp;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ItemTweaks {
    private ItemTweaks() {}

    /** First-person only. Swords, axes and other tools are never changed. */
    public static void apply(PoseStack pose, ItemStack stack) {
        if (stack.is(Items.SHIELD)) {
            if (Modules.SHIELD.enabled()) {
                pose.translate(0, -(float) Modules.SHIELD.get("lower"), 0);
                float s = (float) Modules.SHIELD.get("size");
                pose.scale(s, s, s);
            }
            return;
        }
        if (!Modules.ITEMS.enabled()) return;
        String id = stack.is(Items.TOTEM_OF_UNDYING) ? "totem"
                : stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE) ? "gapple"
                : stack.is(Items.END_CRYSTAL) ? "crystal"
                : stack.is(Items.ENDER_PEARL) ? "pearl"
                : stack.is(Items.OBSIDIAN) ? "obsidian"
                : stack.is(Items.COBWEB) ? "cobweb"
                : stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)
                        || stack.is(Items.EXPERIENCE_BOTTLE) ? "potion"
                : stack.is(Items.SNOWBALL) || stack.is(Items.EGG) ? "throwable" : null;
        if (id == null) return;
        float s = (float) Modules.ITEMS.get(id);
        pose.scale(s, s, s);
    }
}
