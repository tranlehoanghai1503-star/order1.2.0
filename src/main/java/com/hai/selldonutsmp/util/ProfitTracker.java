package com.hai.selldonutsmp.util;

import com.hai.selldonutsmp.modules.ProfitModule;
import meteordevelopment.meteorclient.systems.modules.Modules;

/**
 * Luu tong tien ban duoc va thoi diem bat dau phien.
 * Phien bat dau khi SellAxe hoac AutoSell duoc bat lan dau; tam tat (AutoPay tat/bat, mat ket noi...) khong lam mat so lieu.
 * Chi khi ca hai deu tat qua lau (mac dinh 15 phut) thi lan bat sau se tinh la phien moi.
 */
public final class ProfitTracker {
    private static long start = 0;
    private static long lastActive = 0;
    private static double total = 0;
    private static long graceMillis = 15L * 60L * 1000L;
    private static boolean hudAutoEnabled = false;

    private ProfitTracker() {}

    /** SellAxe va AutoSell goi ham nay moi tick khi dang bat. */
    public static synchronized void tick() {
        long now = System.currentTimeMillis();
        if (start == 0 || now - lastActive > graceMillis) {
            start = now;
            total = 0;
        }
        lastActive = now;

        // Lan dau trong luot choi nay: tu bat module Profit de hien bang (neu ban tat tay thi sau do khong tu bat lai)
        if (!hudAutoEnabled) {
            hudAutoEnabled = true;
            ProfitModule hud = Modules.get().get(ProfitModule.class);
            if (hud != null && !hud.isActive()) hud.toggle();
        }
    }

    public static synchronized void add(double amount) {
        if (amount > 0) total += amount;
    }

    public static synchronized void reset() {
        long now = System.currentTimeMillis();
        total = 0;
        start = now;
        lastActive = now;
    }

    public static synchronized void setGraceMinutes(int minutes) {
        graceMillis = Math.max(1, minutes) * 60L * 1000L;
    }

    /** Hien bang khi it nhat mot module sell vua chay trong 30 giay qua (de AutoPay tat/bat tam thoi khong lam bang nhap nhay). */
    public static synchronized boolean visible() {
        return start != 0 && System.currentTimeMillis() - lastActive <= 30_000L;
    }

    public static synchronized double total() {
        return total;
    }

    public static synchronized long elapsedMillis() {
        return start == 0 ? 0 : System.currentTimeMillis() - start;
    }
}
