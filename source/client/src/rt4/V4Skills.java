package rt4;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import plugin.api.API;

/** Client-only session statistics and navigation for native interfaces 320 and 499. */
public final class V4Skills {
    private V4Skills() {}
    static void readLocalRules(boolean paired){
        Guide.rulesKnown=paired && Guide.matchRules(java.nio.file.Path.of("data","configs","item_configs.json"));
    }
    static final String[] NAMES = {
        "Attack", "Defence", "Strength", "Hitpoints", "Ranged", "Prayer", "Magic",
        "Cooking", "Woodcutting", "Fletching", "Fishing", "Firemaking", "Crafting",
        "Smithing", "Mining", "Herblore", "Agility", "Thieving", "Slayer", "Farming",
        "Runecrafting", "Hunter", "Construction", "Summoning"
    };
    // The widget and guide orders are both different from the stat packet order.
    static final int[] SKILLS_TAB = {0,2,1,4,5,6,20,22,3,16,15,17,12,9,18,21,14,13,10,7,11,8,19,23};
    static final int[] GUIDE = {-1,0,2,4,6,1,3,5,16,15,17,12,20,14,13,10,7,11,8,9,18,19,22,21,23};
    static final int COUNT=NAMES.length, MAX=99, PANEL_W=474, PANEL_H=314, ROWS=11;
    static final NumberFormat NUMBERS=NumberFormat.getIntegerInstance(Locale.ENGLISH);
    static final Tracker progress=new Tracker();
    private static final Guide guide = new Guide();

    static int threshold(int level) {
        return level<=1 ? 0 : PlayerSkillXpTable.xpLevelLookup[Math.min(MAX,level)-2];
    }
    static int levelOf(int xp) {
        int lo=1, hi=MAX;
        while(lo<hi) {
            int mid=(lo+hi+1)>>>1;
            if(xp>=threshold(mid))lo=mid;
            else hi=mid-1;
        }
        return lo;
    }
    static int clamp(int value,int lo,int hi){return Math.max(lo,Math.min(value,hi));}
    static int percent(int xp,int start,int end) {
        if(end<=start || xp>=end)return 100;
        return xp<=start?0:(int)(100L*(xp-start)/(end-start));
    }
    static String fmt(long n){return NUMBERS.format(n);}

    static final class Tracker {
        final int[] xp=new int[COUNT], target=new int[COUNT], from=new int[COUNT];
        final long[] gain=new long[COUNT];
        long start, now;
        int recent;
        boolean ready, loaded;
        Tracker(){clear();}
        void clear(){
            Arrays.fill(xp,-1);
            Arrays.fill(gain,0);
            Arrays.fill(target,0);
            Arrays.fill(from,0);
            start=now=0;
            recent=0;
            ready=loaded=false;
        }
        void load(){
            if(loaded)return;
            for(int i=0;i<COUNT;i++){
                String[] value=V4.pref("skill.goal."+i,"").split(",",-1);
                if(value.length!=2)continue;
                try{
                    int to=Integer.parseInt(value[0]), base=Integer.parseInt(value[1]);
                    if(to>=2 && to<=MAX && base>=0 && base<threshold(to)){
                        target[i]=to;
                        from[i]=base;
                    }
                }catch(NumberFormatException ignored){ /* Corrupt local goal. */ }
            }
            loaded=true;
        }
        void sample(int[] totals,int[] levels,long time){
            now=time;
            for(int i=0;i<COUNT;i++){
                int value=totals[i];
                // Wait for the first stat packet in each slot, including true zero-XP skills.
                if(levels[i]<=0 || value<0 || !PlayerSkillXpTable.ENABLED_SKILLS[i])continue;
                if(!ready){start=now;ready=true;}
                if(xp[i]>=0 && value>xp[i]){
                    gain[i]+=(long)value-xp[i];
                    recent=i;
                }
                // A rollback is a new baseline, never a negative award.
                xp[i]=value;
            }
        }
        long sum(){
            long total=0;
            for(long amount:gain)total+=amount;
            return total;
        }
        long elapsed(){return Math.max(0,(now-start)/1_000_000L);}
        long rate(int i){
            long ms=elapsed();
            return ms<60_000 ? -1 : Math.round(gain[i]*3_600_000d/ms);
        }
        void restart(){Arrays.fill(gain,0);start=now;}
        boolean set(int i,int to){
            if(xp[i]<0 || to<2 || to>MAX || xp[i]>=threshold(to))return false;
            if(to==target[i])return true;
            target[i]=to;
            from[i]=xp[i];
            V4.put("skill.goal."+i,to+","+from[i]);
            return true;
        }
        void remove(int i){
            target[i]=from[i]=0;
            V4.put("skill.goal."+i,"");
        }
        int level(int i){return levelOf(xp[i]);}
        int next(int i){return Math.min(MAX,level(i)+1);}
        int destination(int i){return target[i]==0?next(i):target[i];}
        int left(int i,int level){return Math.max(0,threshold(level)-xp[i]);}
        int pct(int i){
            int initial=target[i]==0?threshold(level(i)):from[i];
            return percent(xp[i],initial,threshold(destination(i)));
        }
    }

