package com.game.blastred.mixin;

import com.game.blastred.BlastCache;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// yarn EquipmentRenderer -> Mojang EquipmentLayerRenderer
@Mixin(EquipmentLayerRenderer.class)
public class EquipmentRendererMixin {
    @Unique
    private static final Identifier BLASTRED_DIAMOND =
            Identifier.fromNamespaceAndPath("blastred", "textures/entity/equipment/humanoid_leggings/diamond_red.png");
    @Unique
    private static final Identifier BLASTRED_NETHERITE =
            Identifier.fromNamespaceAndPath("blastred", "textures/entity/equipment/humanoid_leggings/netherite_red.png");

    @Inject(method = "renderLayers", at = @At("HEAD"), cancellable = true)
    private <S> void blastred$renderRed(EquipmentClientInfo.LayerType layerType,
                                        ResourceKey<EquipmentAsset> asset,
                                        Model<? super S> model, S state, ItemStack stack,
                                        PoseStack poseStack, SubmitNodeCollector collector, int light,
                                        int order, CallbackInfo ci) {
        if (layerType != EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS) return;
        boolean blast = blastred$hasBlastProtection(stack) || BlastCache.get();
        if (!blast) return;

        Identifier texture = stack.is(Items.NETHERITE_LEGGINGS) ? BLASTRED_NETHERITE : BLASTRED_DIAMOND;
        // TODO(verify on 26.3): submitModel lost the sprite/crumbling-overlay args across 26.2/26.3
        collector.order(order).submitModel(model, state, poseStack,
                RenderTypes.armorCutoutNoCull(texture),
                light, OverlayTexture.NO_OVERLAY, -1, null, 0);
        ci.cancel();
    }

    @Unique
    private static boolean blastred$hasBlastProtection(ItemStack stack) {
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.isEmpty()) return false;
        for (Holder<Enchantment> entry : enchantments.keySet()) {
            if (entry.is(Enchantments.BLAST_PROTECTION)) return true;
        }
        return false;
    }
}
