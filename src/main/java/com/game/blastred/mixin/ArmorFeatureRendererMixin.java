package com.game.blastred.mixin;

import com.game.blastred.BlastCache;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// yarn ArmorFeatureRenderer -> Mojang HumanoidArmorLayer
@Mixin(HumanoidArmorLayer.class)
public class ArmorFeatureRendererMixin {
    @Unique
    private static final Identifier BLAST_LEGS_ID =
            Identifier.fromNamespaceAndPath("minecraft", "enchantment.blast_protection/legs");

    @Inject(method = {"submit", "render"}, at = @At("HEAD"))
    private void blastred$before(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                 HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        boolean hasBlast = false;
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            double x = state.x, y = state.y, z = state.z;
            for (Entity e : client.level.entitiesForRendering()) {
                if (e instanceof LivingEntity living
                        && Math.abs(e.getX() - x) < 0.5
                        && Math.abs(e.getY() - y) < 0.5
                        && Math.abs(e.getZ() - z) < 0.5) {
                    AttributeInstance inst = living.getAttributes()
                            .getInstance(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
                    hasBlast = inst != null && inst.hasModifier(BLAST_LEGS_ID);
                    break;
                }
            }
        }
        BlastCache.push(hasBlast);
    }

    @Inject(method = {"submit", "render"}, at = @At("TAIL"))
    private void blastred$after(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        BlastCache.clear();
    }
}
