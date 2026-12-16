package dev.shorned.extras;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** SBO-inspired compact settings hub for Shorned's Extras. */
public final class ExtrasScreen extends Screen {
    private static final int CYAN = 0xFF77C9D8;
    private static final int MUTED = 0xFF9299A5;
    private static final int PANEL = 0xFF111317;
    private static final int BORDER = 0xFF282B31;
    private static final String[] PAGES = {"Overview", "General", "Diana", "Trackers", "Badge", "Overlays"};
    private int page;
    private EditBox search;
    private boolean burrowFinder = true, burrowGuessing = true, trackers = false;
    private boolean mobTracker = false, lootTracker = false, badge = false, badgeNameColor = true;
    private final List<String> labels = new ArrayList<>();

    public ExtrasScreen() { super(Component.literal("Shorned's Extras")); }

    @Override protected void init() {
        clearWidgets(); labels.clear();
        int panelW = Math.min(980, width - 36), panelH = Math.min(620, height - 32);
        int x = (width - panelW) / 2, y = (height - panelH) / 2;
        int side = Math.max(148, Math.min(190, panelW / 5));
        int headerH = 54;
        search = new EditBox(font, x + panelW - 242, y + 13, 200, 26, Component.literal("Search settings"));
        search.setHint(Component.literal("Search settings..."));
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose()).bounds(x + panelW - 34, y + 13, 24, 26).build());
        int navY = y + headerH + 20;
        for (int i = 0; i < PAGES.length; i++) {
            final int dest = i;
            addRenderableWidget(Button.builder(Component.literal((page == i ? "▸  " : "    ") + PAGES[i]), b -> { page = dest; init(); })
                    .bounds(x + 12, navY + i * 34, side - 24, 28).build());
        }
        int cx = x + side + 22, cw = panelW - side - 42, cy = y + headerH + 12;
        addRenderableWidget(Button.builder(Component.literal("← Back"), b -> { page = 0; init(); }).bounds(cx, y + panelH - 42, 82, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x + panelW - 100, y + panelH - 42, 82, 24).build());
        if (page == 0) {
            cardButton(cx, cy, cw, 62, "⚙   Settings", "Browse Diana tools, trackers, badge and overlays", 1);
            cardButton(cx, cy + 72, cw, 62, "☀   Diana", "Burrow finder and burrow guessing helpers", 2);
            cardButton(cx, cy + 144, (cw - 10) / 2, 62, "◉   Trackers", "Optional event and loot counters · off by default", 3);
            cardButton(cx + (cw + 10) / 2, cy + 144, (cw - 10) / 2, 62, "✦   Extras Badge", "Choose the badge look shown by this client", 4);
        } else if (page == 1 || page == 2) {
            toggle(cx, cy + 48, cw, "Burrow Finder", "Highlight nearby Diana burrows when detected", burrowFinder, 0);
            toggle(cx, cy + 106, cw, "Burrow Guessing", "Show a best-effort guess from burrow clues", burrowGuessing, 1);
            label("Controls are client-side helpers. No gameplay automation.");
        } else if (page == 3) {
            toggle(cx, cy + 48, cw, "Enable trackers", "Trackers are optional and start disabled", trackers, 2);
            toggle(cx, cy + 106, cw, "Diana mob counters", "Count event mobs observed during your session", mobTracker, 3);
            toggle(cx, cy + 164, cw, "Loot counters", "Count loot observed in chat during your session", lootTracker, 4);
        } else if (page == 4) {
            toggle(cx, cy + 48, cw, "Show my badge", "Only users with compatible mod support can display it", badge, 5);
            toggle(cx, cy + 106, cw, "Color my name", "Use your selected accent in local badge previews", badgeNameColor, 6);
            label("Shared visibility and live stats need a compatible data-sharing protocol.");
        } else {
            label("Overlay placement and appearance controls will live here.");
        }
    }
    private void label(String value) { labels.add(value); }
    private void cardButton(int x,int y,int w,int h,String title,String subtitle,int dest) {
        addRenderableWidget(Button.builder(Component.literal(title + "  →\n" + subtitle), b -> { page=dest; init(); }).bounds(x,y,w,h).build());
    }
    private void toggle(int x,int y,int w,String name,String desc,boolean enabled,int id) {
        addRenderableWidget(Button.builder(Component.literal(name + "   [" + (enabled ? "ON" : "OFF") + "]"), b -> {
            switch(id){case 0 -> burrowFinder=!burrowFinder; case 1 -> burrowGuessing=!burrowGuessing; case 2 -> trackers=!trackers; case 3 -> mobTracker=!mobTracker; case 4 -> lootTracker=!lootTracker; case 5 -> badge=!badge; case 6 -> badgeNameColor=!badgeNameColor;}
            init();
        }).bounds(x,y,w,26).build());
        labels.add("  " + desc);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float delta) {
        int pw=Math.min(980,width-36), ph=Math.min(620,height-32), x=(width-pw)/2,y=(height-ph)/2, side=Math.max(148,Math.min(190,pw/5));
        g.fill(0,0,width,height,0xC9000000); g.fill(x,y,x+pw,y+ph,PANEL); g.fill(x,y,x+pw,y+54,0xFF191E27);
        g.fill(x,y+53,x+pw,y+55,CYAN); g.fill(x+side,y+54,x+side+1,y+ph-1,BORDER);
        super.extractRenderState(g,mouseX,mouseY,delta);
        Component eyebrow=Component.literal("HYPIXEL SKYBLOCK  ·  DIANA  ·  MODULAR EXTRAS");
        g.text(font,eyebrow,x+20,y+8,CYAN,true); g.text(font,title,x+20,y+23,0xFFF0F2F5,true);
        Component heading=Component.literal(PAGES[page]); g.text(font,heading,x+side+22,y+72,0xFFF0F2F5,true);
        int rowY=y+54+12; for(int i=0;i<PAGES.length;i++){
            int top=rowY+i*34; if(i==page) g.fill(x+8,top,x+side-8,top+28,0xFF202D40);
        }
        int textY=y+54+80; for(String s:labels){ g.text(font,Component.literal(s),x+side+28,textY,MUTED,true); textY+=58; }
        g.fill(x+side+16,y+ph-56,x+pw-16,y+ph-55,BORDER);
        g.text(font,Component.literal("SHORNED'S EXTRAS  ·  FABRIC 26.2"),x+side+22,y+ph-28,MUTED,true);
    }
    @Override public void onClose(){ minecraft.gui.setScreen(null); }
    @Override public boolean isPauseScreen(){ return false; }
}