    // Input is collected on the AWT thread. Only the game thread updates widgets or preferences.
    private static final ConcurrentLinkedQueue<Runnable> events=new ConcurrentLinkedQueue<>();
    private static volatile boolean showing;
    private static volatile Rectangle panelBox, pinBox, guideBox;
    private static volatile int scene=-1;
    static boolean compact, editing, confirm;
    private static final Rectangle TRACKER_BOUNDS=new Rectangle(10,42,222,54);
    static Rectangle trackerBounds(){
        return compact && pinned>=0 && !showing && !V4.panel && !guide.blocked && !guide.active()
            ? TRACKER_BOUNDS : null;
    }
    static int selected, first, draft;
    public static boolean open(){return showing;}
    public static void toggle(){
        if(showing)close();
        else {
            showing=true;
            events.add(()->select(selected,false));
        }
    }
    private static void close(){
        showing=false;
        panelBox=null;
        events.clear();
    }
    public static void reset(){
        close();
        guideBox=pinBox=null;
        scene=pinned=-1;
        compact=editing=confirm=false;
        selected=first=draft=0;
        progress.clear();
        guide.clear();
    }
    static void select(int i,boolean edit){
        selected=i;
        if(i<first || i>=first+ROWS) first=clamp(i-ROWS/2,0,COUNT-ROWS);
        editing=edit && progress.xp[i]>=0 && progress.level(i)<MAX;
        confirm=false;
        draft=Math.max(progress.next(i),progress.target[i]);
    }
    static void adjust(int delta){
        if(editing)draft=clamp(draft+delta,progress.next(selected),MAX);
    }
    private static void save(){
        if(progress.set(selected,draft))editing=false;
    }

    /** Append one secondary action without moving View off the primary click. */
    public static void menu(){
        int n=MiniMenu.size;
        if(showing || n<1 || n>=MiniMenu.actions.length)return;
        for(int p=n-1;p>=0;p--){
            int arg=MiniMenu.intArgs2[p];
            int child=(arg&65535)-125;
            if((arg>>>16)!=320 || child<0 || child>=SKILLS_TAB.length)continue;
            int skill=SKILLS_TAB[child];
            String action=progress.target[skill]==0?"Set goal":"Manage goal";
            if(API.InsertMiniMenuEntry(action,"<col=ff981f>"+NAMES[skill],()->{
                    showing=true;
                    events.add(()->select(skill,true));
                })==null)return;
            // Place the custom entry immediately under View, even on clients that sort
            // before invoking the plugin callback. All native entry fields travel together.
            JagString op=MiniMenu.ops[n], subject=MiniMenu.opBases[n];
            short code=MiniMenu.actions[n];
            for(Object array:new Object[]{MiniMenu.ops, MiniMenu.opBases, MiniMenu.actions,
                    MiniMenu.keys, MiniMenu.intArgs1, MiniMenu.intArgs2, MiniMenu.cursors})
                System.arraycopy(array,p,array,p+1,n-p);
            MiniMenu.ops[p]=op;
            MiniMenu.opBases[p]=subject;
            MiniMenu.actions[p]=code;
            MiniMenu.keys[p]=0;
            MiniMenu.cursors[p]=-1;
            MiniMenu.intArgs1[p]=MiniMenu.intArgs2[p]=0;
            return;
        }
    }

