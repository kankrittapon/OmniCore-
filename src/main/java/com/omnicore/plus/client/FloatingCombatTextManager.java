package com.omnicore.plus.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@OnlyIn(Dist.CLIENT)
public class FloatingCombatTextManager {

    public static class CombatIndicator {
        public double x, y, z;
        public final String text;
        public final int color;
        public final float scale;
        public int age = 0;
        public final int maxAge = 25; // แสดงผล 1.25 วินาที (25 ticks)

        public CombatIndicator(double x, double y, double z, String text, int color, float scale) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.text = text;
            this.color = color;
            this.scale = scale;
        }

        public float getAlpha() {
            if (age < 5) return age / 5.0f; // Fade in
            if (age > maxAge - 8) {
                return (maxAge - age) / 8.0f; // Fade out
            }
            return 1.0f;
        }
    }

    public static final List<CombatIndicator> ACTIVE_INDICATORS = new CopyOnWriteArrayList<>();

    public static void spawnIndicator(double x, double y, double z, String text, int color, float scale) {
        // เพิ่มการกระจายตำแหน่งเล็กน้อย ไม่ให้ตัวหนังสือซ้อนทับกันเป๊ะๆ
        double offsetX = (Math.random() - 0.5) * 0.4;
        double offsetY = (Math.random() * 0.2);
        double offsetZ = (Math.random() - 0.5) * 0.4;
        ACTIVE_INDICATORS.add(new CombatIndicator(x + offsetX, y + offsetY, z + offsetZ, text, color, scale));
    }

    public static void clientTick() {
        Iterator<CombatIndicator> it = ACTIVE_INDICATORS.iterator();
        while (it.hasNext()) {
            CombatIndicator ind = it.next();
            ind.age++;
            // ลอยขึ้นข้างบนอย่างนุ่มนวล
            ind.y += 0.025;
            if (ind.age >= ind.maxAge) {
                ACTIVE_INDICATORS.remove(ind);
            }
        }
    }
}
