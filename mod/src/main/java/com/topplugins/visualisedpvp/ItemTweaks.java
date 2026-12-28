package com.topplugins.visualisedpvp;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ItemTweaks {
    private static final Item[] HELD = new Item[2];
    private static final long[] SWITCHED = new long[2];
    private static final long[] RAISED = new long[2];
    private static final boolean[] BLOCKING = new boolean[2];

    private ItemTweaks() {}

    /** Moves the held item in first person. Purely visual: timing and reach are untouched. */
    public static void animate(PoseStack pose, ItemStack stack, LivingEntity entity, ItemDisplayContext context) {
        if (stack.isEmpty() || !Modules.ANIMATIONS.enabled()) return;
        int hand = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? 1 : 0;
        float side = hand == 1 ? -1 : 1;
        if (HELD[hand] != stack.getItem()) {
            HELD[hand] = stack.getItem();
            SWITCHED[hand] = System.currentTimeMillis();
        }
        boolean using = entity.isUsingItem() && entity.getUseItem() == stack;

        if (Anim.on(Modules.ANIM_ITEM)) {
            Module m = Modules.ANIM_ITEM;
            float t = Anim.since(SWITCHED[hand], .35f);
            int style = m.pick("switching");
            if (t < 1 && style == 0) scale(pose, .4f + .6f * Anim.back(t));
            else if (t < 1 && style == 1) pose.mulPose(Axis.YP.rotationDegrees((1 - Anim.back(t)) * 360 * side));
            else if (t < 1 && style == 2) pose.mulPose(Axis.XP.rotationDegrees((1 - Anim.back(t)) * 360));
            else if (t < 1 && style == 3) pose.translate(0, -(1 - Anim.back(t)) * .5f, 0);
            float swing = entity.getAttackAnim(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
            boolean swinging = swing > 0 && hand == (entity.getMainArm() == HumanoidArm.RIGHT ? 0 : 1);
            if (swinging && m.pick("swing") == 1) pose.mulPose(Axis.YP.rotationDegrees(swing * 360 * side));
            else if (swinging && m.pick("swing") == 2) pose.mulPose(Axis.XP.rotationDegrees((float) Math.sin(swing * Math.PI) * -45));
            else if (swinging && m.pick("swing") == 3) pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(swing * Math.PI) * 60 * side));
            if (m.flag("idle") && !using) pose.translate(0, Anim.wave(3) * .02f, 0);
        }

        if (using && Anim.on(Modules.ANIM_EAT) && stack.has(DataComponents.CONSUMABLE)) {
            float strength = (float) Modules.ANIM_EAT.get("strength");
            int style = Modules.ANIM_EAT.pick("style");
            if (style == 0) pose.mulPose(Axis.ZP.rotationDegrees(Anim.wave(.35f) * 12 * strength));
            else if (style == 1) pose.mulPose(Axis.YP.rotationDegrees((System.currentTimeMillis() % 900) * .4f * side));
            else if (style == 2) scale(pose, 1 + .12f * strength * Anim.wave(.4f));
        }

        if (stack.is(Items.SHIELD)) {
            if (using && !BLOCKING[hand]) RAISED[hand] = System.currentTimeMillis();
            BLOCKING[hand] = using;
            if (using && Anim.on(Modules.ANIM_SHIELD)) {
                if (Modules.ANIM_SHIELD.flag("raise")) scale(pose, .8f + .2f * Anim.back(Anim.since(RAISED[hand], .25f)));
                if (Modules.ANIM_SHIELD.flag("sway")) pose.mulPose(Axis.ZP.rotationDegrees(Anim.wave(2) * 3));
            }
        }

        if (stack.is(Items.TOTEM_OF_UNDYING) && Anim.on(Modules.ANIM_TOTEM)) {
            int style = Modules.ANIM_TOTEM.pick("held");
            if (style == 0) pose.translate(0, Anim.wave(2.4f) * .04f, 0);
            else if (style == 1) pose.mulPose(Axis.YP.rotationDegrees((System.currentTimeMillis() % (long) (4000 / Anim.speed())) * .09f * Anim.speed()));
            else if (style == 2) scale(pose, 1 + .08f * Anim.wave(1.2f));
        }
    }

    private static void scale(PoseStack pose, float s) {
        pose.scale(s, s, s);
    }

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
