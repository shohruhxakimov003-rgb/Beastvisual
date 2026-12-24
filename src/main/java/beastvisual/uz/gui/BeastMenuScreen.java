package beastvisual.uz.gui;
import beastvisual.uz.config.BeastConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
public class BeastMenuScreen extends Screen {
    private static int tab = 0;
    private TextFieldWidget coordField;
    public BeastMenuScreen() { super(Text.literal("Beast Visual")); }
    @Override protected void init() {
        int cx = width / 2, cy = height / 2, x0 = cx - 190, y0 = cy - 110;
        addDrawableChild(ButtonWidget.builder(Text.literal(tab == 0 ? "§bNastroyki" : "§7Nastroyki"), b -> { tab = 0; clearAndInit(); }).dimensions(x0 + 35, y0 + 8, 75, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(tab == 1 ? "§bMetki" : "§7Metki"), b -> { tab = 1; clearAndInit(); }).dimensions(x0 + 115, y0 + 8, 65, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§7[SET]"), b -> { tab = 0; clearAndInit(); }).dimensions(cx - 42, y0 + 205, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§b[GPS]"), b -> { tab = 1; clearAndInit(); }).dimensions(cx + 2, y0 + 205, 40, 20).build());
        if (tab == 0) {
            int sy = y0 + 42, c1 = cx - 170, c2 = cx + 10;
            addDrawableChild(ButtonWidget.builder(Text.literal("Qilich Anim: " + st(BeastConfig.customSword)), b -> { BeastConfig.customSword = !BeastConfig.customSword; clearAndInit(); }).dimensions(c1, sy, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Tovlanish: " + st(BeastConfig.itemGlow)), b -> { BeastConfig.itemGlow = !BeastConfig.itemGlow; clearAndInit(); }).dimensions(c1, sy + 26, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Cosmetic: " + cos()), b -> { BeastConfig.cosmeticMode = (BeastConfig.cosmeticMode + 1) % 4; clearAndInit(); }).dimensions(c1, sy + 52, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("FPS & Ping: " + st(BeastConfig.showStats)), b -> { BeastConfig.showStats = !BeastConfig.showStats; clearAndInit(); }).dimensions(c1, sy + 78, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Target HUD: " + st(BeastConfig.targetHud)), b -> { BeastConfig.targetHud = !BeastConfig.targetHud; clearAndInit(); }).dimensions(c2, sy, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Particles/Jump: " + st(BeastConfig.hitParticles)), b -> { BeastConfig.hitParticles = !BeastConfig.hitParticles; BeastConfig.jumpCircles = BeastConfig.hitParticles; clearAndInit(); }).dimensions(c2, sy + 26, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("FullBright: " + st(BeastConfig.fullBright)), b -> { BeastConfig.fullBright = !BeastConfig.fullBright; clearAndInit(); }).dimensions(c2, sy + 52, 160, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Shader: " + sky()), b -> { BeastConfig.skyTheme = (BeastConfig.skyTheme + 1) % 3; clearAndInit(); }).dimensions(c2, sy + 78, 160, 20).build());
        } else {
            coordField = new TextFieldWidget(textRenderer, cx - 105, y0 + 45, 145, 20, Text.literal("999 -99 1111"));
            coordField.setPlaceholder(Text.literal("999 -99 1111"));
            addDrawableChild(coordField);
            addDrawableChild(ButtonWidget.builder(Text.literal("§b+ Sozdat metku"), b -> addWp()).dimensions(cx + 45, y0 + 45, 115, 20).build());
            for (int i = 0; i != BeastConfig.waypoints.size() && i != 4; i++) {
                int idx = i;
                BeastConfig.Waypoint w = BeastConfig.waypoints.get(i);
                addDrawableChild(ButtonWidget.builder(Text.literal("§c[X] " + w.name + " (" + w.x + " " + w.y + " " + w.z + ")"), b -> { BeastConfig.waypoints.remove(idx); clearAndInit(); }).dimensions(cx - 105, y0 + 75 + i * 24, 265, 20).build());
            }
        }
    }
    private void addWp() {
        if (coordField == null) return;
        String[] p = coordField.getText().trim().split("\s+");
        try {
            if (p.length == 3) BeastConfig.waypoints.add(new BeastConfig.Waypoint("RTP", Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])));
            else if (p.length >= 4) BeastConfig.waypoints.add(new BeastConfig.Waypoint(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3])));
            clearAndInit();
        } catch (Exception ignored) {}
    }
    private String st(boolean v) { return v ? "§aYONIQ" : "§cOCHIQ"; }
    private String cos() { return switch(BeastConfig.cosmeticMode) { case 1 -> "§cDemon+Pet"; case 2 -> "§bChinaHat"; case 3 -> "§6Toj"; default -> "§7Yoq"; }; }
    private String sky() { return switch(BeastConfig.skyTheme) { case 1 -> "§cQizil"; case 2 -> "§dBinafsha"; default -> "§fOddiy"; }; }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        int cx = width / 2, cy = height / 2, x0 = cx - 190, y0 = cy - 110;
        ctx.fill(x0, y0, x0 + 380, y0 + 200, 0xF0111319);
        ctx.fill(x0, y0 + 32, x0 + 380, y0 + 33, 0xFF232733);
        ctx.fill(x0 + 115, y0 + 33, x0 + 116, y0 + 200, 0xFF232733);
        ctx.drawTextWithShadow(textRenderer, "§b§lBV", x0 + 12, y0 + 13, -1);
        ctx.fill(cx - 48, y0 + 202, cx + 48, y0 + 228, 0xF0111319);
        if (tab == 1 && BeastConfig.waypoints.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "§fU vas netu metok ;(", cx + 55, y0 + 100, -1);
            ctx.drawCenteredTextWithShadow(textRenderer, "§7Vvedite: 999 -99 1111", cx + 55, y0 + 115, -1);
        }
        super.render(ctx, mx, my, d);
    }
    @Override public boolean shouldPause() { return false; }
}