    public static boolean click(int x,int y,int button){
        Rectangle box=panelBox;
        if(showing){
            if(button==1 && box!=null && box.contains(x,y))
                events.add(()->press(x-box.x,y-box.y));
            return true;
        }
        Rectangle pin=pinBox;
        if(pin!=null && pin.contains(x,y)){
            if(button==1)toggle();
            return true;
        }
        Rectangle sheet=guideBox;
        if(sheet==null || !sheet.contains(x,y))return false;
        int dx=x-sheet.x,dy=y-sheet.y;
        if(dx<21 || dx>=332 || dy<54 || dy>=75)return false;
        int page=scene;
        if(button==1)events.add(()->{
            if(page!=guide.page || !guide.active())return;
            if(dx<122)guide.jump(false);
            else if(dx<232)guide.jump(true);
            else {showing=true; select(guide.skill,true);}
        });
        return true;
    }
    public static boolean wheel(int x,int y,int steps){
        int amount=clamp(steps,-24,24);
        if(showing){
            Rectangle box=panelBox;
            if(box!=null && box.contains(x,y)){
                if(x-box.x<169) events.add(()->first=clamp(first+amount,0,COUNT-ROWS));
                else events.add(()->adjust(-amount));
            }
            return true;
        }
        Rectangle sheet=guideBox;
        if(sheet==null || !sheet.contains(x,y))return false;
        int page=scene;
        events.add(()->{
            if(page==guide.page && guide.active())guide.scroll(guide.rows.scrollY+amount*32);
        });
        return true;
    }
    public static boolean key(int code,char ch){
        if(!showing)return false;
        if(code==KeyEvent.VK_ESCAPE){
            events.add(()->{
                if(editing||confirm){editing=confirm=false;}
                else close();
            });
            return true;
        }
        if(code==KeyEvent.VK_ENTER)events.add(()->{if(editing)save();});
        if(code==KeyEvent.VK_UP || code==KeyEvent.VK_DOWN)events.add(()->{
            int d=code==KeyEvent.VK_UP?1:-1;
            if(editing)adjust(d);
            else select(clamp(selected-d,0,COUNT-1),false);
        });
        // Keep ordinary typing available to native chat.
        return code==KeyEvent.VK_ENTER || code==KeyEvent.VK_UP || code==KeyEvent.VK_DOWN;
    }
    private static boolean inside(int x,int y,int left,int top,int w,int h){
        return x>=left && y>=top && x<left+w && y<top+h;
    }
    private static void press(int x,int y){
        if(!showing)return;
        if(inside(x,y,440,7,26,22)){close();return;}
        if(inside(x,y,10,43,148,220)){
            select(first+(y-43)/20,false);return;
        }
        if(inside(x,y,10,272,40,26)){first=Math.max(0,first-ROWS);return;}
        if(inside(x,y,118,272,40,26)){first=Math.min(COUNT-ROWS,first+ROWS);return;}
        if(inside(x,y,175,274,133,26)){
            compact=!compact || selected!=pinned;
            pinned=compact?selected:-1;
            V4.put("skill.pin",Integer.toString(pinned));
            if(compact)close();
            return;
        }
        if(inside(x,y,315,274,146,26)){
            if(confirm)progress.restart();
            confirm=!confirm;
            editing=false;
            return;
        }
        confirm=false;
        if(progress.xp[selected]<0)return;
        if(editing){
            if(inside(x,y,175,199,47,25))adjust(-10);
            if(inside(x,y,226,199,42,25))adjust(-1);
            if(inside(x,y,367,199,42,25))adjust(1);
            if(inside(x,y,413,199,48,25))adjust(10);
        }
        if(inside(x,y,175,232,133,26)){
            if(editing)save();
            else select(selected,true);
        }
        if(inside(x,y,315,232,146,26)){
            if(editing)editing=false;
            else if(progress.target[selected]!=0)progress.remove(selected);
        }
    }

    private static Component widget(int id){
        int group=id>>>16, number=id&65535;
        Component[][] all=InterfaceList.components;
        if(all==null || group>=all.length || all[group]==null || number>=all[group].length)return null;
        return all[group][number];
    }
    static final class Guide {

