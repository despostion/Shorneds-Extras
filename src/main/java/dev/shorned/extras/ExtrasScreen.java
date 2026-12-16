package dev.shorned.extras;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Searchable feature browser with compact category navigation and cream/night styling. */
public final class ExtrasScreen extends Screen {
    private static final int ACCENT=0xFFC7D66A, MUTED=0xFF9B9A96, PANEL=0xFF171819, CARD=0xFF202122, EDGE=0xFF343433;
    private static final String[] PAGES={"Home","General","Diana","Visuals","HUD","Utilities","Trackers","Badge"};
    private int page; private EditBox search;
    private boolean burrows=true, guess=true, trackers=false, mobCount=false, lootCount=false, badge=false, nameTint=true;
    public ExtrasScreen(){super(Component.literal("Shorned's Extras"));}
    @Override protected void init(){clearWidgets();int x=x(),w=w();search=new EditBox(font,x+w-260,y()+18,205,24,Component.literal("Search"));search.setHint(Component.literal("Search features..."));addRenderableWidget(search);}
    private int x(){return (width-Math.min(1040,width-32))/2;} private int y(){return Math.max(16,(height-Math.min(660,height-32))/2);} private int w(){return Math.min(1040,width-32);} private int h(){return Math.min(660,height-32);} private int side(){return 164;}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){int x=x(),y=y(),w=w(),h=h(),s=side();g.fill(0,0,width,height,0xB9000000);g.fill(x,y,x+w,y+h,PANEL);g.fill(x,y,x+w,y+72,0xFF202120);g.fill(x,y+70,x+w,y+72,ACCENT);g.fill(x+s,y+72,x+s+1,y+h-1,EDGE);g.fill(x+18,y+18,x+54,y+54,0xFF343A28);g.text(font,Component.literal("SE"),x+25,y+31,ACCENT,true);g.text(font,Component.literal("A MODULAR MINECRAFT TOOLKIT"),x+66,y+19,ACCENT,true);g.text(font,title,x+66,y+37,0xFFF1EEE5,true);g.text(font,Component.literal("FABRIC 26.2"),x+66,y+54,MUTED,true);g.text(font,Component.literal("×"),x+w-24,y+24,0xFFEAE7DF,true);
        for(int i=0;i<PAGES.length;i++){int ny=y+91+i*35;if(page==i)g.fill(x+9,ny,x+s-10,ny+27,0xFF34372B);g.text(font,Component.literal((page==i?"›  ":"   ")+PAGES[i]),x+20,ny+9,page==i?ACCENT:0xFFD5D2CA,true);}
        int cx=x+s+22,cw=w-s-44,top=y+92;g.text(font,Component.literal(PAGES[page]),cx,top,0xFFF1EEE5,true);g.text(font,Component.literal("Independent extras, organized by category"),cx,top+17,MUTED,true);
        String q=search.getValue().toLowerCase().trim();int cy=top+44;
        if(page==0){tile(g,cx,cy,cw,"Quick settings","Search all features and tune your setup",false,"SETTINGS");cy+=78;tile(g,cx,cy,(cw-10)/2,"Diana","Burrow helper features",burrows||guess,"2 FEATURES");tile(g,cx+(cw+10)/2,cy,(cw-10)/2,"Trackers","Optional counters · off by default",trackers,"OPTIONAL");cy+=78;tile(g,cx,cy,cw,"Utilities & visuals","Small quality of life tools for your game",false,"MORE CATEGORIES");}
        else if(page==1||page==2){if(match(q,"burrow finder diana waypoint"))toggle(g,cx,cy,cw,"Burrow Finder","Highlight recognized burrow clues",burrows,"DIANA",0);if(match(q,"guess burrow diana"))toggle(g,cx,cy+59,cw,"Burrow Guessing","Estimate likely next burrow from clues",guess,"DIANA",1);}
        else if(page==6){if(match(q,"tracker counters"))toggle(g,cx,cy,cw,"Enable Trackers","Trackers are optional and disabled by default",trackers,"OPTIONAL",2);if(match(q,"mob count tracker"))toggle(g,cx,cy+59,cw,"Mob Counters","Count event mobs seen this session",mobCount,"TRACKER",3);if(match(q,"loot count tracker"))toggle(g,cx,cy+118,cw,"Loot Counters","Count drops observed in chat",lootCount,"TRACKER",4);}
        else if(page==7){toggle(g,cx,cy,cw,"Show My Badge","Local preview; shared display needs a compatible protocol",badge,"PROFILE",5);toggle(g,cx,cy+59,cw,"Color My Name","Use accent color in badge preview",nameTint,"STYLE",6);}
        else {tile(g,cx,cy,cw,PAGES[page]+" tools","Feature slots ready for future extras",false,"COMING SOON");}
        g.fill(x+s+16,y+h-48,x+w-16,y+h-47,EDGE);g.text(font,Component.literal("SHORNED'S EXTRAS"),cx,y+h-31,MUTED,true);g.text(font,Component.literal("ESC · CLOSE"),x+w-86,y+h-31,MUTED,true);super.extractRenderState(g,mx,my,dt);}
    private boolean match(String q,String s){return q.isEmpty()||s.contains(q);}
    private void tile(GuiGraphicsExtractor g,int x,int y,int w,String title,String desc,boolean active,String tag){g.fill(x,y,x+w,y+66,CARD);g.fill(x,y,x+w,y+1,EDGE);g.fill(x,y,x+3,y+66,active?ACCENT:EDGE);g.text(font,Component.literal(title),x+15,y+14,0xFFF1EEE5,true);g.text(font,Component.literal(desc),x+15,y+35,MUTED,true);g.text(font,Component.literal(tag),x+w-90,y+15,ACCENT,true);}
    private void toggle(GuiGraphicsExtractor g,int x,int y,int w,String title,String desc,boolean on,String tag,int id){tile(g,x,y,w,title,desc,on,tag);g.fill(x+w-45,y+24,x+w-17,y+39,on?0xFF596526:0xFF41413C);g.fill(on?x+w-30:x+w-43,y+26,on?x+w-20:x+w-33,y+37,0xFFF2EFE6);}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean dbl){double mx=e.x(),my=e.y();int x=x(),y=y(),w=w(),h=h(),s=side();if(mx>x+w-38&&my<y+72){onClose();return true;}if(hit(mx,my,search.getX(),search.getY(),search.getWidth(),search.getHeight()))return super.mouseClicked(e,dbl);for(int i=0;i<PAGES.length;i++){int ny=y+91+i*35;if(hit(mx,my,x+9,ny,s-19,27)){page=i;return true;}}int cx=x+s+22,cw=w-s-44,cy=y+92+44;if(page==0){if(hit(mx,my,cx,cy+78,(cw-10)/2,66)){page=2;return true;}if(hit(mx,my,cx+(cw+10)/2,cy+78,(cw-10)/2,66)){page=6;return true;}if(hit(mx,my,cx,cy+156,cw,66)){page=5;return true;}}else if(page==1||page==2){if(hit(mx,my,cx,cy,cw,55))burrows=!burrows;else if(hit(mx,my,cx,cy+59,cw,55))guess=!guess;else return super.mouseClicked(e,dbl);}else if(page==6){if(hit(mx,my,cx,cy,cw,55))trackers=!trackers;else if(hit(mx,my,cx,cy+59,cw,55))mobCount=!mobCount;else if(hit(mx,my,cx,cy+118,cw,55))lootCount=!lootCount;else return super.mouseClicked(e,dbl);}else if(page==7){if(hit(mx,my,cx,cy,cw,55))badge=!badge;else if(hit(mx,my,cx,cy+59,cw,55))nameTint=!nameTint;else return super.mouseClicked(e,dbl);}else return super.mouseClicked(e,dbl);return true;}
    private boolean hit(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<=x+w&&my>=y&&my<=y+h;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}@Override public boolean isPauseScreen(){return false;}
}
