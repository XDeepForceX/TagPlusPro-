package com.tagplus.gui;

import com.tagplus.config.TagPlusConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Press 'H' settings popup for TagPlus HD (Minecraft 1.21.11).
 */
public class TagPlusScreen extends Screen {
    private final TagPlusConfig cfg = TagPlusConfig.get();

    public TagPlusScreen() {
        super(Text.translatable("screen.tagplus.title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 78;
        int btnW = 230;
        int btnH = 20;
        int gap = 25;

        this.addDrawableChild(ButtonWidget.builder(labelBool("HD Nametag Plate", cfg.hdNametagEnabled), btn -> {
            cfg.hdNametagEnabled = !cfg.hdNametagEnabled;
            btn.setMessage(labelBool("HD Nametag Plate", cfg.hdNametagEnabled));
            cfg.save();
        }).dimensions(cx - btnW / 2, y, btnW, btnH).build());

        y += gap;
        this.addDrawableChild(ButtonWidget.builder(labelBool("Health & Ping Icons", cfg.showHealthAndPing), btn -> {
            cfg.showHealthAndPing = !cfg.showHealthAndPing;
            btn.setMessage(labelBool("Health & Ping Icons", cfg.showHealthAndPing));
            cfg.save();
        }).dimensions(cx - btnW / 2, y, btnW, btnH).build());

        y += gap;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Nametag 3D Effect: " + cfg.nametagEffect.getDisplayName()), btn -> {
            cfg.nametagEffect = cfg.nametagEffect.next();
            btn.setMessage(Text.literal("Nametag 3D Effect: " + cfg.nametagEffect.getDisplayName()));
            cfg.save();
        }).dimensions(cx - btnW / 2, y, btnW, btnH).build());

        y += gap;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("3D Shoulder Pet: " + cfg.shoulderPet.getDisplayName()), btn -> {
            cfg.shoulderPet = cfg.shoulderPet.next();
            btn.setMessage(Text.literal("3D Shoulder Pet: " + cfg.shoulderPet.getDisplayName()));
            cfg.save();
        }).dimensions(cx - btnW / 2, y, btnW, btnH).build());

        y += gap;
        this.addDrawableChild(ButtonWidget.builder(labelBool("10-Stage Armor Cracks", cfg.armorCracksEnabled), btn -> {
            cfg.armorCracksEnabled = !cfg.armorCracksEnabled;
            btn.setMessage(labelBool("10-Stage Armor Cracks", cfg.armorCracksEnabled));
            cfg.save();
        }).dimensions(cx - btnW / 2, y, btnW, btnH).build());

        y += gap;
        this.addDrawableChild(ButtonWidget.builder(labelBool("Bilinear + Mipmap Filter", cfg.linearMipmapFiltering), btn -> {
            cfg.linearMipmapFiltering = !cfg.linearMipmapFiltering;
            btn.setMessage(labelBool("Bilinear + Mipmap Filter", cfg.linearMipmapFiltering));
            cfg.save();
        }).dimensions(cx - btnW / 2, y, btnW, btnH).build());

        y += gap + 6;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> this.close())
                .dimensions(cx - 70, y, 140, btnH).build());
    }

    private static Text labelBool(String name, boolean value) {
        return Text.literal(name + ": " + (value ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 102, 0xFF9EE0FF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
