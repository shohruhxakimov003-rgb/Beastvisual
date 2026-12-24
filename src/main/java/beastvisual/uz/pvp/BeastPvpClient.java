package beastvisual.uz.pvp;
import beastvisual.uz.config.BeastConfig;
import beastvisual.uz.gui.BeastMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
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
                if (BeastConfig.hitParticles) for (int i = 0; i != 8; i++) w.addParticleClient(ParticleTypes.CRIT, le.getX(), le.getY() + 1, le.getZ(), (w.random.nextDouble() - 0.5) * 0.4, 0.2, (w.random.nextDouble() - 0.5) * 0.4);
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
        if (BeastConfig.showStats) {
            int fps = c.getCurrentFps(), ping = 0;
            if (c.getNetworkHandler() != null) { PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid()); if (e != null) ping = e.getLatency(); }
            String info = "§c§lBEAST §8| §fFPS: §a" + fps + " §8| §fPING: §e" + ping + "ms";
            ctx.fill(6, 6, 14 + c.textRenderer.getWidth(info), 20, 0x90000000);
            ctx.fill(6, 6, 8, 20, 0xFFFF2222);
            ctx.drawTextWithShadow(c.textRenderer, info, 11, 9, -1);
        }
        int wy = 26;
        for (BeastConfig.Waypoint w : BeastConfig.waypoints) {
            double dx = w.x - c.player.getX(), dz = w.z - c.player.getZ();
            int dist = (int) Math.sqrt(dx * dx + dz * dz);
            double ang = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0 - MathHelper.wrapDegrees(c.player.getYaw()));
            String dir = Math.abs(ang) < 25 ? "§a[TOGRI]" : (ang > 0 ? "§e[ONGGA]" : "§e[CHAPGA]");
            String wt = dir + " §b" + w.name + " §f[" + w.x + " " + w.y + " " + w.z + "] §7(" + dist + "m)";
            ctx.fill(6, wy, 12 + c.textRenderer.getWidth(wt), wy + 13, 0x90111319);
            ctx.drawTextWithShadow(c.textRenderer, wt, 9, wy + 2, -1);
            wy += 15;
        }
        if (BeastConfig.jumpCircles && !c.player.isOnGround() && c.player.getVelocity().y > 0.35 && c.world != null) {
            for (int a = 0; a != 360; a += 30) { double r = Math.toRadians(a); c.world.addParticleClient(ParticleTypes.END_ROD, c.player.getX() + Math.cos(r) * 0.6, c.player.getY() + 0.05, c.player.getZ() + Math.sin(r) * 0.6, 0, 0, 0); }
        }
        if (BeastConfig.targetHud && target != null && target.isAlive() && (System.currentTimeMillis() - hitTime < 4000)) {
            int x = ctx.getScaledWindowWidth() / 2 + 16, y = ctx.getScaledWindowHeight() / 2 + 16, boxW = 128, boxH = 34;
            float hp = Math.max(0, target.getHealth()), maxHp = Math.max(1, target.getMaxHealth());
            int barW = (int) ((hp / maxHp) * (boxW - 12));
            ctx.fill(x, y, x + boxW, y + boxH, 0xC80D1612);
            if (target instanceof AbstractClientPlayerEntity pl) {
                Identifier sk = pl.getSkin().body().texturePath();
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sk, x + 6, y + 5, 8f, 8f, 14, 14, 8, 8, 64, 64);
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sk, x + 6, y + 5, 40f, 8f, 14, 14, 8, 8, 64, 64);
            }
            ctx.drawTextWithShadow(c.textRenderer, target.getName(), x + 24, y + 8, 0xFFFFFFFF);
            String hpTxt = String.format("%.0fhp", hp);
            ctx.drawTextWithShadow(c.textRenderer, hpTxt, x + boxW - 6 - c.textRenderer.getWidth(hpTxt), y + 8, 0xFFCCCCCC);
            ctx.fill(x + 6, y + 23, x + boxW - 6, y + 28, 0xFF26332D);
            ctx.fill(x + 6, y + 23, x + 6 + barW, y + 28, 0xFFA8D8C8);
        }
    }
}