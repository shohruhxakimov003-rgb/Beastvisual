package beastvisual.uz.cosmetics;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class Effects {
    private static final Identifier OQ = Identifier.of("minecraft", "textures/block/white_concrete.png");
    private static int turi;
    private static double x, y, z;
    private static long boshi;

    public static void start(int t, double px, double py, double pz) {
        turi = t; x = px; y = py; z = pz; boshi = System.currentTimeMillis();
    }

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            float t = (System.currentTimeMillis() - boshi) / 1000f;
            if (boshi == 0 || t > 4) return;
            var cam = ctx.worldState().cameraRenderState.pos;
            MatrixStack m = ctx.matrices();
            m.push();
            m.translate(x - cam.x, y - cam.y, z - cam.z);
            final int tur = turi;
            ctx.commandQueue().submitCustom(m, RenderLayers.entityCutoutNoCull(OQ), (e, vc) -> {
                if (tur == 7) tuynuk(e, vc, t);
                else if (tur == 8) qafas(e, vc, t);
                else ajdar(e, vc, t);
            });
            m.pop();
        });
    }

    private static float sin(float a) { return (float) Math.sin(a); }
    private static float cos(float a) { return (float) Math.cos(a); }

    private static void quad(MatrixStack.Entry e, VertexConsumer vc, int rang, float... p) {
        for (int i = 0; i < 4; i++)
            vc.vertex(e, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).color(rang).texture(i == 1 || i == 2 ? 1 : 0, i > 1 ? 1 : 0)
              .overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(e, 0, 1, 0);
    }

    private static void kub(MatrixStack.Entry e, VertexConsumer vc, int rang, float cx, float cy, float cz, float s, float yaw) {
        float ax = cos(yaw) * s, az = sin(yaw) * s;
        float[][] k = {{cx - ax + az, cz - az - ax}, {cx + ax + az, cz + az - ax}, {cx + ax - az, cz + az + ax}, {cx - ax - az, cz - az + ax}};
        for (int i = 0; i < 4; i++) {
            float[] a = k[i], b = k[(i + 1) % 4];
            int soya = i % 2 == 0 ? rang : toq(rang, 0.75f);
            quad(e, vc, soya, a[0], cy - s, a[1], b[0], cy - s, b[1], b[0], cy + s, b[1], a[0], cy + s, a[1]);
        }
        for (float h : new float[]{cy - s, cy + s})
            quad(e, vc, toq(rang, 0.9f), k[0][0], h, k[0][1], k[1][0], h, k[1][1], k[2][0], h, k[2][1], k[3][0], h, k[3][1]);
    }

    private static int toq(int c, float f) {
        return 0xFF000000 | (int) ((c >> 16 & 255) * f) << 16 | (int) ((c >> 8 & 255) * f) << 8 | (int) ((c & 255) * f);
    }

    private static void halqa(MatrixStack.Entry e, VertexConsumer vc, int rang, float h, float r1, float r2, float egik) {
        for (int i = 0; i < 48; i++) {
            float a = i * 0.1309f, b = a + 0.1309f;
            quad(e, vc, rang, cos(a) * r1, h + cos(a) * r1 * egik, sin(a) * r1, cos(a) * r2, h + cos(a) * r2 * egik, sin(a) * r2,
                    cos(b) * r2, h + cos(b) * r2 * egik, sin(b) * r2, cos(b) * r1, h + cos(b) * r1 * egik, sin(b) * r1);
        }
    }

    private static void tuynuk(MatrixStack.Entry e, VertexConsumer vc, float t) {
        float k = Math.min(1, t * 1.5f) * Math.min(1, (4 - t) * 2), h = 3.2f, r = 0.8f * k;
        // qora shar
        for (int i = 0; i < 12; i++) for (int j = 0; j < 20; j++) {
            float[] p = new float[12];
            int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int n = 0; n < 4; n++) {
                float u = q[n][0] * 0.2618f, v = q[n][1] * 0.31416f;
                p[n * 3] = sin(u) * cos(v) * r; p[n * 3 + 1] = h + cos(u) * r; p[n * 3 + 2] = sin(u) * sin(v) * r;
            }
            quad(e, vc, 0xFF050008, p);
        }
        halqa(e, vc, 0xFFFFE6FF, h, r * 1.05f, r * 1.18f, 0.25f);
        halqa(e, vc, 0xFFB44CFF, h, r * 1.45f, r * 1.7f, 0.25f);
        halqa(e, vc, 0xFF6A1FB0, h, r * 2.0f, r * 2.12f, 0.25f);
        // spiral oqim va tortilayotgan bo'laklar
        for (int i = 0; i < 90; i++) {
            float f = (i / 90f + t * 0.7f) % 1f, a = i % 3 * 2.094f + f * 8 + t * 3, rad = (1 - f) * 3.2f * k;
            kub(e, vc, i % 4 == 0 ? 0xFFFFFFFF : 0xFFC58BFF, cos(a) * rad, f * h, sin(a) * rad, 0.13f * (1 - f) + 0.03f, a);
        }
    }

    private static void qafas(MatrixStack.Entry e, VertexConsumer vc, float t) {
        if (t < 1.8f) { // kristall barglar yopiladi
            float yop = Math.min(1, t / 1.5f), r = 3f * (1 - yop) + 0.2f;
            for (int i = 0; i < 6; i++) {
                float a = i * 1.047f + t * 2, dx = cos(a), dz = sin(a), ox = -dz * 0.6f * (1.2f - yop * 0.5f), oz = dx * 0.6f * (1.2f - yop * 0.5f);
                quad(e, vc, i % 2 == 0 ? 0xFF35E0FF : 0xFF1A8FD0, dx * r, 0, dz * r, dx * (r + 0.4f) + ox, 1.2f, dz * (r + 0.4f) + oz,
                        dx * r * 0.3f, 2.8f, dz * r * 0.3f, dx * (r + 0.4f) - ox, 1.2f, dz * (r + 0.4f) - oz);
            }
        } else if (t < 3.3f) { // kichik kristall kubik
            float tush = Math.min(1, (t - 1.8f) * 2), s = 0.4f + 0.05f * sin(t * 14);
            kub(e, vc, 0xFF35E0FF, 0, 1.4f - tush, 0, s, t * 4);
            halqa(e, vc, 0xFFE8FDFF, 0.05f, (t - 1.8f) * 2.2f, (t - 1.8f) * 2.2f + 0.15f, 0);
        } else { // parchalanish
            float f = t - 3.3f;
            for (int i = 0; i < 40; i++) {
                float a = i * 2.4f, v = 2 + i % 5;
                kub(e, vc, i % 3 == 0 ? 0xFFFFFFFF : 0xFF35E0FF, cos(a) * v * f, 0.4f + (i % 7) * f - 2 * f * f, sin(a) * v * f, 0.12f * (1 - f), a);
            }
        }
    }

    private static void ajdar(MatrixStack.Entry e, VertexConsumer vc, float t) {
        halqa(e, vc, 0xFF35E0FF, 0.05f, t * 1.2f % 2.2f, t * 1.2f % 2.2f + 0.12f, 0);
        for (int i = 34; i >= 0; i--) {
            float q = t * 2.2f - i * 0.085f;
            if (q < 0) continue;
            float a = q * 2.3f, r = 1.6f, h = q * 0.9f, s = 0.3f * (1 - i / 45f) * Math.min(1, (4 - t) * 2);
            float px = cos(a) * r, pz = sin(a) * r;
            kub(e, vc, i % 2 == 0 ? 0xFF1FA36B : 0xFF27C281, px, h, pz, s, a);
            if (i % 3 == 0 && i > 0) kub(e, vc, 0xFFFFD23F, px, h + s * 1.4f, pz, s * 0.35f, a);
            if (i == 0) { // bosh
                float fx = -sin(a), fz = cos(a);
                kub(e, vc, 0xFF27C281, px + fx * 0.3f, h + 0.1f, pz + fz * 0.3f, s * 1.5f, a);
                kub(e, vc, 0xFF1FA36B, px + fx * 0.85f, h + 0.2f, pz + fz * 0.85f, s * 0.9f, a);
                kub(e, vc, 0xFFE8FFF2, px + fx * 0.85f, h - 0.3f, pz + fz * 0.85f, s * 0.6f, a);
                for (int n = -1; n <= 1; n += 2) {
                    float yx = fz * n * 0.38f, yz = -fx * n * 0.38f;
                    kub(e, vc, 0xFFFF3030, px + fx * 0.65f + yx, h + 0.35f, pz + fz * 0.65f + yz, 0.09f, a);
                    for (int j = 1; j <= 3; j++)
                        kub(e, vc, 0xFFFFD23F, px - fx * j * 0.18f + yx, h + 0.4f + j * 0.18f, pz - fz * j * 0.18f + yz, 0.12f - j * 0.02f, a);
                }
            }
        }
    }
}
