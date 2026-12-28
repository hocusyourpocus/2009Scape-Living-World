package lw4.server;

import core.ServerConstants;
import core.game.world.map.Location;
import core.game.world.map.Region;
import core.game.world.map.RegionManager;
import static core.game.world.map.path.Pathfinder.*;
import java.util.Arrays;

/**
 * Advisory surface routes for training. One instance per script engine.
 * Runs on the economy tick. This class never moves an actor or edits the map.
 * Existing native movement must validate every hop against the live world.
 */
public final class StudyWalk16 {
    // Bounds of the installed surface training groups. The guard ring is impassable.
    private static final int X=1984,Y=2496,W=1920,H=1600,STRIDE=H+2,N=(W+2)*STRIDE;
    private static final int RX=W/64, RY=H/64, COUNT=RX*RY;
    private static final int[] DIR={1,-1,STRIDE,-STRIDE};
    private static final int COMMON=PREVENT_NORTH&PREVENT_SOUTH&PREVENT_EAST&PREVENT_WEST;
    private static final int[] IN={PREVENT_NORTH^COMMON,PREVENT_SOUTH^COMMON,PREVENT_EAST^COMMON,PREVENT_WEST^COMMON};
    private static final byte WALL=(byte)0xff;
    private final byte[] floor=new byte[N],parent=new byte[N];
    private final int[] group=new int[N],queue=new int[N];
    private int next,refresh;
    private boolean ready,changed;
    private long serial;
    private int searches,readErrors;
    public StudyWalk16(){Arrays.fill(floor,WALL);}

    static int index(int x,int y) {
        return x<X||x>=X+W||y<Y||y>=Y+H ? 0 : (x-X+1)*STRIDE+(y-Y+1);
    }
    static int x(int p){return p/STRIDE+X-1;}
    static int y(int p){return p%STRIDE+Y-1;}
    private void read(int n,boolean first) {
        int ax=X+(n/RY)*64,ay=Y+(n%RY)*64,key=((ax>>6)<<8)|(ay>>6);
        Region region;
        if(first) {
            region=RegionManager.forId(key);
            Region.load(region);
        } else {
            region=RegionManager.getRegionCache().get(key);
            if(region==null||!region.isLoaded())return;
        }
        if(!region.isHasFlags())return;
        boolean[][] land=region.getPlanes()[0].getFlags().getLandscape();
        Integer[] flags=RegionManager.getCLIPPING_FLAGS().get(key);
        if(land==null||flags==null||flags.length<4096)return;
        for(int i=0;i<64;i++){
            int p=index(ax+i,ay);
            for(int j=0;j<64;j++,p++){
                int mask=flags[i*64+j];
                byte pass=(mask&COMMON)==0&&land[i][j]?(byte)(mask&170):WALL;
                if(floor[p]!=pass){floor[p]=pass;changed=true;}
            }
        }
    }
    private void load(int n,boolean first) {
        try{read(n,first);}
        catch(RuntimeException bad){
            if(++readErrors<=3)System.err.println("[Training] Surface unavailable in region "+((X/64+n/RY)*256+Y/64+n%RY)+" "+bad.getClass().getSimpleName());
        }
    }
    public boolean warm(){
        searches=0;
        if(!ready){
            long until=System.nanoTime()+20000000L;
            for(int i=0;i<36&&next<COUNT;i++){
                load(next++,true);
                if(System.nanoTime()>=until)break;
            }
            if(next==COUNT){
                label();ready=true;
                System.out.println("[Training] Surface routes ready, read errors "+readErrors);
            }
        } else {
            // Refresh observed doors and scenery without loading inactive regions.
            for(int i=0;i<4;i++)load(refresh++%COUNT,false);
            if(refresh>=COUNT){refresh=0;if(changed)label();}
        }
        return ready;
    }
    public boolean ready(){return ready;}
    public int readErrors(){return readErrors;}
    public boolean canPlan(){return searches<3;}
    private boolean edge(int p,int d){
        return (floor[p+DIR[d]]&IN[d])==0&&(floor[p]&IN[d^1])==0;
    }
    private void label(){
        Arrays.fill(group,0);
        int id=0;
        for(int p=0;p<N;p++){
            if(floor[p]==WALL||group[p]!=0)continue;
            group[p]=++id;queue[0]=p;
            int tail=1;
            for(int h=0;h<tail;h++){
                int at=queue[h];
                for(int d=0;d<4;d++){
                    int z=at+DIR[d];
                    if(group[z]==0&&edge(at,d)){group[z]=id;queue[tail++]=z;}
                }
            }
        }
        serial++;
        changed=false;
    }
    public int area(int x,int y){return group[index(x,y)];}
    // An occupied resource may be targeted from an adjacent walkable tile.
    private int target(int area,int x,int y) {
        int p=index(x,y);
        if(area<=0||p==0)return 0;
        if(group[p]!=0)return group[p]==area?p:0;
        for(int d:DIR)if(group[p+d]==area)return p+d;
        return 0;
    }
    public boolean reaches(int area,int x,int y){return target(area,x,y)!=0;}
    public Plan plan(int ax,int ay,int bx,int by){
        if(!ready||!canPlan())return null;
        searches++;
        int a=index(ax,ay),b=target(group[a],bx,by);
        if(a==0||b==0)return null;
        int tail=1;
        parent[a]=9;queue[0]=a;
        try{
            // Mark a tile only once. The connected component bounds the queue.
            for(int h=0;h<tail&&parent[b]==0;h++){
                int at=queue[h];
                for(int d=0;d<4;d++){
                    int z=at+DIR[d];
                    if(parent[z]==0&&edge(at,d)){
                        parent[z]=(byte)(d+1);
                        queue[tail++]=z;
                    }
                }
            }
            if(parent[b]==0)return null;
            int length=1;
            for(int at=b;at!=a;at-=DIR[parent[at]-1])length++;
            int[] steps=new int[length];
            for(int at=b,i=length-1;i>=0;i--){
                steps[i]=at;
                if(i!=0)at-=DIR[parent[at]-1];
            }
            return new Plan(steps,serial);
        } finally {
            for(int i=0;i<tail;i++)parent[queue[i]]=0;
        }
    }
    public final class Plan {
        final int[] steps;
        private int cursor,trial;
        private final long built;
        private Plan(int[] path,long generation){steps=path;built=generation;}
        public int length(){return steps.length;}
        public int position(){return cursor;}
        public Location ahead(int ax,int ay,int retry){
            int a=index(ax,ay);
            if(steps[cursor]!=a){
                if(trial<=cursor||steps[trial]!=a)return null;
                cursor=trial;
            }
            if(cursor==steps.length-1||built!=serial&&group[a]!=group[steps[steps.length-1]])return null;
            int cap=Math.max(1,Math.min(38,ServerConstants.MAX_PATHFIND_DISTANCE-1));
            int hop=Math.max(1,cap>>Math.min(6,Math.max(0,retry)));
            int j=cursor;
            while(j+1<steps.length&&j-cursor<hop)j++;
            trial=j;
            return Location.create(x(steps[j]),y(steps[j]),0);
        }
    }
}
