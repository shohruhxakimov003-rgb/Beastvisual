package beastvisual.uz.mixin;
import beastvisual.uz.config.BeastConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack glow(ItemStack s) {
        if (BeastConfig.itemGlow && (s.isIn(ItemTags.SWORDS) || s.isOf(Items.TOTEM_OF_UNDYING) || s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE))) {
            ItemStack c = s.copy(); c.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true); return c;
        }
        return s;
    }

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"))
    private void anim(AbstractClientPlayerEntity p, float td, float pt, Hand h, float sp, ItemStack it, float ep, MatrixStack m, OrderedRenderCommandQueue q, int l, CallbackInfo ci) {
        if (!BeastConfig.customSword) return;
        int side = (h == Hand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite()) == Arm.RIGHT ? 1 : -1;
        if (it.isIn(ItemTags.SWORDS)) {
            m.translate(side * 0.05f, -0.04f, -0.05f);
            if (sp > 0.0f && h == Hand.MAIN_HAND) {
                float sw = (float) Math.sin(sp * Math.PI);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * sw * -25f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sw * -30f));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * sw * 12f));
            }
            m.scale(0.82f, 0.82f, 0.82f);
        } else if (it.isOf(Items.SHIELD)) {
            m.translate(side * 0.04f, -0.10f, -0.02f);
            m.scale(0.75f, 0.75f, 0.75f);
        }
    }
}