package beastvisual.uz.gui;
import beastvisual.uz.config.BeastConfig;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WingMenuScreen extends Screen {
    private static final String[] NOMLAR = {"Ajdar", "Olov", "Muz", "Zumrad", "Farishta", "Qarg'a", "Oltin", "Pushti"};

    public WingMenuScreen() { super(Text.literal("Qanotlar")); }

    private static Path fayl() { return FabricLoader.getInstance().getConfigDir().resolve("beast-wings.txt"); }

    public static void load() {
        try {
            int n = Integer.parseInt(Files.readString(fayl()).trim());
            if (n >= 0 && n < NOMLAR.length) BeastConfig.wingType = n;
        } catch (Exception ignored) {}
    }

    private void tugma(String nom, int x, int y, Runnable ish) {
        addDrawableChild(ButtonWidget.builder(Text.literal(nom), b -> ish.run()).dimensions(x, y, 140, 20).build());
    }

    @Override protected void init() {
        for (int i = 0; i < NOMLAR.length; i++) {
            final int n = i;
            tugma(NOMLAR[i], width / 2 - 145 + (i % 2) * 150, 30 + (i / 2) * 24, () -> {
                BeastConfig.wingType = n;
                BeastConfig.cosmeticMode = 1;
                try { Files.writeString(fayl(), String.valueOf(n)); } catch (Exception ignored) {}
                close();
            });
        }
        killTugma();
        tugma("Effektni sinash", width / 2 - 70, 178, () -> {
            var pl = client.player;
            var v = pl.getRotationVector();
            int t = BeastConfig.killEffect >= 6 ? BeastConfig.killEffect : 6;
            beastvisual.uz.cosmetics.Effects.start(t, pl.getX() + v.x * 5, pl.getY(), pl.getZ() + v.z * 5);
            close();
        });
        tugma("Qanotsiz", width / 2 - 145, 130, () -> { BeastConfig.cosmeticMode = 0; close(); });
        tugma("Shader oynasi", width / 2 + 5, 130, () -> client.setScreen(new ShaderMenuScreen(this)));
    }

    private static final String[] KILL = {"Har xil", "Olov", "Ruh", "Yulduz", "Yurak", "O'chiq", "Ajdar", "Qora tuynuk", "Kristall qafas"};

    private void killTugma() {
        tugma("Kill effekt: " + KILL[BeastConfig.killEffect], width / 2 - 70, 154, () -> {
            BeastConfig.killEffect = (BeastConfig.killEffect + 1) % KILL.length;
            clearAndInit();
        });
    }

    @Override public boolean shouldPause() { return false; }
}
