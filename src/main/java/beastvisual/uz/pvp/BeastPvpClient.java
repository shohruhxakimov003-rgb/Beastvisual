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
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class BeastPvpClient implements ClientModInitializer {
    private static KeyBinding menuKey, wingKey;
    private static LivingEntity target = null;
    private static long hitTime = 0;

    @Override public void onInitializeClient() {
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("beast-visual", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beastvisual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, cat));
        wingKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.beastvisual.wings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, cat));
        beastvisual.uz.gui.WingMenuScreen.load();
        beastvisual.uz.cosmetics.Effects.init();
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            killFx(c);
            while (wingKey.wasPressed()) c.setScreen(new beastvisual.uz.gui.WingMenuScreen());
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

    private static double kx, ky, kz;
    private static int kt = 0, kturi = 0, ksoni = 0;

    private static void killFx(MinecraftClient c) {
        if (c.world == null) { kt = 0; return; }
        if (target != null && System.currentTimeMillis() - hitTime < 5000 && (target.isDead() || target.getHealth() <= 0)) {
            kx = target.getX(); ky = target.getY(); kz = target.getZ();
            kturi = BeastConfig.killEffect == 0 ? 6 + (ksoni++ % 3) : BeastConfig.killEffect;
            kt = BeastConfig.killEffect == 5 ? 0 : 30;
            if (kturi >= 6 && kt > 0) { beastvisual.uz.cosmetics.Effects.start(kturi, kx, ky, kz); kt = 0; }
            target = null;
        }
        if (kt <= 0) return;
        int q = 30 - kt--;
        for (int i = 0; i < 4; i++) {
            double a = q * 0.45 + i * Math.PI / 2, x = Math.cos(a), z = Math.sin(a);
            if (kturi == 6) {
                if (i > 0) continue;
                for (int k = 0; k < 3; k++) {
                    double t = q + k / 3.0, a2 = t * 0.5, rad = 1.6 - t * 0.025;
                    double hx = kx + Math.cos(a2) * rad, hy = ky + t * 0.13, hz = kz + Math.sin(a2) * rad;
                    // tana
                    for (int n = 0; n < 4; n++)
                        c.world.addParticleClient(ParticleTypes.SOUL_FIRE_FLAME, hx + (Math.random() - 0.5) * 0.25,
                            hy + (Math.random() - 0.5) * 0.25, hz + (Math.random() - 0.5) * 0.25, 0, 0, 0);
                    // shoxlar
                    if (k == 0) for (int n = -1; n <= 1; n += 2)
                        c.world.addParticleClient(ParticleTypes.END_ROD, hx + Math.cos(a2) * n * 0.35, hy + 0.4,
                            hz + Math.sin(a2) * n * 0.35, 0, 0.01, 0);
                }
                // og'zidan olov
                double a3 = q * 0.5;
                c.world.addParticleClient(ParticleTypes.FLAME, kx + Math.cos(a3) * (1.6 - q * 0.025), ky + q * 0.13,
                    kz + Math.sin(a3) * (1.6 - q * 0.025), -Math.sin(a3) * 0.15, 0.03, Math.cos(a3) * 0.15);
                continue;
            }
            if (kturi == 1) c.world.addParticleClient(ParticleTypes.FLAME, kx + x, ky + q * 0.1, kz + z, 0, 0.02, 0);
            else if (kturi == 2) c.world.addParticleClient(ParticleTypes.SOUL_FIRE_FLAME, kx + x * q * 0.1, ky + 0.2, kz + z * q * 0.1, 0, 0.08, 0);
            else if (kturi == 3) c.world.addParticleClient(ParticleTypes.END_ROD, kx, ky + q * 0.15, kz, x * 0.12, 0.02, z * 0.12);
            else if (q % 3 == 0) c.world.addParticleClient(ParticleTypes.HEART, kx + x * 0.8, ky + 1 + q * 0.05, kz + z * 0.8, 0, 0.1, 0);
        }
    }

    private String formatTime(int ticks) {
        if (ticks == -1 || ticks > 72000) return "inf";
        int sec = ticks / 20;
        return String.format("%d:%02d", sec / 60, sec % 60);
    }

    private void hud(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden) return;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        if (BeastConfig.skyTheme == 1) ctx.fill(0, 0, sw, sh, 0x18FF0000);
        else if (BeastConfig.skyTheme == 2) ctx.fill(0, 0, sw, sh, 0x188800FF);

        if (BeastConfig.showStats) {
            int fps = c.getCurrentFps(), ping = 0;
            if (c.getNetworkHandler() != null) { PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid()); if (e != null) ping = e.getLatency(); }
            String info = "§9~ §fbeastvisual.uz §8| §f" + ping + " ms §8| §f" + fps + " FPS";
            int w = c.textRenderer.getWidth(info) + 14, wx = sw / 2 - w / 2, wy = 16;
            ctx.fill(wx, wy, wx + w, wy + 15, 0x95101118);
            ctx.fill(wx, wy, wx + w, wy + 1, 0x358866FF);
            ctx.drawTextWithShadow(c.textRenderer, info, wx + 7, wy + 4, -1);
        }

        int py = sh / 2 - 48, countEff = 0;
        for (StatusEffectInstance eff : c.player.getStatusEffects()) {
            if (eff.getEffectType() == StatusEffects.NIGHT_VISION && BeastConfig.fullBright) continue;
            countEff++;
        }
        if (countEff > 0) {
            ctx.fill(6, py, 108, py + 16 + countEff * 12, 0x85101118);
            ctx.drawTextWithShadow(c.textRenderer, "§9* §fPotions", 11, py + 4, -1);
            int ey = py + 16;
            for (StatusEffectInstance eff : c.player.getStatusEffects()) {
                if (eff.getEffectType() == StatusEffects.NIGHT_VISION && BeastConfig.fullBright) continue;
                String name = Text.translatable(eff.getTranslationKey()).getString();
                if (eff.getAmplifier() > 0) name += " " + (eff.getAmplifier() + 1);
                if (name.length() > 13) name = name.substring(0, 12) + ".";
                String tm = formatTime(eff.getDuration());
                ctx.drawTextWithShadow(c.textRenderer, "§7" + name, 11, ey, -1);
                ctx.drawTextWithShadow(c.textRenderer, "§f" + tm, 103 - c.textRenderer.getWidth(tm), ey, -1);
                ey += 12;
            }
        }
        if (BeastConfig.armorHud) {
            ItemStack[] armors = new ItemStack[] {
                c.player.getEquippedStack(EquipmentSlot.HEAD),
                c.player.getEquippedStack(EquipmentSlot.CHEST),
                c.player.getEquippedStack(EquipmentSlot.LEGS),
                c.player.getEquippedStack(EquipmentSlot.FEET)
            };
            int ax = sw - 54, ay = sh - 74;
            for (int i = 0; i != armors.length; i++) {
                ItemStack st = armors[i];
                if (!st.isEmpty()) {
                    ctx.drawItem(st, ax, ay + i * 17);
                    if (st.isDamageable()) {
                        int pct = Math.max(0, (int) (((st.getMaxDamage() - st.getDamage()) * 100.0f) / st.getMaxDamage()));
                        int col = pct > 50 ? 0xFFFFFFFF : (pct > 25 ? 0xFFFFAA00 : 0xFFFF3333);
                        ctx.drawTextWithShadow(c.textRenderer, pct + "%", ax + 18, ay + i * 17 + 4, col);
                    }
                }
            }
        }

        if (BeastConfig.invHud) {
            ctx.getMatrices().pushMatrix();
            float sc = 0.78f;
            ctx.getMatrices().scale(sc, sc);
            int ix = (int)((sw / 2 - 64) / sc), iy = (int)((sh - 86) / sc);
            ctx.fill(ix - 2, iy - 2, ix + 164, iy + 56, 0x5512141C);
            for (int r = 0; r != 4; r++) ctx.fill(ix - 2, iy - 2 + r * 19, ix + 164, iy - 1 + r * 19, 0x35FFFFFF);
            for (int cl = 0; cl != 10; cl++) ctx.fill(ix - 2 + cl * 18, iy - 2, ix - 1 + cl * 18, iy + 56, 0x35FFFFFF);
            for (int slot = 9; slot != 36; slot++) {
                ItemStack st = c.player.getInventory().getStack(slot);
                if (!st.isEmpty()) {
                    int sx = ix + ((slot - 9) % 9) * 18, sy = iy + ((slot - 9) / 9) * 19;
                    ctx.drawItem(st, sx, sy);
                    ctx.drawStackOverlay(c.textRenderer, st, sx, sy);
                }
            }
            ctx.getMatrices().popMatrix();
        }
        Item[] cdItems = new Item[] { Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE };
        int cy = sh / 2 - 20, cdCount = 0;
        for (Item it : cdItems) if (c.player.getItemCooldownManager().isCoolingDown(new ItemStack(it))) cdCount++;
        if (cdCount > 0) {
            int cx = sw - 118;
            ctx.fill(cx, cy, cx + 112, cy + 16 + cdCount * 16, 0x90101118);
            ctx.drawTextWithShadow(c.textRenderer, "§e* §fCooldowns", cx + 5, cy + 4, -1);
            int rowY = cy + 16;
            for (Item it : cdItems) {
                ItemStack st = new ItemStack(it);
                if (c.player.getItemCooldownManager().isCoolingDown(st)) {
                    float prog = c.player.getItemCooldownManager().getCooldownProgress(st, 0.0f);
                    ctx.drawItem(st, cx + 4, rowY - 2);
                    ctx.drawTextWithShadow(c.textRenderer, "§7" + st.getName().getString(), cx + 22, rowY + 2, -1);
                    ctx.fill(cx + 5, rowY + 13, cx + 107, rowY + 15, 0xFF2A2A35);
                    ctx.fill(cx + 5, rowY + 13, cx + 5 + (int)(prog * 102), rowY + 15, 0xFFFF3344);
                    rowY += 16;
                }
            }
        }

        int wy = 36;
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

        if (target != null && target.isAlive() && System.currentTimeMillis() - hitTime < 5000) {
            float jon = target.getHealth() + target.getAbsorptionAmount();
            String t = String.valueOf((int) Math.ceil(jon));
            int rang = jon > 12 ? 0xFF55FF55 : (jon > 6 ? 0xFFFFFF55 : 0xFFFF5555);
            ctx.drawTextWithShadow(c.textRenderer, t, sw / 2 - 14 - c.textRenderer.getWidth(t), sh / 2 - 4, rang);
        }

        if (BeastConfig.targetHud && target != null && target.isAlive() && (System.currentTimeMillis() - hitTime < 5000)) {
            int x = sw / 2 + 18, y = sh / 2 + 16, boxW = 142, boxH = 38;
            float hp = Math.max(0, target.getHealth() + target.getAbsorptionAmount()), maxHp = Math.max(1, target.getMaxHealth());
            int barW = (int) (Math.min(1.0f, hp / maxHp) * (boxW - 36));
            ctx.fill(x, y, x + boxW, y + boxH, 0x880E1018);
            if (target instanceof AbstractClientPlayerEntity pl) {
                Identifier sk = pl.getSkin().body().texturePath();
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sk, x + 6, y + 7, 8f, 8f, 24, 24, 8, 8, 64, 64);
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sk, x + 6, y + 7, 40f, 8f, 24, 24, 8, 8, 64, 64);
            }
            ctx.drawTextWithShadow(c.textRenderer, target.getName(), x + 34, y + 7, 0xFFFFFFFF);
            String hpTxt = String.format("%.1f", hp);
            ctx.drawTextWithShadow(c.textRenderer, hpTxt, x + boxW - 6 - c.textRenderer.getWidth(hpTxt), y + 7, 0xFF88AAFF);
            ctx.fill(x + 34, y + 20, x + boxW - 6, y + 25, 0x70252836);
            ctx.fill(x + 34, y + 20, x + 34 + barW, y + 25, 0xFF7B68EE);
            ItemStack[] gear = new ItemStack[] {
                target.getEquippedStack(EquipmentSlot.HEAD), target.getEquippedStack(EquipmentSlot.CHEST),
                target.getEquippedStack(EquipmentSlot.LEGS), target.getEquippedStack(EquipmentSlot.FEET),
                target.getMainHandStack(), target.getOffHandStack()
            };
            int gx = x + 14, gy = y + boxH + 2;
            ctx.fill(gx - 3, gy, gx + 99, gy + 18, 0x800E1018);
            for (int i = 0; i != gear.length; i++) {
                ItemStack st = gear[i];
                if (!st.isEmpty()) { ctx.drawItem(st, gx + i * 16, gy + 1); ctx.drawStackOverlay(c.textRenderer, st, gx + i * 16, gy + 1); }
            }
        }
    }
}