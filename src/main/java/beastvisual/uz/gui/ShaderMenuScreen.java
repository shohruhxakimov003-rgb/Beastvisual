package beastvisual.uz.gui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ShaderMenuScreen extends Screen {
    private final Screen orqa;

    public ShaderMenuScreen(Screen orqa) { super(Text.literal("Shader")); this.orqa = orqa; }

    private void tugma(String nom, int y, Runnable ish) {
        addDrawableChild(ButtonWidget.builder(Text.literal(nom), b -> ish.run()).dimensions(width / 2 - 100, y, 200, 20).build());
    }

    @Override protected void init() {
        tugma("Shader tanlash va sozlash (Iris kerak)", 50, () -> {
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object iris = api.getMethod("getInstance").invoke(null);
                client.setScreen((Screen) api.getMethod("openMainIrisScreenObj", Object.class).invoke(iris, this));
            } catch (Exception e) { e.printStackTrace(); }
        });
        tugma("Orqaga", 76, () -> client.setScreen(orqa));
    }
}
