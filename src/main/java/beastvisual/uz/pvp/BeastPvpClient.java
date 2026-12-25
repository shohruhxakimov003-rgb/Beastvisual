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

    private int countItem(MinecraftClient c, Item item) {
        int total = 0;
        for (int i = 0; i != c.player.getInventory().size(); i++) {
            ItemStack st = c.player.getInventory().getStack(i);
            if (st.isOf(item)) total += st.getCount();
        }
        return total;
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
            String info = "§c§lBEAST §8| §fFPS: §a" + fps + " §8| §fPING: §e" + ping + "ms";
            ctx.fill(6, 6, 14 + c.textRenderer.getWidth(info), 20, 0x90000000);
            ctx.fill(6, 6, 8, 20, 0xFFFF2222);
            ctx.drawTextWithShadow(c.textRenderer, info, 11, 9, -1);
        }

        // Set mustahkamligi foizda (O`ng pastki burchakda, rasmdagidek)
        if (BeastConfig.armorHud) {
            ItemStack[] armors = new ItemStack[] {
                c.player.getEquippedStack(EquipmentSlot.HEAD),
                c.player.getEquippedStack(EquipmentSlot.CHEST),
                c.player.getEquippedStack(EquipmentSlot.LEGS),
                c.player.getEquippedStack(EquipmentSlot.FEET)
            };
            int ax = sw - 56, ay = sh - 78;
            for (int i = 0; i != armors.length; i++) {
                ItemStack st = armors[i];
                if (!st.isEmpty()) {
                    ctx.drawItem(st, ax, ay + i * 18);
                    if (st.isDamageable()) {
                        int pct = Math.max(0, (int) (((st.getMaxDamage() - st.getDamage()) * 100.0f) / st.getMaxDamage()));
                        int col = pct > 50 ? 0xFFFFFFFF : (pct > 25 ? 0xFFFFAA00 : 0xFFFF3333);
                        ctx.drawTextWithShadow(c.textRenderer, pct + "%", ax + 18, ay + i * 18 + 4, col);
                    }
                }
            }
        }

        // O`rtada asosiy PvP buyumlari soni (rasmdagidek vertikal ustun)
        if (BeastConfig.invHud) {
            Item[] pvpItems = new Item[] { Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING };
            int ix = sw / 2 - 8, iy = sh / 2 + 12;
            for (Item it : pvpItems) {
                int cnt = countItem(c, it);
                if (cnt > 0) {
                    ctx.drawItem(new ItemStack(it), ix, iy);
                    ctx.drawTextWithShadow(c.textRenderer, String.valueOf(cnt), ix + 17, iy + 5, 0xFFFFFFFF);
                    iy += 17;
                }
            }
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

        if (BeastConfig.targetHud && target != null && target.isAlive() && (System.currentTimeMillis() - hitTime < 5000)) {
            int x = sw / 2 + 18, y = sh / 2 + 16, boxW = 142, boxH = 38;
            float hp = Math.max(0, target.getHealth() + target.getAbsorptionAmount());
            float maxHp = Math.max(1, target.getMaxHealth());
            int barW = (int) (Math.min(1.0f, hp / maxHp) * (boxW - 36));

            ctx.fill(x, y, x + boxW, y + boxH, 0x880E1018);
            ctx.fill(x, y, x + boxW, y + 1, 0x40FFFFFF);
            ctx.fill(x, y + boxH - 1, x + boxW, y + boxH, 0x40FFFFFF);
            ctx.fill(x, y, x + 1, y + boxH, 0x40FFFFFF);
            ctx.fill(x + boxW - 1, y, x + boxW, y + boxH, 0x40FFFFFF);

            if (target instanceof AbstractClientPlayerEntity pl) {
                Identifier sk = pl.getSkin().body().texturePath();
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sk, x + 6, y + 7, 8f, 8f, 24, 24, 8, 8, 64, 64);
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sk, x + 6, y + 7, 40f, 8f, 24, 24, 8, 8, 64, 64);
            } else {
                ctx.fill(x + 6, y + 7, x + 30, y + 31, 0x60FF3333);
            }

            ctx.drawTextWithShadow(c.textRenderer, target.getName(), x + 34, y + 7, 0xFFFFFFFF);
            String hpTxt = String.format("%.1f", hp);
            ctx.drawTextWithShadow(c.textRenderer, hpTxt, x + boxW - 6 - c.textRenderer.getWidth(hpTxt), y + 7, 0xFF88AAFF);

            ctx.fill(x + 34, y + 20, x + boxW - 6, y + 25, 0x70252836);
            ctx.fill(x + 34, y + 20, x + 34 + barW, y + 25, 0xFF7B68EE);

            ItemStack[] gear = new ItemStack[] {
                target.getEquippedStack(EquipmentSlot.HEAD),
                target.getEquippedStack(EquipmentSlot.CHEST),
                target.getEquippedStack(EquipmentSlot.LEGS),
                target.getEquippedStack(EquipmentSlot.FEET),
                target.getMainHandStack(),
                target.getOffHandStack()
            };
            int gx = x + 14, gy = y + boxH + 2;
            ctx.fill(gx - 3, gy, gx + 99, gy + 18, 0x800E1018);
            for (int i = 0; i != gear.length; i++) {
                ItemStack st = gear[i];
                if (!st.isEmpty()) {
                    ctx.drawItem(st, gx + i * 16, gy + 1);
                    ctx.drawStackOverlay(c.textRenderer, st, gx + i * 16, gy + 1);
                }
            }
        }
    }
}