        // These overrides are specific to the equipment rules in the supported local worlds.
        // Custom installs and unpaired servers keep their own native guide.
        static boolean rulesKnown;
        static boolean matchRules(java.nio.file.Path file) {
            try {
                if(!java.nio.file.Files.isRegularFile(file)||java.nio.file.Files.size(file)!=3140930)return false;
                java.security.MessageDigest sha=java.security.MessageDigest.getInstance("SHA-256");
                try(java.io.InputStream in=java.nio.file.Files.newInputStream(file)){
                    byte[] b=new byte[16384];
                    for(int n;(n=in.read(b))!=-1;)sha.update(b,0,n);
                }
                return new java.math.BigInteger(1,sha.digest()).toString(16)
                    .equals("d2a4e29f0cb491069e76e7690357c28e49dc20d98e303de8d8fe2aca932d333f");
            }catch(Exception ignored){return false;}
        }
        // Only explicit quest conditions known to the local completion list receive a note.
        // Do not infer ownership, quest progress or access from a character's skill level.
        static final String[] CREDITED={
            "another slice of h a m",
            "as a first resort",
            "back to my roots",
            "between a rock",
            "cold war",
            "contact",
            "death to the dorgeshuun",
            "dream mentor",
            "eadgar s ruse",
            "elemental workshop ii",
            "grim tales",
            "horror from the deep",
            "in aid of the myreque",
            "in pyre need",
            "kennith s concerns",
            "king s ransom",
            "land of the goblins",
            "legacy of seergaze",
            "lunar diplomacy",
            "monkey madness",
            "mourning s end part ii",
            "olaf s quest",
            "one small favour",
            "perils of ice mountain",
            "recipe for disaster",
            "regicide",
            "rocking out",
            "shadow of the storm",
            "shilo village",
            "smoking kills",
            "spirit of summer",
            "summer s end",
            "tai bwo wannai trio",
            "the feud",
            "toktz ket dill",
            "underground pass",
            "watchtower",
            "while guthix sleeps"
        };
        final HashMap<Integer,String> credits=new HashMap<>();
        static String credited(String label){
            int after=label.indexOf("after ");
            if(after<0||!V4.paired||!rulesKnown)return null;
            String gate=" "+label.substring(after).toLowerCase(Locale.ROOT).replaceAll("<[^>]+>"," ")
                            .replaceAll("[^a-z0-9]+"," ").trim()+" ";
            for(String name:CREDITED)if(gate.contains(" "+name+" "))return name;
            return null;
        }
        void note(Graphics2D p,int x,int y){
            if(credits.isEmpty()||rows==null)return;
            int dx=rows.x,dy=rows.y;
            int key=rows.overlayer;
            for(int i=0;i<10&&key!=-1&&key!=(499<<16|27);i++){
                Component parent=widget(key);
                if(parent==null||parent.hidden)return;
                dx+=parent.x-parent.scrollX;
                dy+=parent.y-parent.scrollY;
                key=parent.overlayer;
            }
            if(key==-1){Component root=widget(499<<16|27);if(root!=null){dx-=root.x;dy-=root.y;}}
            if(x<dx||x>=dx+rows.width||y<dy||y>=dy+rows.height)return;
            int at=y-dy+rows.scrollY;
            for(Component c:children){
                if(c==null||c.hidden||c.type!=4||c.baseX<=0||at<c.baseY||at>=c.baseY+c.height)continue;
                String name=credits.get(c.baseY);
                if(name==null)continue;
                Graphics2D tip=(Graphics2D)p.create(21,4,311,49);
                try{
                    panel(tip,311,49);
                    tip.setFont(BOLD);
                    words(tip,9,19,"Quest counted as complete here",GOLD);
                    tip.setFont(SMALL);
                    words(tip,9,37,"Other requirements still apply.",IVORY);
                }finally{tip.dispose();}
                return;
            }
        }
        static void correctEquipment(Component[] cells,int config,int section){
            if(!V4.paired||!rulesKnown||cells==null)return;
            if(config==1&&section==10){
                correctRow(cells,11061,15,25,"25 Prayer","15 Prayer",30);
                correctRow(cells,4158,50,55,"55 Slayer","50 Slayer",60);
            }else if(config==7&&section==1){
                correctRow(cells,11061,25,15,"15 Attack","25 Attack",20);
            }else if(config==20&&section==0){
                correctRow(cells,4158,55,50,"50 Attack","55 Attack",0);
            }else if(config==5&&section==11){
                for(int id=10547;id<=10550;id++)correctRow(cells,id,45,40,null,null,0);
            }
        }
        private static void correctRow(Component[] cells,int id,int oldLevel,int newLevel,
                                       String oldLabel,String newLabel,int insertBefore){
            for(int i=1;i+1<cells.length;i++){
                Component icon=cells[i],level=cells[i-1],desc=cells[i+1];
                if(icon==null||icon.hidden||icon.type!=5||icon.objId!=id||level==null||desc==null
                    ||level.type!=4||desc.type!=4||level.baseX!=0||level.baseY!=icon.baseY
                    ||desc.baseY!=icon.baseY||level.text==null||desc.text==null
                    ||!Integer.toString(oldLevel).equals(level.text.toString()))continue;
                if(oldLabel!=null&&!desc.text.toString().contains(oldLabel))continue;
                // Retain each native row's height and each child's index. Move the
                // affected band only, keeping the surrounding guide in ascending order.
                if(insertBefore!=0){
                    int start=icon.baseY,end=Integer.MAX_VALUE,target=Integer.MAX_VALUE;
                    for(Component c:cells)if(c!=null&&!c.hidden&&c.type==4&&c.baseX==0&&c.text!=null){
                        if(c.baseY>start)end=Math.min(end,c.baseY);
                        if(Integer.toString(insertBefore).equals(c.text.toString()))target=Math.min(target,c.baseY);
                    }
                    if(end==Integer.MAX_VALUE||target==Integer.MAX_VALUE)return;
                    int h=end-start;
                    for(Component c:cells)if(c!=null){
                        int y=c.baseY;
                        if(y>=start&&y<end)y+=(target>start?target-h:target)-start;
                        else if(y>=end&&y<target)y-=h;
                        else if(y>=target&&y<start)y+=h;
                        else continue;
                        c.y=c.baseY=y;
                    }
                }
                level.text=JagString.of(Integer.toString(newLevel));
                if(oldLabel!=null)desc.text=JagString.of(desc.text.toString().replace(oldLabel,newLabel));
                return;
            }
        }

