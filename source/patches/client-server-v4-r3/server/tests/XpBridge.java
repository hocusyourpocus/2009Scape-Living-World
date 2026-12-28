package rt4;

import lw4.server.SkillCases;

/** Feed each native action's server totals into the shipped V4 tracker, including duplicate samples. */
public final class XpBridge {
    static final int F=10,C=7;
    public static void main(String[] args){
        V4Skills.Tracker tracker=new V4Skills.Tracker();
        int[] values=new int[V4Skills.COUNT],levels=new int[V4Skills.COUNT];
        SkillCases.observer=frame->{
            int step=frame[0];
            values[F]=frame[1];values[C]=frame[2];
            levels[F]=frame[3];levels[C]=frame[4];
            for(int i=0;i<2;i++)tracker.sample(values,levels,step*1_000_000_000L+i);
            long fishing=step==0?0:10,cooking=step<2?0:30;
            if(!tracker.ready||tracker.gain[F]!=fishing||tracker.gain[C]!=cooking||tracker.sum()!=fishing+cooking)
                throw new AssertionError("C01 unexpected tracker gain at "+step);
            System.out.println("OK C01 tracker stage "+step+" repeated sample Fishing +"+tracker.gain[F]
                +" Cooking +"+tracker.gain[C]+" session +"+tracker.sum());
            if(step==3){
                tracker.clear();
                tracker.sample(values,levels,5_000_000_000L);
                if(!tracker.ready||tracker.sum()!=0)throw new AssertionError("C01 stale reconnect gain");
                System.out.println("OK C01 fresh session uses restored totals as baseline");
            }
        };
        SkillCases.main(args);
    }
}
