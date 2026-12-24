package beastvisual.uz.cosmetics;
import beastvisual.uz.config.BeastConfig;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
public class BeastCosmeticsRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier TEX = Identifier.of("beast-visual", "white.png");
    private static final Identifier WINGS = Identifier.of("beast-visual", "wings.png");
    public BeastCosmeticsRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) { super(ctx); }
    @Override public void render(MatrixStack m, OrderedRenderCommandQueue q, int l, PlayerEntityRenderState st, float la, float ld) {
        if (st.invisible || BeastConfig.cosmeticMode == 0) return;
        if (BeastConfig.cosmeticMode == 1) {
            m.push(); m.translate(0.0f, -0.05f, 0.16f);
            float flap = MathHelper.sin(st.age * 0.22f) * 14.0f + 18.0f;
            m.push(); m.translate(0.08f, 0.0f, 0.0f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(flap));
            q.submitCustom(m, RenderLayers.entityCutoutNoCull(WINGS), (e, c) -> wingQuad(e, c, l, 0.0f, 1.35f, -0.25f, 0.65f, false)); m.pop();
            m.push(); m.translate(-0.08f, 0.0f, 0.0f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-flap));
            q.submitCustom(m, RenderLayers.entityCutoutNoCull(WINGS), (e, c) -> wingQuad(e, c, l, -1.35f, 0.0f, -0.25f, 0.65f, true)); m.pop();
            m.pop();
        } else if (BeastConfig.cosmeticMode == 2) {
            m.push();
            float hover = MathHelper.sin(st.age * 0.14f) * 0.06f;
            m.translate(0.55f, -0.58f + hover, -0.15f); m.scale(0.32f, 0.32f, 0.32f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(st.age * 0.08f) * 12.0f));
            Identifier sk = st.skinTextures.body().texturePath();
            PlayerEntityModel mod = getContextModel();
            q.submitModelPart(mod.head, m, RenderLayers.entityCutoutNoCull(sk), l, OverlayTexture.DEFAULT_UV, null, false, false, -1, null, 0);
            q.submitModelPart(mod.body, m, RenderLayers.entityCutoutNoCull(sk), l, OverlayTexture.DEFAULT_UV, null, false, false, -1, null, 0);
            q.submitModelPart(mod.rightArm, m, RenderLayers.entityCutoutNoCull(sk), l, OverlayTexture.DEFAULT_UV, null, false, false, -1, null, 0);
            q.submitModelPart(mod.leftArm, m, RenderLayers.entityCutoutNoCull(sk), l, OverlayTexture.DEFAULT_UV, null, false, false, -1, null, 0);
            q.submitModelPart(mod.rightLeg, m, RenderLayers.entityCutoutNoCull(sk), l, OverlayTexture.DEFAULT_UV, null, false, false, -1, null, 0);
            q.submitModelPart(mod.leftLeg, m, RenderLayers.entityCutoutNoCull(sk), l, OverlayTexture.DEFAULT_UV, null, false, false, -1, null, 0);
            m.pop();
        } else if (BeastConfig.cosmeticMode == 3) {
            m.push(); getContextModel().head.applyTransform(m); m.translate(0, -0.52f, 0);
            q.submitCustom(m, RenderLayers.entityTranslucent(TEX), (e, c) -> {
                for (int i = 0; i != 16; i++) {
                    float a1 = (float)(i * 2 * Math.PI / 16), a2 = (float)((i + 1) * 2 * Math.PI / 16);
                    c.vertex(e, 0, -0.22f, 0).color(255, 50, 50, 220).texture(0.5f, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                    c.vertex(e, MathHelper.cos(a1) * 0.45f, 0, MathHelper.sin(a1) * 0.45f).color(140, 10, 10, 220).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                    c.vertex(e, MathHelper.cos(a2) * 0.45f, 0, MathHelper.sin(a2) * 0.45f).color(140, 10, 10, 220).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                    c.vertex(e, 0, -0.22f, 0).color(255, 50, 50, 220).texture(0.5f, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                }
            });
            m.pop();
        } else if (BeastConfig.cosmeticMode == 4) {
            m.push(); getContextModel().head.applyTransform(m); m.translate(0, -0.62f + MathHelper.sin(st.age * 0.1f) * 0.02f, 0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(st.age * 2f));
            q.submitCustom(m, RenderLayers.entityTranslucent(TEX), (e, c) -> plainQuad(e, c, l, -0.25f, 0.25f, -0.02f, 0.02f, 255, 200, 40, 240));
            m.pop();
        }
    }
    private void wingQuad(MatrixStack.Entry e, VertexConsumer c, int l, float x1, float x2, float y1, float y2, boolean flip) {
        float u1 = flip ? 1.0f : 0.0f, u2 = flip ? 0.0f : 1.0f;
        c.vertex(e, x1, y1, 0.0f).color(255, 255, 255, 255).texture(u1, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x2, y1, 0.04f).color(255, 255, 255, 255).texture(u2, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x2, y2, 0.08f).color(255, 255, 255, 255).texture(u2, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x1, y2, 0.0f).color(255, 255, 255, 255).texture(u1, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
    }
    private void plainQuad(MatrixStack.Entry e, VertexConsumer c, int l, float x1, float x2, float y1, float y2, int r, int g, int b, int a) {
        c.vertex(e, x1, y1, 0).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x2, y1, 0).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x2, y2, 0.04f).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x1, y2, 0.04f).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
    }
}