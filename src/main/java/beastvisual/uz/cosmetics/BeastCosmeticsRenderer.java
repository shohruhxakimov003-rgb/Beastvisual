package beastvisual.uz.cosmetics;
import beastvisual.uz.config.BeastConfig;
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
    private static final Identifier TEX = Identifier.ofVanilla("textures/misc/white.png");
    public BeastCosmeticsRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) { super(ctx); }
    @Override public void render(MatrixStack m, VertexConsumerProvider vc, int l, PlayerEntityRenderState st, float la, float ld) {
        if (st.invisible || BeastConfig.cosmeticMode == 0) return;
        if (BeastConfig.cosmeticMode == 1) {
            m.push(); m.translate(0, 0.15f, 0.16f);
            float f = MathHelper.sin(st.age * 0.25f) * 18f + 22f;
            VertexConsumer c = vc.getBuffer(RenderLayer.getEntityTranslucent(TEX));
            m.push(); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f)); q(m, c, l, -0.75f, 0, 0, 0.65f, 255, 40, 40, 210); m.pop();
            m.push(); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f)); q(m, c, l, 0, 0.75f, 0, 0.65f, 255, 40, 40, 210); m.pop();
            m.pop();
        } else if (BeastConfig.cosmeticMode == 2) {
            m.push(); m.translate(0.36f, -0.18f + MathHelper.sin(st.age * 0.15f) * 0.03f, 0); m.scale(0.28f, 0.28f, 0.28f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(st.age * 0.1f) * 15f));
            Identifier sk = MinecraftClient.getInstance().player != null ? MinecraftClient.getInstance().player.getSkinTextures().texture() : Identifier.ofVanilla("textures/entity/player/wide/steve.png");
            VertexConsumer c = vc.getBuffer(RenderLayer.getEntityCutoutNoCull(sk));
            getContextModel().head.render(m, c, l, OverlayTexture.DEFAULT_UV);
            m.translate(0, 0.45f, 0); getContextModel().body.render(m, c, l, OverlayTexture.DEFAULT_UV);
            m.pop();
        } else if (BeastConfig.cosmeticMode == 3) {
            m.push(); getContextModel().head.rotate(m); m.translate(0, -0.52f, 0);
            VertexConsumer c = vc.getBuffer(RenderLayer.getEntityTranslucent(TEX)); MatrixStack.Entry e = m.peek();
            for (int i = 0; i < 16; i++) {
                float a1 = (float)(i * 2 * Math.PI / 16), a2 = (float)((i + 1) * 2 * Math.PI / 16);
                c.vertex(e, 0, -0.22f, 0).color(255, 50, 50, 220).texture(0.5f, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                c.vertex(e, MathHelper.cos(a1) * 0.45f, 0, MathHelper.sin(a1) * 0.45f).color(140, 10, 10, 220).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                c.vertex(e, MathHelper.cos(a2) * 0.45f, 0, MathHelper.sin(a2) * 0.45f).color(140, 10, 10, 220).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
                c.vertex(e, 0, -0.22f, 0).color(255, 50, 50, 220).texture(0.5f, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 1, 0);
            }
            m.pop();
        } else if (BeastConfig.cosmeticMode == 4) {
            m.push(); getContextModel().head.rotate(m); m.translate(0, -0.62f + MathHelper.sin(st.age * 0.1f) * 0.02f, 0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(st.age * 2f));
            q(m, vc.getBuffer(RenderLayer.getEntityTranslucent(TEX)), l, -0.25f, 0.25f, -0.02f, 0.02f, 255, 200, 40, 240);
            m.pop();
        }
    }
    private void q(MatrixStack m, VertexConsumer c, int l, float x1, float x2, float y1, float y2, int r, int g, int b, int a) {
        MatrixStack.Entry e = m.peek();
        c.vertex(e, x1, y1, 0).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x2, y1, 0).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x2, y2, 0.04f).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
        c.vertex(e, x1, y2, 0.04f).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(e, 0, 0, 1);
    }
}