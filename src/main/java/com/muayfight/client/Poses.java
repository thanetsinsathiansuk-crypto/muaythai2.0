package com.muayfight.client;

import com.muayfight.Anim;

import java.util.EnumMap;
import java.util.Map;

/** คีย์เฟรมทั้งหมด (องศา) - แก้ท่าได้ที่นี่ */
final class Poses {
    static final int HY = 0, BX = 1, BY = 2, BZ = 3,
            RAX = 4, RAY = 5, RAZ = 6, LAX = 7, LAY = 8, LAZ = 9,
            RLX = 10, RLY = 11, RLZ = 12, LLX = 13, LLY = 14, LLZ = 15,
            YAW = 16, PITCH = 17, ROLL = 18, DOWN = 19, FWD = 20, SIZE = 21;

    private record Key(float t, float[] v) {}

    private static final Map<Anim, Key[]> ANIMS = new EnumMap<>(Anim.class);

    /** ท่าการ์ดมวย แล้วทับด้วยค่าที่ระบุเป็นคู่ (ช่อง, ค่า) */
    private static Key k(float t, float... pairs) {
        float[] v = new float[SIZE];
        v[RAX] = -70; v[RAY] = -30; v[RAZ] = 8;
        v[LAX] = -75; v[LAY] = 30; v[LAZ] = -8;
        v[RLX] = 12; v[RLZ] = 6;
        v[LLX] = -14; v[LLZ] = -6;
        v[DOWN] = 0.02F;
        for (int i = 0; i < pairs.length; i += 2) v[(int) pairs[i]] = pairs[i + 1];
        return new Key(t, v);
    }

    static {
        ANIMS.put(Anim.HOOK_L, new Key[]{
                k(0),
                k(2, LAX, -82, LAY, -75, BY, -35, HY, 10, DOWN, 0.08F, ROLL, -5),
                k(4, LAX, -96, LAY, 8, LAZ, 0, BY, 30, FWD, 0.15F, ROLL, 6, LLX, -24),
                k(6, LAX, -90, LAY, 55, BY, 45, FWD, 0.12F, ROLL, 9),
                k(9)});
        ANIMS.put(Anim.BODY_R, new Key[]{
                k(0),
                k(2, RAX, -45, RAY, 72, BY, 36, DOWN, 0.14F, ROLL, 8),
                k(4, RAX, -66, RAY, -8, RAZ, 0, BY, -34, FWD, 0.15F, DOWN, 0.12F, PITCH, 10, ROLL, -6),
                k(6, RAX, -60, RAY, -52, BY, -46, FWD, 0.1F, DOWN, 0.08F, ROLL, -9),
                k(9)});
        ANIMS.put(Anim.KICK_L, new Key[]{
                k(0),
                k(2, LLX, -45, LLY, -65, LLZ, -25, BY, -20, ROLL, 8, RLX, 0),
                k(5, LLX, -106, LLY, 2, LLZ, 0, BY, 30, ROLL, 24, PITCH, -16, RLX, 0,
                        LAX, 30, LAY, 0, LAZ, -35, RAX, -95, FWD, 0.12F),
                k(7, LLX, -96, LLY, 38, LLZ, 0, BY, 40, ROLL, 20, PITCH, -10, LAX, 20, LAZ, -25),
                k(11)});
        ANIMS.put(Anim.TAIL_R, new Key[]{
                k(0),
                k(3, YAW, 55, BY, 30, HY, 25, DOWN, 0.1F, RAZ, 30, LAZ, -30),
                k(6, YAW, 150, RLX, -10, RLZ, 55, ROLL, -16, PITCH, 8, RAX, -20, RAZ, 75, LAX, -40, LAZ, -60),
                k(9, YAW, 232, RLX, -8, RLZ, 102, ROLL, -30, RAX, -10, RAZ, 90, LAX, -60, LAZ, -40),
                k(11, YAW, 285, RLX, -14, RLZ, 108, ROLL, -32, BY, -20, RAX, 10, RAZ, 70),
                k(13.5F, YAW, 335, RLX, -10, RLZ, 55, ROLL, -14, BY, -15),
                k(16, YAW, 360)});
        ANIMS.put(Anim.JAB, new Key[]{
                k(0),
                k(1, LAX, -55, LAY, 20, BY, -10),
                k(3, LAX, -93, LAY, 6, LAZ, 0, BY, 26, FWD, 0.16F, PITCH, 8, LLX, -24, RLX, 18),
                k(4, LAX, -90, LAY, 8, LAZ, 0, BY, 22, FWD, 0.13F, PITCH, 6),
                k(6)});
        ANIMS.put(Anim.ROUND_R, new Key[]{
                k(0),
                k(3, RLX, -45, RLY, 68, RLZ, 28, BY, 22, ROLL, -10, LLX, 0, LLY, -20),
                k(6, RLX, -108, RLY, -4, RLZ, 0, BY, -30, ROLL, -24, PITCH, -17, LLX, 0, LLY, -40,
                        RAX, 30, RAY, 0, RAZ, 40, LAX, -95, FWD, 0.12F),
                k(8, RLX, -96, RLY, -40, RLZ, 0, BY, -42, ROLL, -19, PITCH, -10, LLY, -40, RAX, 20, RAZ, 28),
                k(12)});
        ANIMS.put(Anim.GAZELLE, new Key[]{
                k(0),
                k(5, LAX, -15, LAY, -60, LAZ, -35, BY, -38, PITCH, -13, FWD, -0.18F, DOWN, 0.14F, RLX, 28, LLX, -30),
                k(9, LAX, -5, LAY, -82, LAZ, -38, BY, -50, PITCH, -18, FWD, -0.24F, DOWN, 0.18F, RLX, 34, LLX, -36),
                k(11, LAX, -102, LAY, 6, LAZ, 0, BY, 45, PITCH, 22, FWD, 0.2F, RLX, 42, LLX, -40),
                k(13, LAX, -96, LAY, 48, LAZ, 0, BY, 55, PITCH, 18, FWD, 0.16F, RLX, 35, LLX, -32),
                k(18)});
    }

    /** Catmull-Rom ทำให้การขยับไหลต่อเนื่อง ไม่หยุดกระตุกตามคีย์เฟรม */
    static float[] sample(Anim anim, float t) {
        Key[] keys = ANIMS.get(anim);
        int n = keys.length;
        t *= keys[n - 1].t / anim.length;
        if (t <= 0) return keys[0].v.clone();
        if (t >= keys[n - 1].t) return keys[n - 1].v.clone();
        int i = 0;
        while (t > keys[i + 1].t) i++;
        float u = (t - keys[i].t) / (keys[i + 1].t - keys[i].t);
        float u2 = u * u, u3 = u2 * u;
        float[] p0 = keys[Math.max(0, i - 1)].v, p1 = keys[i].v;
        float[] p2 = keys[i + 1].v, p3 = keys[Math.min(n - 1, i + 2)].v;
        float[] out = new float[SIZE];
        for (int c = 0; c < SIZE; c++) {
            out[c] = 0.5F * (2 * p1[c] + (p2[c] - p0[c]) * u
                    + (2 * p0[c] - 5 * p1[c] + 4 * p2[c] - p3[c]) * u2
                    + (3 * p1[c] - p0[c] - 3 * p2[c] + p3[c]) * u3);
        }
        return out;
    }
}
