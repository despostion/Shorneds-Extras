package dev.shorned.extras;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Custom-drawn, searchable module browser inspired by Vibe Addons and SBO. */
public final class ExtrasScreen extends Screen {
    private static final int CYAN=0xFF75C9D8, MUTED=0xFF929AA6, BORDER=0xFF292D35, CARD=0xFF171A20;
    private static final String[] PAGES={"Overview","General","Diana","Trackers","Badge","Overlays"};
    private int page; private EditBox search;
    private boolean burrowFinder=true, burrowGuessing=true, trackers=false, mobTracker=false, lootTracker=false, badge=false, badgeNameColor=true;
    public ExtrasScreen(){super(Component.literal("Shorned's Extras"));}
    @Override protected void init(){ clearWidgets(); int w=Math.min(1040,width-40), x=(width-w)/2, side=176; search=new EditBox(font,x+w-260,20,210,24,Component.literal("Search")); search.setHint(Component.literal("Search modules...")); addRenderableWidget(search); }
    private int x(){return (width-Math.min(1040,width-40))/2;} private int w(){return Math.min(1040,width-40);} private int y(){return Math.max(18,(height-Math.min(680,height-36))/2);} private int h(){return Math.min(680,height-36);} private int side(){return 176;}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        int x=x(),y=y(),w=w(),h=h(),s=side(); g.fill(0,0,width,height,0xC9000000); g.fill(x,y,x+w,y+h,0xFF101216); g.fill(x,y,x+w,y+70,0xFF1B212B); g.fill(x,y+68,x+w,y+70,CYAN); g.fill(x+s,y+70,x+s+1,y+h-1,BORDER);
        g.fill(x+18,y+15,x+52,y+49,0xFF20384A); g.text(font,Component.literal("SE"),x+26,y+26,CYAN,true); g.text(font,Component.literal("HYPIXEL SKYBLOCK  ·  DIANA  ·  MODULAR EXTRAS"),x+64,y+13,CYAN,true); g.text(font,title,x+64,y+31,0xFFF3F5F8,true); g.text(font,Component.literal("FABRIC 26.2"),x+64,y+49,MUTED,true);
        g.text(font,Component.literal("×"),x+w-26,y+18,0xFFDDE2E9,true);
        for(int i=0;i<PAGES.length;i++){int ny=y+88+i*38; if(i==page)g.fill(x+10,ny,x+s-10,ny+30,0xFF203143); g.text(font,Component.literal((i==page?"▸  ":"    ")+PAGES[i]),x+20,ny+10,i==page?CYAN:0xFFD1D5DC,true);}
        int cx=x+s+24,cw=w-s-48,top=y+92; String heading=PAGES[page]; g.text(font,Component.literal(heading),cx,top,0xFFF1F3F5,true); g.text(font,Component.literal(page==0?"Your Diana tools and optional extras":"Click a feature card to toggle it"),cx,top+17,MUTED,true);
        String q=search.getValue().toLowerCase();
        if(page==0){card(g,cx,top+44,cw,70,"Diana tools","Burrow finder and burrow guessing",burrowFinder||burrowGuessing,"DIANA");card(g,cx,top+126,(cw-12)/2,70,"Trackers","Optional counters · disabled by default",trackers,"OPTIONAL");card(g,cx+(cw+12)/2,top+126,(cw-12)/2,70,"Extras Badge","Personal badge preview and colors",badge,"PROFILE");}
        else if(page==1||page==2){toggle(g,cx,top+44,cw,"Burrow Finder","Highlight nearby Diana burrows when recognized",burrowFinder,"Diana");toggle(g,cx,top+104,cw,"Burrow Guessing","Estimate the next burrow from observed clues",burrowGuessing,"Diana");}
        else if(page==3){toggle(g,cx,top+44,cw,"Enable trackers","Session event and loot counters",trackers,"Trackers");toggle(g,cx,top+104,cw,"Diana mob counters","Count mobs seen during this session",mobTracker,"Tracker");toggle(g,cx,top+164,cw,"Loot counters","Count drops observed in chat",lootTracker,"Tracker");}
        else if(page==4){toggle(g,cx,top+44,cw,"Show my badge","Local preview; shared display needs a compatible protocol",badge,"Badge");toggle(g,cx,top+104,cw,"Color my name","Apply accent color to badge preview",badgeNameColor,"Style");}
        else card(g,cx,top+44,cw,66,"Overlay editor","Move and style overlays · coming soon",false,"PLANNED");
        g.fill(x+s+18,y+h-45,x+w-18,y+h-44,BORDER); g.text(font,Component.literal("Shorned's Extras"),cx,y+h-30,MUTED,true); g.text(font,Component.literal("ESC  CLOSE"),x+w-88,y+h-30,MUTED,true);
        super.extractRenderState(g,mx,my,dt);
    }
    private void card(GuiGraphicsExtractor g,int x,int y,int w,int h,String title,String desc,boolean on,String tag){g.fill(x,y,x+w,y+h,CARD);g.fill(x,y,x+w,y+1,BORDER);g.fill(x,y,x+3,y+h,on?CYAN:BORDER);g.text(font,Component.literal(title),x+16,y+14,0xFFF0F2F4,true);g.text(font,Component.literal(desc),x+16,y+34,MUTED,true);g.text(font,Component.literal(tag),x+w-68,y+14,CYAN,true);g.text(font,Component.literal(on?"ON":"OFF"),x+w-43,y+h-17,on?0xFF79D59B:MUTED,true);}
    private void toggle(GuiGraphicsExtractor g,int x,int y,int w,String a,String b,boolean on,String tag){card(g,x,y,w,48,a,b,on,tag);g.fill(x+w-48,y+17,x+w-17,y+32,on?0xFF287A62:0xFF393D45);g.fill(on?x+w-31:x+w-46,y+19,on?x+w-21:x+w-36,y+30,0xFFF3F5F6);}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean dbl){double mx=e.x(),my=e.y();int x=x(),y=y(),w=w(),h=h(),s=side();if(mx>x+w-40&&my<y+65){onClose();return true;} if(mx>=search.getX()&&mx<=search.getX()+search.getWidth()&&my>=search.getY()&&my<=search.getY()+search.getHeight())return super.mouseClicked(e,dbl);for(int i=0;i<PAGES.length;i++){int ny=y+88+i*38;if(mx>=x+10&&mx<=x+s-10&&my>=ny&&my<=ny+30){page=i;return true;}}int cx=x+s+24,cw=w-s-48,top=y+92;if(page==0){if(hit(mx,my,cx,top+44,cw,70)){page=2;return true;}if(hit(mx,my,cx,top+126,(cw-12)/2,70)){page=3;return true;}if(hit(mx,my,cx+(cw+12)/2,top+126,(cw-12)/2,70)){page=4;return true;}}else if(page==1||page==2){if(hit(mx,my,cx,top+44,cw,48))burrowFinder=!burrowFinder;else if(hit(mx,my,cx,top+104,cw,48))burrowGuessing=!burrowGuessing;else return super.mouseClicked(e,dbl);}else if(page==3){if(hit(mx,my,cx,top+44,cw,48))trackers=!trackers;else if(hit(mx,my,cx,top+104,cw,48))mobTracker=!mobTracker;else if(hit(mx,my,cx,top+164,cw,48))lootTracker=!lootTracker;else return super.mouseClicked(e,dbl);}else if(page==4){if(hit(mx,my,cx,top+44,cw,48))badge=!badge;else if(hit(mx,my,cx,top+104,cw,48))badgeNameColor=!badgeNameColor;else return super.mouseClicked(e,dbl);}return true;}
    private boolean hit(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<=x+w&&my>=y&&my<=y+h;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}@Override public boolean isPauseScreen(){return false;}
}
