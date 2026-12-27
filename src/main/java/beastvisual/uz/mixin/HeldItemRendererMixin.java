package beastvisual.uz.mixin;
import beastvisual.uz.config.BeastConfig;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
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
            ItemStack c = s.copy();
            c.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
            return c;
        }
        return s;
    }

    @Inject(method = "applyEquipOffset", at = @At("TAIL"))
    private void onEquipOffset(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        if (!BeastConfig.customSword) return;
        int side = arm == Arm.RIGHT ? 1 : -1;
        matrices.translate(side * -0.04f, -0.02f, -0.05f);
        matrices.scale(0.88f, 0.88f, 0.88f);
    }

    @Inject(method = "applySwingOffset", at = @At("TAIL"))
    private void onSwingOffset(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (!BeastConfig.customSword || swingProgress <= 0.0f) return;
        int side = arm == Arm.RIGHT ? 1 : -1;
        float swing = (float) Math.sin(swingProgress * Math.PI);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * swing * -20.0f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing * -25.0f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * swing * 12.0f));
    }
}