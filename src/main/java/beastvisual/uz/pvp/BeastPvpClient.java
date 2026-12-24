package beastvisual.uz.pvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;

public class BeastPvpClient implements ClientModInitializer {

    private static LivingEntity lastTarget = null;
    private static long lastHitTime = 0;

    @Override
    public void onInitializeClient() {
        // 1. HIT PARTICLES & TARGET TRACKING
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity target) {
                lastTarget = target;
                lastHitTime = System.currentTimeMillis();
                for (int i = 0; i < 8; i++) {
                    world.addParticle(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(),
                            (world.random.nextDouble() - 0.5) * 0.4, 0.2, (world.random.nextDouble() - 0.5) * 0.4);
                }
            }
            return ActionResult.PASS;
        });

        // 2. TARGET HUD & JUMP CIRCLES (Yengil zarrachalar)
        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        // Jump circle effekti (sakraganda oyoq ostida halqa)
        if (!client.player.isOnGround() && client.player.getVelocity().y > 0.35 && client.world != null) {
            for (int angle = 0; angle < 360; angle += 30) {
                double rad = Math.toRadians(angle);
                client.world.addParticle(ParticleTypes.END_ROD,
                        client.player.getX() + Math.cos(rad) * 0.6,
                        client.player.getY() + 0.05,
                        client.player.getZ() + Math.sin(rad) * 0.6,
                        0, 0, 0);
            }
        }

        // Target HUD (Raqibga urilganda 4 soniya davomida jonini ko'rsatadi)
        if (lastTarget != null && lastTarget.isAlive() && (System.currentTimeMillis() - lastHitTime < 4000)) {
            int x = context.getScaledWindowWidth() / 2 + 15;
            int y = context.getScaledWindowHeight() / 2 + 15;
            float hp = Math.max(0, lastTarget.getHealth());
            float maxHp = Math.max(1, lastTarget.getMaxHealth());
            int barWidth = (int) ((hp / maxHp) * 100);

            context.fill(x - 4, y - 4, x + 104, y + 24, 0x90000000);
            context.drawTextWithShadow(client.textRenderer, lastTarget.getName(), x, y, 0xFFFFFFFF);
            context.fill(x, y + 12, x + 100, y + 18, 0xFF333333);
            context.fill(x, y + 12, x + barWidth, y + 18, 0xFFFF3333);
        }
    }
}
