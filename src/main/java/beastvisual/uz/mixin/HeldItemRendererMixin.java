package beastvisual.uz.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void onRenderItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (hand == Hand.MAIN_HAND && (item.getItem() instanceof SwordItem || item.isOf(Items.TOTEM_OF_UNDYING))) {
            boolean isRight = player.getMainArm() == Arm.RIGHT;
            int side = isRight ? 1 : -1;

            // 1. Qo'l pozitsiyasi (ViewModel - PvP uchun qulay joylashuv)
            matrices.translate(side * 0.08f, -0.05f, -0.1f);

            // 2. Qilich urish (Swing) animatsiyasi
            if (swingProgress > 0.0f) {
                float swing = (float) Math.sin(swingProgress * Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * swing * -25.0f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing * -35.0f));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * swing * 15.0f));
            }

            // 3. Buyumni biroz ixchamroq (0.85x) qilish
            matrices.scale(0.85f, 0.85f, 0.85f);
        }
    }
}
