package beastvisual.uz.gui;
import beastvisual.uz.config.BeastConfig;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
public class BeastMenuScreen extends Screen {
    private static final Identifier BG = Identifier.of("beast-visual", "menu_bg.png");
    public BeastMenuScreen() { super(Text.literal("Beast Visual")); }
    @Override protected void init() {
        int cx = width / 2, sy = height / 2 - 70, c1 = cx - 165, c2 = cx + 5;
        addDrawableChild(ButtonWidget.builder(Text.literal("Qilich Anim: " + st(BeastConfig.customSword)), b -> { BeastConfig.customSword = !BeastConfig.customSword; b.setMessage(Text.literal("Qilich Anim: " + st(BeastConfig.customSword))); }).dimensions(c1, sy, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Tovlanish: " + st(BeastConfig.itemGlow)), b -> { BeastConfig.itemGlow = !BeastConfig.itemGlow; b.setMessage(Text.literal("Tovlanish: " + st(BeastConfig.itemGlow))); }).dimensions(c1, sy + 25, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cosmetic: " + cos()), b -> { BeastConfig.cosmeticMode = (BeastConfig.cosmeticMode + 1) % 5; b.setMessage(Text.literal("Cosmetic: " + cos())); }).dimensions(c1, sy + 50, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Target HUD: " + st(BeastConfig.targetHud)), b -> { BeastConfig.targetHud = !BeastConfig.targetHud; b.setMessage(Text.literal("Target HUD: " + st(BeastConfig.targetHud))); }).dimensions(c2, sy, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Particles/Jump: " + st(BeastConfig.hitParticles)), b -> { BeastConfig.hitParticles = !BeastConfig.hitParticles; BeastConfig.jumpCircles = BeastConfig.hitParticles; b.setMessage(Text.literal("Particles/Jump: " + st(BeastConfig.hitParticles))); }).dimensions(c2, sy + 25, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("FullBright: " + st(BeastConfig.fullBright)), b -> { BeastConfig.fullBright = !BeastConfig.fullBright; b.setMessage(Text.literal("FullBright: " + st(BeastConfig.fullBright))); }).dimensions(c2, sy + 50, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("FPS & Ping: " + st(BeastConfig.showStats)), b -> { BeastConfig.showStats = !BeastConfig.showStats; b.setMessage(Text.literal("FPS & Ping: " + st(BeastConfig.showStats))); }).dimensions(c1, sy + 75, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Shader: " + sky()), b -> { BeastConfig.skyTheme = (BeastConfig.skyTheme + 1) % 3; b.setMessage(Text.literal("Shader: " + sky())); }).dimensions(c2, sy + 75, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Yopish"), b -> close()).dimensions(cx - 60, sy + 108, 120, 22).build());
    }
    private String st(boolean v) { return v ? "§aYONIQ" : "§cOCHIQ"; }
    private String cos() { return switch(BeastConfig.cosmeticMode) { case 1 -> "§cDemon Qanot"; case 2 -> "§eUchar Pet"; case 3 -> "§bChinaHat"; case 4 -> "§6Toj"; default -> "§7Yoq"; }; }
    private String sky() { return switch(BeastConfig.skyTheme) { case 1 -> "§cQizil"; case 2 -> "§dBinafsha"; default -> "§fOddiy"; }; }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        int cx = width / 2, cy = height / 2;
        ctx.fill(cx - 180, cy - 105, cx + 180, cy + 75, 0xE6140404);
        ctx.fill(cx - 180, cy - 105, cx + 180, cy - 103, 0xFFFF2222);
        ctx.fill(cx - 180, cy + 73, cx + 180, cy + 75, 0xFFFF2222);
        if (client != null && client.getResourceManager().getResource(BG).isPresent()) {
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, BG, cx - 175, cy - 100, 0f, 0f, 350, 170, 350, 170);
            ctx.fill(cx - 175, cy - 100, cx + 175, cy + 70, 0x65000000);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "§c§lBEAST VISUAL §f- Menu", cx, cy - 95, -1);
        super.render(ctx, mx, my, d);
    }
    @Override public boolean shouldPause() { return false; }
}