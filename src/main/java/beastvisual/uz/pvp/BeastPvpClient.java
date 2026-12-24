package beastvisual.uz.pvp;
import beastvisual.uz.config.BeastConfig;
import beastvisual.uz.gui.BeastMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
public class BeastPvpClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static LivingEntity target = null;
    private static long hitTime = 0;
    @Override public void onInitializeClient() {
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("beast-visual", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beastvisual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, cat));
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (menuKey.wasPressed()) c.setScreen(new BeastMenuScreen());
            if (c.player != null && BeastConfig.fullBright) c.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        });
        AttackEntityCallback.EVENT.register((p, w, h, e, hr) -> {
            if (w.isClient() && e instanceof LivingEntity le) {
                target = le; hitTime = System.currentTimeMillis();
                if (BeastConfig.hitParticles) for (int i = 0; i < 8; i++) w.addParticleClient(ParticleTypes.CRIT, le.getX(), le.getY() + 1, le.getZ(), (w.random.nextDouble() - 0.5) * 0.4, 0.2, (w.random.nextDouble() - 0.5) * 0.4);
            }
            return ActionResult.PASS;
        });
        HudRenderCallback.EVENT.register(this::hud);
    }
    private void hud(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden) return;
        if (BeastConfig.skyTheme == 1) ctx.fill(0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), 0x18FF0000);
        else if (BeastConfig.skyTheme == 2) ctx.fill(0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), 0x188800FF);
        if (BeastConfig.jumpCircles && !c.player.isOnGround() && c.player.getVelocity().y > 0.35 && c.world != null) {
            for (int a = 0; a < 360; a += 30) { double r = Math.toRadians(a); c.world.addParticleClient(ParticleTypes.END_ROD, c.player.getX() + Math.cos(r) * 0.6, c.player.getY() + 0.05, c.player.getZ() + Math.sin(r) * 0.6, 0, 0, 0); }
        }
        if (BeastConfig.targetHud && target != null && target.isAlive() && (System.currentTimeMillis() - hitTime < 4000)) {
            int x = ctx.getScaledWindowWidth() / 2 + 15, y = ctx.getScaledWindowHeight() / 2 + 15;
            int w = (int) ((Math.max(0, target.getHealth()) / Math.max(1, target.getMaxHealth())) * 100);
            ctx.fill(x - 4, y - 4, x + 104, y + 24, 0x90000000);
            ctx.drawTextWithShadow(c.textRenderer, target.getName(), x, y, -1);
            ctx.fill(x, y + 12, x + 100, y + 18, 0xFF333333);
            ctx.fill(x, y + 12, x + w, y + 18, 0xFFFF3333);
        }
    }
}