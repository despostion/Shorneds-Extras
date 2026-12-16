package dev.shorned.extras;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Minimal landing screen; feature controls will be added as modules are implemented. */
public final class ExtrasScreen extends Screen {
    public ExtrasScreen() { super(Component.literal("Shorned's Extras")); }
    @Override protected void init() {
        int left = (this.width - 220) / 2;
        int top = this.height / 2 - 12;
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
            Component.literal("Diana: Burrow Finder — planned"), button -> {})
            .bounds(left, top, 220, 20).build());
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
            Component.literal("Trackers: Off (opt-in)"), button -> {})
            .bounds(left, top + 26, 220, 20).build());
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
            Component.literal("Done"), button -> this.onClose())
            .bounds(left, top + 54, 220, 20).build());
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 48, 0x55D5E8);
        graphics.drawCenteredString(this.font, Component.literal("Diana tools and modular extras"), this.width / 2, this.height / 2 - 32, 0xAAAAAA);
    }
}
