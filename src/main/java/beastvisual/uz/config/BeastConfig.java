package beastvisual.uz.config;
import java.util.ArrayList;
import java.util.List;
public class BeastConfig {
    public static boolean customSword = true, itemGlow = true, targetHud = true, hitParticles = true, jumpCircles = true, fullBright = true, showStats = true, armorHud = true, invHud = true;
    public static int wingType = 0;
    public static int killEffect = 0;
    public static float itemScale = 0.85f;
    public static int cosmeticMode = 1, skyTheme = 0;
    public static List<Waypoint> waypoints = new ArrayList<>();
    public static class Waypoint {
        public String name; public int x, y, z;
        public Waypoint(String n, int x, int y, int z) { this.name = n; this.x = x; this.y = y; this.z = z; }
    }
}