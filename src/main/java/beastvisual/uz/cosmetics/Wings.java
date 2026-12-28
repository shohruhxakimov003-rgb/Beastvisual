package beastvisual.uz.cosmetics;
import beastvisual.uz.config.BeastConfig;
import net.minecraft.client.render.*;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class Wings {
    private static final int[][] RANG = {
        {0xFFC9C9D8, 0xFF2E1745}, {0xFF5A1500, 0xFFFF6A00}, {0xFFE8FBFF, 0xFF6FD3FF}, {0xFF0B4D2A, 0xFF2EE68A},
        {0xFFD8D8D8, 0xFFFFFFFF}, {0xFF333340, 0xFF14141C}, {0xFF8A5A00, 0xFFFFD23F}, {0xFF9C2F6B, 0xFFFF8FD0}};
    private static final Identifier OQ = Identifier.of("minecraft", "textures/block/white_concrete.png");

    static void draw(MatrixStack m, PlayerEntityModel model, OrderedRenderCommandQueue q, int light, float age) {
        final int t = BeastConfig.wingType;
        float qoqish = 25 + MathHelper.sin(age * 0.12f) * 18;
        m.push();
        model.body.applyTransform(m);
        for (int taraf = -1; taraf <= 1; taraf += 2) {
            m.push();
            m.scale(taraf, 1, 1);
            m.translate(1 / 16f, 2 / 16f, 2.5f / 16f);
            m.scale(1.3f, 1.3f, 1.3f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-qoqish));
            q.submitCustom(m, RenderLayers.entityCutoutNoCull(OQ), (e, vc) -> chiz(e, vc, light, t));
            m.pop();
        }
        m.pop();
    }

    private static void chiz(MatrixStack.Entry e, VertexConsumer vc, int light, int t) {
        int suyak = RANG[t][0], parda = RANG[t][1];
        if (t == 4 || t == 5) {
            for (int i = 0; i < 8; i++) {
                float x = i * 2.2f, y = -i * 0.8f + (i > 4 ? (i - 4) * 1.6f : 0);
                chiziq(e, vc, light, parda, x, y, x + 2.5f, y + 9 + (i % 3) + i * 0.4f, 1.2f, 0.3f + i * 0.03f);
            }
            chiziq(e, vc, light, suyak, 0, 0, 10, -4, 1, 0.8f);
            chiziq(e, vc, light, suyak, 10, -4, 18, 0, 0.8f, 0.7f);
            return;
        }
        float[][] uch = {{21, -3}, {18, 6}, {12, 9}, {6, 7}, {0, 5}, {0, 0}};
        for (int i = 0; i < uch.length - 1; i++) {
            float[] u = uch[i], v = uch[i + 1];
            prizma(e, vc, light, parda, new float[]{9, u[0], (u[0] + v[0]) / 2 * 0.85f + 1.35f, v[0]},
                    new float[]{-6, u[1], (u[1] + v[1]) / 2 * 0.85f - 0.9f, v[1]}, 0.15f);
        }
        chiziq(e, vc, light, suyak, 0, 0, 9, -6, 0.9f, 0.7f);
        for (int i = 0; i < 4; i++) chiziq(e, vc, light, suyak, 9, -6, uch[i][0], uch[i][1], 0.8f, 0.6f);
        for (int i = 0; i < 4; i++) chiziq(e, vc, light, suyak, uch[i][0], uch[i][1], uch[i][0] + 0.8f, uch[i][1] + 2.5f, 0.4f, 0.4f);
        chiziq(e, vc, light, suyak, 9, -6, 10, -10, 0.4f, 0.4f);
    }

    private static void chiziq(MatrixStack.Entry e, VertexConsumer vc, int light, int rang,
                               float x1, float y1, float x2, float y2, float en, float qalin) {
        float dx = x2 - x1, dy = y2 - y1, l = MathHelper.sqrt(dx * dx + dy * dy);
        float nx = -dy / l * en, ny = dx / l * en;
        prizma(e, vc, light, rang, new float[]{x1 + nx, x2 + nx * 0.4f, x2 - nx * 0.4f, x1 - nx},
                new float[]{y1 + ny, y2 + ny * 0.4f, y2 - ny * 0.4f, y1 - ny}, qalin);
    }

    private static void prizma(MatrixStack.Entry e, VertexConsumer vc, int light, int rang, float[] x, float[] y, float q) {
        for (float z : new float[]{-q, q})
            for (int i = 0; i < 4; i++) nuqta(e, vc, light, rang, x[i], y[i], z, i);
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            nuqta(e, vc, light, rang, x[i], y[i], -q, 0);
            nuqta(e, vc, light, rang, x[j], y[j], -q, 1);
            nuqta(e, vc, light, rang, x[j], y[j], q, 2);
            nuqta(e, vc, light, rang, x[i], y[i], q, 3);
        }
    }

    private static void nuqta(MatrixStack.Entry e, VertexConsumer vc, int light, int rang, float x, float y, float z, int i) {
        vc.vertex(e, x / 16f, y / 16f, z / 16f).color(rang).texture(i == 1 || i == 2 ? 1 : 0, i > 1 ? 1 : 0)
          .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, 0, -1, 0);
    }
}
