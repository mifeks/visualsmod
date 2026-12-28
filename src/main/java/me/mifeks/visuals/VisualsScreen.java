package me.mifeks.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Меню визуалов: открывается клавишей (правый Shift) или из списка настроек управления. */
public class VisualsScreen extends Screen {
    private static final int ACCENT = 0x66E0FF;
    private static final int CARD_BG = 0xD0101826;
    private static final int CARD_BORDER = 0xFF2C4A6E;

    private int cardX;
    private int cardY;
    private int cardW = 400;
    private int cardH = 200;

    public VisualsScreen() {
        super(Text.literal("MifeksPRO Visuals"));
    }

    @Override
    protected void init() {
        VisualsConfig cfg = VisualsClient.CONFIG;
        cardW = Math.min(400, this.width - 20);
        cardH = 200;
        cardX = (this.width - cardW) / 2;
        cardY = Math.max(10, (this.height - cardH) / 2);

        int pad = 12;
        int gap = 8;
        int bw = (cardW - pad * 2 - gap) / 2;
        int bh = 20;
        int x1 = cardX + pad;
        int x2 = x1 + bw + gap;
        int y = cardY + 52;

        addDrawableChild(ButtonWidget.builder(label("Яркость", cfg.fullbright), b -> {
            cfg.fullbright = !cfg.fullbright;
            cfg.save();
            this.clearAndInit();
        }).dimensions(x1, y, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(label("Приближение", cfg.zoom), b -> {
            cfg.zoom = !cfg.zoom;
            cfg.save();
            this.clearAndInit();
        }).dimensions(x2, y, bw, bh).build());

        y += 26;
        addDrawableChild(ButtonWidget.builder(label("Скрыть HUD", cfg.hideHud), b -> {
            cfg.hideHud = !cfg.hideHud;
            cfg.save();
            this.clearAndInit();
        }).dimensions(x1, y, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(label("Автоспринт", cfg.autoSprint), b -> {
            cfg.autoSprint = !cfg.autoSprint;
            cfg.save();
            this.clearAndInit();
        }).dimensions(x2, y, bw, bh).build());

        y += 26;
        addDrawableChild(ButtonWidget.builder(Text.literal("Зум −5°"), b -> {
            cfg.zoomFov = Math.max(15, cfg.zoomFov - 5);
            cfg.save();
            this.clearAndInit();
        }).dimensions(x1, y, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Зум +5°"), b -> {
            cfg.zoomFov = Math.min(70, cfg.zoomFov + 5);
            cfg.save();
            this.clearAndInit();
        }).dimensions(x2, y, bw, bh).build());

        y += 40;
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(cardX + pad, y, cardW - pad * 2, bh).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    protected boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderBackground(context, mouseX, mouseY, deltaTicks);

        int r = cardX + cardW;
        int b = cardY + cardH;
        context.fill(cardX, cardY, r, b, CARD_BG);
        context.fill(cardX, cardY, r, cardY + 1, CARD_BORDER);
        context.fill(cardX, b - 1, r, b, CARD_BORDER);
        context.fill(cardX, cardY, cardX + 1, b, CARD_BORDER);
        context.fill(r - 1, cardY, r, b, CARD_BORDER);
        context.fill(cardX, cardY, cardX + 3, b, (0xFF << 24) | ACCENT);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, cardY + 14, ACCENT);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Меню визуалов • правый Shift"), this.width / 2, cardY + 30, 0x9FB6D0);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Сила зума: " + VisualsClient.CONFIG.zoomFov + "°"),
                this.width / 2, cardY + 132, 0xE6F2FF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("MifeksPRO Visuals 1.0.0"), this.width / 2, cardY + 184, 0x5E7A99);

        super.render(context, mouseX, mouseY, deltaTicks);
    }
}