        final HashMap<Integer,Integer> positions=new HashMap<>();
        Component rows;
        Component[] children;
        int page=-1,skill=-1,prior=-1,next=-1,level=-1,upcoming=-1;
        int currentRequirement=-1;
        String currentName="",nextName="";
        boolean blocked;
        int left,top;
        boolean active(){return rows!=null && page>=0;}
        void clear(){
            credits.clear();
            rows=null;children=null;
            page=skill=prior=next=level=upcoming=-1;
            positions.clear();
        }
        void read(){
            long anchor=-1;
            boolean visible=InterfaceList.topLevelInterface==499;
            blocked=V4.mapVisible;
            HashTable open=InterfaceList.openInterfaces;
            // Avoid changing the client's shared HashTable iteration cursor.
            if(open!=null)for(Node bucket:open.nodes){
                for(Node n=bucket.nextNode;n!=bucket && n!=null;n=n.nextNode){
                    if(!(n instanceof ComponentPointer))continue;
                    int parent=(int)n.key;
                    if(((ComponentPointer)n).interfaceId==499){visible=true;anchor=n.key;}
                    if(parent==(548<<16|11) || parent==(746<<16|6))blocked=true;
                }
            }
            Component list=visible?widget(499<<16|7):null;
            if(list==null || list.hidden || list.createdComponents==null || list.height<=0){leave();return;}
            Component root=widget(499<<16|27);
            if(root==null || root.hidden){leave();return;}
            int config=VarpDomain.getVarbit(3288), section=VarpDomain.getVarbit(3289);
            if(config<1 || config>=GUIDE.length){leave();return;}
            left=root.x;
            top=root.y;
            int parent=(int)anchor;
            for(int depth=0;parent!=-1 && depth<12;depth++){
                Component p=widget(parent);
                if(p==null || p.hidden){leave();return;}
                left+=p.x-p.scrollX;
                top+=p.y-p.scrollY;
                parent=p.overlayer;
            }
            attach(list,config,section);
        }
        void leave(){
            credits.clear();
            page=-1;
            rows=null;
            children=null;
        }
        void attach(Component list,int config,int section){
            int id=(config<<16)|section;
            boolean entered=page!=id || rows!=list;
            rows=list;
            page=id;
            skill=GUIDE[config];
            int earned=progress.level(skill);
            if(entered || children!=rows.createdComponents || level!=earned){
                children=rows.createdComponents;
                correctEquipment(children,config,section);
                credits.clear();
                for(Component c:children)if(c!=null && !c.hidden && c.type==4 && c.baseX>0 && c.text!=null){
                    String quest=credited(c.text.toString());
                    if(quest!=null)credits.put(c.baseY,quest);
                }
                level=earned;
                scan();
            }
            if(entered)scroll(positions.getOrDefault(id,0));
            else if(rows.scrollY<0 || rows.scrollY>limit())scroll(rows.scrollY);
            else V4Text.syncBar(rows,widget(499<<16|8));
            if(rows.height>0 && rows.createdComponents.length>0)
                positions.put(id,rows.scrollY);
        }
        // Script 23 creates separate level, sprite and description columns. Retain
        // native labels and membership notices. A level alone does not guarantee access.
        void scan(){
            prior=next=upcoming=-1;
            int found=-1;
            for(Component row:children){
                if(row==null || row.hidden || row.type!=4 || row.baseX!=0 || row.text==null)continue;
                String text=row.text.toString().trim();
                if(text.isEmpty() || text.length()>2)continue;
                int requirement=0;
                for(int j=0;j<text.length();j++){
                    int digit=text.charAt(j)-'0';
                    if(digit<0 || digit>9){requirement=-1;break;}
                    requirement=10*requirement+digit;
                }
                if(requirement<1 || requirement>MAX)continue;
                if(requirement<=level && requirement>found){
                    found=requirement;
                    prior=row.baseY;
                }
                if(requirement>level && (upcoming<0 || requirement<upcoming)){
                    upcoming=requirement;
                    next=row.baseY;
                }
            }
            currentRequirement=found;
            currentName=description(prior);
            nextName=description(next);
        }
        // Use the native row, including members and extra skill restrictions.
        // Only the preview is plain text. CS2 retains the full original markup.
        String description(int y){
            if(y<0)return "";
            for(Component child:children){
                if(child==null || child.hidden || child.type!=4 || child.baseX<=0
                        || child.baseY!=y || child.text==null)continue;
                return child.text.toString().replaceAll("<[^>]+>"," ").replaceAll("\\s+"," ").trim();
            }
            return "";
        }
        void hover(Graphics2D p,int x,int y){
            if(y<54 || y>=75 || x<21 || x>=332){note(p,x,y);return;}
            boolean goal=x>=232, future=x>=122;
            int req=goal?progress.target[skill]:future?upcoming:currentRequirement;
            String title=goal?NAMES[skill]+" goal":NAMES[skill];
            String label=goal?"Choose a personal level target":future?nextName:currentName;
            if(!goal && (req<1 || label.isEmpty()))return;
            String detail="";
            if(req>0 && progress.xp[skill]>=0){
                int left=progress.left(skill,req);
                detail=left==0?"Level reached":fmt(left)+" XP left";
                title+="  "+req;
                if(goal)label=progress.pct(skill)+"% of your goal. Select to manage it.";
            }
            Graphics2D tip=(Graphics2D)p.create(21,4,311,49);
            try{
                panel(tip,311,49);
                tip.setFont(BOLD);
                words(tip,9,19,title,GOLD);
                tip.setFont(BODY);
                right(tip,301,19,detail,IVORY);
                tip.setFont(SMALL);
                if(tip.getFontMetrics().stringWidth(label)>291)
                    label="Select to see the full entry and its requirements.";
                words(tip,9,37,label,MUTED);
            }finally{tip.dispose();}
        }
        int limit(){return Math.max(0,rows.scrollMaxV-rows.height);}
        void scroll(int y){
            int bounded=clamp(y,0,limit());
            if(bounded!=rows.scrollY){
                rows.scrollY=bounded;
                if(rows.rectangle>=0 && rows.rectangle<InterfaceList.aBooleanArray100.length)
                    InterfaceList.redraw(rows);
            }
            V4Text.syncBar(rows,widget(499<<16|8));
            positions.put(page,bounded);
        }
        void jump(boolean future){
            if(prior<0 && next<0){
                scroll(future?rows.scrollY+Math.max(1,rows.height-24):0);
                return;
            }
            int y=future?next:prior;
            if(y>=0)scroll(y-3);
        }
    }

