package dev.shorned.extras;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Minimal landing screen; feature controls will be added as modules are implemented. */
public final class ExtrasScreen extends Screen {
    public ExtrasScreen() { super(Component.literal("Shorned's Extras")); }

    @Override
    protected void init() {
        int left = (width - 240) / 2;
        int top = height / 2 - 12;
        addRenderableWidget(Button.builder(Component.literal("Diana: Burrow Finder — planned"), button -> {})
                .bounds(left, top, 240, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Trackers: Off (opt-in)"), button -> {})
                .bounds(left, top + 26, 240, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left, top + 54, 240, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xF0141B22);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.text(font, title, (width - font.width(title)) / 2, height / 2 - 48, 0xFF55D5E8, true);
        Component subtitle = Component.literal("Diana tools and modular extras");
        graphics.text(font, subtitle, (width - font.width(subtitle)) / 2, height / 2 - 32, 0xFFAAAAAA, true);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(null); }

    @Override
    public boolean isPauseScreen() { return false; }
}
