package com.hai.selldonutsmp.modules;

import com.hai.selldonutsmp.SellDonutSMPAddon;
import com.hai.selldonutsmp.util.Money;
import com.hai.selldonutsmp.util.ProfitTracker;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.orbit.EventHandler;

/**
 * Bang profit o tren cung man hinh (chinh giua), 2 dong:
 *   Total earned: tong tien da ban duoc
 *   Profit: tong tien chia cho thoi gian ke tu luc bat SellAxe / AutoSell (mac dinh tinh theo gio)
 */
public class ProfitModule extends Module {
    public enum Unit {
        HOUR("Moi gio ($/h)", 3_600_000.0, "/h"),
        MINUTE("Moi phut ($/min)", 60_000.0, "/min"),
        DAY("Moi ngay ($/day)", 86_400_000.0, "/day");

        private final String title;
        private final double millis;
        private final String suffix;

        Unit(String title, double millis, String suffix) {
            this.title = title;
            this.millis = millis;
            this.suffix = suffix;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private static final Color WHITE = new Color(255, 255, 255);
    private static final Color GREEN = new Color(85, 255, 85);

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Unit> unit = sgGeneral.add(new EnumSetting.Builder<Unit>()
        .name("don-vi-profit")
        .description("Dong Profit tinh theo gio, phut hay ngay (mac dinh: gio).")
        .defaultValue(Unit.HOUR)
        .build()
    );

    private final Setting<Integer> yOffset = sgGeneral.add(new IntSetting.Builder()
        .name("cach-mep-tren")
        .description("Khoang cach tu mep tren man hinh toi dong dau tien.")
        .defaultValue(6)
        .min(0)
        .sliderMax(200)
        .build()
    );

    private final Setting<Double> scale = sgGeneral.add(new DoubleSetting.Builder()
        .name("co-chu")
        .description("Co chu cua bang profit.")
        .defaultValue(1.0)
        .min(0.5)
        .sliderMax(3)
        .build()
    );

    private final Setting<Integer> graceMinutes = sgGeneral.add(new IntSetting.Builder()
        .name("ket-thuc-phien-sau-phut")
        .description("SellAxe va AutoSell deu tat qua so phut nay thi lan bat sau se bat dau phien moi (so lieu tinh lai tu dau).")
        .defaultValue(15)
        .min(1)
        .sliderMax(240)
        .build()
    );

    private final Setting<Boolean> resetNow = sgGeneral.add(new BoolSetting.Builder()
        .name("reset-profit")
        .description("Bat len de xoa so lieu va tinh lai tu bay gio (tu tat sau khi reset).")
        .defaultValue(false)
        .build()
    );

    public ProfitModule() {
        super(SellDonutSMPAddon.CATEGORY, "Profit", "Bang profit o tren cung man hinh: tong tien ban duoc va tien kiem duoc moi gio.");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        ProfitTracker.setGraceMinutes(graceMinutes.get());
        if (resetNow.get()) {
            ProfitTracker.reset();
            resetNow.set(false);
        }
    }

    @EventHandler
    private void onRender(Render2DEvent event) {
        if (mc.player == null || !ProfitTracker.visible()) return;

        double total = ProfitTracker.total();
        // Chia cho thoi gian ke tu luc bat sell (toi thieu 1 phut de con so khong nhay vot luc moi bat)
        double elapsed = Math.max(ProfitTracker.elapsedMillis(), 60_000L);
        double perUnit = total / (elapsed / unit.get().millis);

        double s = 0.45 * scale.get();
        double gap = 12 * scale.get();
        double y = yOffset.get();

        draw("Total earned: " + Money.format(total), event.screenWidth, y, s, WHITE);
        draw("Profit: " + Money.format(perUnit) + unit.get().suffix, event.screenWidth, y + gap, s, GREEN);
    }

    private void draw(String line, int screenWidth, double y, double s, Color color) {
        TextRenderer text = TextRenderer.get();
        text.begin(s, false, true);
        double w = text.getWidth(line);
        text.render(line, screenWidth / 2.0 - w / 2.0, y, color, true);
        text.end();
    }
}