    static int pinned=-1;
    public static void render(Graphics2D g,int width,int height){
        renderAt(g,width,height,System.nanoTime());
    }
    static void renderAt(Graphics2D g,int width,int height,long time){
        if(!progress.loaded){
            progress.load();
            int pin=-1;
            try{pin=Integer.parseInt(V4.pref("skill.pin","-1"));}catch(NumberFormatException ignored){}
            compact=pin>=0 && pin<COUNT;
            pinned=compact?pin:-1;
            if(compact)selected=pinned;
        }
        progress.sample(PlayerSkillXpTable.experience,PlayerSkillXpTable.baseLevels,time);
        if(editing){
            editing=progress.level(selected)<MAX;
            draft=Math.max(draft,progress.next(selected));
        }
        guide.read();
        Runnable action;
        while((action=events.poll())!=null)action.run();
        if(!showing && !guide.active() && (!compact || guide.blocked)){
            guideBox=panelBox=pinBox=null;
            scene=-1;
            return;
        }
        Graphics2D pen=(Graphics2D)g.create();
        try {
            pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            pen.setFont(BODY);
            if(showing){
                pinBox=guideBox=null;
                int x=clamp((width-765)/2+14,0,Math.max(0,width-PANEL_W));
                int y=clamp((height-503)/2+14,0,Math.max(0,height-PANEL_H));
                panelBox=new Rectangle(x,y,PANEL_W,PANEL_H);
                pen.translate(x,y);
                drawPanel(pen);
            }else if(guide.active()){
                pinBox=panelBox=null;
                scene=guide.page;
                guideBox=new Rectangle(guide.left,guide.top,512,334);
                pen.translate(guide.left,guide.top);
                boolean prose=guide.prior<0 && guide.next<0;
                button(pen,21,54,99,21,prose?"Top":"Current  "+guide.level,prose||guide.prior>=0);
                button(pen,122,54,108,21,prose?"Page down":guide.next<0?"No next row":"Upcoming  "+guide.upcoming,prose||guide.next>=0);
                button(pen,232,54,100,21,"My goal",true);
                guide.hover(pen,Mouse.lastMouseX-guide.left,Mouse.lastMouseY-guide.top);
            }else if(compact && pinned>=0 && !guide.blocked){
                guideBox=panelBox=null;
                pinBox=TRACKER_BOUNDS;
                pen.translate(10,42);
                drawMini(pen,pinned);
            }else pinBox=panelBox=guideBox=null;
        }finally{pen.dispose();}
    }
    private static final Color OCHRE=new Color(0xB28A52), GOLD=new Color(0xFFD17E),
            IVORY=new Color(0xF0E5CC), MUTED=new Color(0xC3B399), GREEN=new Color(0xB7DF89),
            DEEP=new Color(0x1D1813), EDGE=new Color(0x806344), LIGHT=new Color(0x66513B),
            WELL=new Color(0x29241D), SHADE=new Color(0x392E23), SELECT=new Color(0x56442C);
    private static final java.awt.Font BODY=new java.awt.Font("Dialog",0,12);
    private static final java.awt.Font SMALL=BODY.deriveFont(11f);
    private static final java.awt.Font BOLD=BODY.deriveFont(java.awt.Font.BOLD,12f);
    private static final java.awt.Font TITLE=BOLD.deriveFont(15f);

