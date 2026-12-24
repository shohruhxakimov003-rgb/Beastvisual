package beastvisual.uz.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class BeastCosmeticsRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    private static final Identifier WING_TEXTURE = Identifier.ofVanilla("textures/entity/elytra.png");

    public BeastCosmeticsRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        if (state.invisible) return;

        // 1. ORQADAGI QANOTLAR (Beast Wings)
        renderWings(matrices, vertexConsumers, light, state);

        // 2. YELKADAGI KICHKINA ODAMCHA (Mini Shoulder Pet)
        renderShoulderPet(matrices, vertexConsumers, light, state);
    }

    private void renderWings(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntityRenderState state) {
        matrices.push();
        matrices.translate(0.0f, 0.15f, 0.16f);
        if (state.isInSneakingPose) {
            matrices.translate(0.0f, 0.12f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
        }

        float flap = MathHelper.sin(state.age * 0.25f) * 18.0f + 22.0f;
        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WING_TEXTURE));

        // Chap qanot
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-flap));
        drawWingQuad(matrices, consumer, light, -0.75f, 0.0f);
        matrices.pop();

        // O'ng qanot
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(flap));
        drawWingQuad(matrices, consumer, light, 0.0f, 0.75f);
        matrices.pop();

        matrices.pop();
    }

    private void drawWingQuad(MatrixStack matrices, VertexConsumer consumer, int light, float x1, float x2) {
        MatrixStack.Entry entry = matrices.peek();
        consumer.vertex(entry, x1, 0.0f, 0.0f).color(255, 60, 60, 220).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
        consumer.vertex(entry, x2, 0.0f, 0.0f).color(255, 60, 60, 220).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
        consumer.vertex(entry, x2, 0.65f, 0.05f).color(180, 20, 20, 220).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
        consumer.vertex(entry, x1, 0.65f, 0.05f).color(180, 20, 20, 220).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
    }

    private void renderShoulderPet(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntityRenderState state) {
        matrices.push();
        // Chap yelkaga joylashtirish
        matrices.translate(0.36f, -0.18f + MathHelper.sin(state.age * 0.15f) * 0.03f, 0.0f);
        matrices.scale(0.28f, 0.28f, 0.28f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(state.age * 0.1f) * 15.0f));

        Identifier skin = MinecraftClient.getInstance().player != null
                ? MinecraftClient.getInstance().player.getSkinTextures().texture()
                : Identifier.ofVanilla("textures/entity/player/wide/steve.png");

        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
        PlayerEntityModel model = this.getContextModel();
        model.head.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);
        matrices.translate(0.0f, 0.45f, 0.0f);
        model.body.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