    private static void words(Graphics2D p,int x,int y,String value,Color c){
        p.setColor(Color.BLACK);p.drawString(value,x+1,y+1);
        p.setColor(c);p.drawString(value,x,y);
    }
    private static void right(Graphics2D p,int x,int y,String value,Color c){
        words(p,x-p.getFontMetrics().stringWidth(value),y,value,c);
    }
    private static void center(Graphics2D p,int x,int y,String value,Color c){
        words(p,x-p.getFontMetrics().stringWidth(value)/2,y,value,c);
    }
    private static void panel(Graphics2D p,int w,int h){
        p.setPaint(new GradientPaint(0,0,new Color(0x4E4031),0,h,new Color(0x30281F)));
        p.fillRect(0,0,w,h);
        p.setColor(DEEP);p.drawRect(0,0,w-1,h-1);
        p.setColor(OCHRE);p.drawRect(1,1,w-3,h-3);
        p.setColor(DEEP);p.drawRect(3,3,w-7,h-7);
    }
    private static void button(Graphics2D p,int x,int y,int w,int h,String label,boolean enabled){
        p.setPaint(new GradientPaint(0,y,enabled?LIGHT:SHADE,0,y+h,enabled?SHADE:WELL));
        p.fillRect(x,y,w,h);
        p.setColor(DEEP);p.drawRect(x,y,w-1,h-1);
        p.setColor(enabled?EDGE:SHADE);p.drawRect(x+1,y+1,w-3,h-3);
        p.setFont(BODY);
        center(p,x+w/2,y+h/2+4,label,enabled?GOLD:MUTED);
    }
    private static void meter(Graphics2D p,int x,int y,int width,int value){
        p.setColor(DEEP);p.fillRect(x,y,width,8);
        int length=(width-2)*value/100;
        p.setColor(new Color(0x6A8C43));p.fillRect(x+1,y+1,length,6);
        p.setColor(GREEN);p.fillRect(x+1,y+1,length,1);
    }
    private static String speed(int skill){
        long rate=progress.rate(skill);
        return rate<0?"First minute":fmt(rate)+" XP/hr";
    }
    private static String objective(int skill){
        int goal=progress.target[skill];
        if(goal!=0 && progress.left(skill,goal)==0)return "Goal reached  "+goal;
        if(progress.level(skill)==MAX)return "Level 99";
        return (goal==0?"Next level  ":"Goal  ")+progress.destination(skill);
    }
    private static void drawMini(Graphics2D p,int i){
        panel(p,222,54);
        p.setFont(BOLD);words(p,10,17,NAMES[i],GOLD);
        p.setFont(SMALL);
        if(progress.xp[i]<0){words(p,10,37,"Waiting for skill data",MUTED);return;}
        right(p,212,17,objective(i)+"   "+progress.pct(i)+"%",IVORY);
        words(p,10,34,"+"+fmt(progress.gain[i])+" XP",GREEN);
        right(p,212,34,speed(i),IVORY);
        meter(p,10,39,202,progress.pct(i));
    }
    private static void drawPanel(Graphics2D p){
        int i=selected;
        panel(p,PANEL_W,PANEL_H);
        p.setFont(TITLE);
        words(p,14,24,"Skills",GOLD);
        p.setFont(BODY);
        long minutes=progress.elapsed()/60000;
        words(p,98,23,"Session   "+(minutes/60)+"h "+minutes%60+"m",MUTED);
        right(p,421,23,"+"+fmt(progress.sum())+" XP earned",GREEN);
        button(p,440,7,26,22,"X",true);
        p.setColor(EDGE);p.drawLine(11,34,461,34);
        p.setColor(DEEP);p.fillRect(9,42,150,222);
        for(int r=0;r<ROWS;r++){
            int id=first+r, y=43+r*20;
            p.setColor(id==selected?SELECT:(r%2==0?WELL:SHADE));
            p.fillRect(10,y,148,20);
            p.setFont(BODY);
            if(progress.target[id]!=0){
                p.setColor(progress.left(id,progress.target[id])==0?GREEN:OCHRE);
                p.fillRect(11,y+5,3,10);
            }
            words(p,18,y+14,NAMES[id],id==selected?GOLD:IVORY);
            right(p,150,y+14,progress.xp[id]<0?"-":Integer.toString(progress.level(id)),
                    progress.gain[id]>0?GREEN:MUTED);
        }
        button(p,10,272,40,26,"<",first>0);
        button(p,118,272,40,26,">",first+ROWS<COUNT);
        p.setFont(SMALL);
        center(p,84,289,(first+1)+" - "+(first+ROWS),MUTED);
        p.setFont(TITLE);
        words(p,175,59,NAMES[i],GOLD);
        p.setFont(BODY);
        if(progress.xp[i]<0)words(p,175,91,"Waiting for skill data",MUTED);
        else {
            int level=progress.level(i), to=progress.destination(i);
            right(p,459,59,"Level "+level+"   /   "+fmt(progress.xp[i])+" XP",IVORY);
            words(p,175,83,"Session gain",MUTED);
            right(p,459,83,"+"+fmt(progress.gain[i])+" XP",GREEN);
            words(p,175,102,"Hourly rate",MUTED);
            right(p,459,102,speed(i),IVORY);
            words(p,175,121,level==MAX?"Maximum level":"To level "+progress.next(i),MUTED);
            right(p,459,121,fmt(progress.left(i,progress.next(i)))+" XP",IVORY);
            p.setColor(EDGE);p.drawLine(175,132,460,132);
            p.setFont(BOLD);
            words(p,175,153,objective(i),GOLD);
            right(p,459,153,progress.pct(i)+"%",GREEN);
            meter(p,175,161,285,progress.pct(i));
            p.setFont(BODY);
            words(p,175,188,fmt(progress.left(i,to))+" XP left",IVORY);
            right(p,459,188,"At "+fmt(threshold(to))+" XP",MUTED);
            if(editing){
                button(p,175,199,47,25,"-10",draft>progress.next(i));
                button(p,226,199,42,25,"-1",draft>progress.next(i));
                p.setFont(BOLD);
                center(p,317,216,"Level "+draft,GOLD);
                button(p,367,199,42,25,"+1",draft<MAX);
                button(p,413,199,48,25,"+10",draft<MAX);
            }else{
                p.setFont(SMALL);
                words(p,175,216,"Open a guide from the Skills tab to see unlocks.",MUTED);
            }
            button(p,175,232,133,26,editing?"Save level "+draft:progress.target[i]==0?"Set goal":"Edit goal",level<MAX);
            button(p,315,232,146,26,editing?"Cancel":"Clear goal",editing||progress.target[i]!=0);
        }
        p.setColor(EDGE);p.drawLine(175,266,460,266);
        button(p,175,274,133,26,compact && pinned==selected?"Hide tracker":"Pin tracker",true);
        button(p,315,274,146,26,confirm?"Confirm reset":"Reset session",true);
    }
}
