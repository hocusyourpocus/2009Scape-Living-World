package lw4.server;

import core.game.node.entity.player.Player;
import core.game.world.GameSettings;
import core.game.world.GameWorld;
import core.game.world.repository.NodeList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.reflect.Constructor;
import static lw4.server.OfflineChecks.check;
import lw4.server.OfflineChecks.Sample;

/** No world, disk save, bot construction, game timer, NPC load or socket. */
public final class PopulationChecks {
    static Sample actor(String name,boolean synthetic) {
        Sample sample=new Sample(name); sample.artificial=synthetic; return sample;
    }
    static GameSettings settings()throws Exception {
        Constructor<?> ctor=GameSettings.class.getConstructors()[0];
        Class<?>[] types=ctor.getParameterTypes();Object[] args=new Object[types.length];
        for(int i=0;i<types.length;i++){
            if(types[i]==String.class)args[i]="fixture";
            else if(types[i]==boolean.class)args[i]=false;
            else args[i]=0;
        }
        return (GameSettings)ctor.newInstance(args);
    }
    static boolean tryAdd(NodeList<Player> list, Player actor,int cap){
        try { return Population.admit(list,actor,cap); }
        catch(Population.Limit reached){return false;}
    }
    public static void main(String[] args)throws Exception {
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new OfflineChecks.Offline());
        GameSettings settings=settings();
        GameWorld.setSettings(settings);
        settings.setEnable_bots(false);settings.setMax_adv_bots(500);
        check("disabled true even with positive allowance",Population.limit()==0&&!Population.room(1));
        check("shooting star and both Pest Control launches skipped while disabled",
            Population.skipCrew(false,3)&&Population.skipCrew(false,36)&&Population.skipCrew(false,51));
        settings.setEnable_bots(true);settings.setMax_adv_bots(-1);
        check("negative allowance fails closed",Population.limit()==0&&!Population.room(1));
        settings.setMax_adv_bots(0);
        check("zero blocks native launch",!Population.nativeEnabled(settings)&&Population.lastIndex(settings)==-1);
        settings.setMax_adv_bots(2);
        check("star requires capacity for all three helpers",Population.skipCrew(false,3));
        settings.setMax_adv_bots(35);
        check("native novice crew requires all 36 slots",Population.skipCrew(false,36));
        settings.setMax_adv_bots(50);
        check("native intermediate crew requires all 51 slots",Population.skipCrew(false,51));
        settings.setMax_adv_bots(500);
        check("configured positive allowance retained",Population.limit()==500);
        boolean integrated=Population.class.getResource("/core/game/bots/CognitivePulseMap.class")!=null;
        check("existing or unified crews stay untouched",Population.skipCrew(true,3)
            && Population.skipCrew(false,3)==integrated && Population.skipCrew(false,36)==integrated
            && Population.skipCrew(false,51)==integrated);
        check("adventurer inclusive index or unified-only policy",integrated?Population.lastIndex(settings)==-1:Population.lastIndex(settings)==499);
        NodeList<Player> roster=new NodeList<>(10);
        Sample human=actor("Person",false),first=actor("One",true),second=actor("Two",true),third=actor("Three",true);
        check("real player at zero",tryAdd(roster,human,0));
        check("zero prevents registration",!tryAdd(roster,first,0)&&roster.size()==1);
        check("real player excluded from allowance",tryAdd(roster,first,2)&&tryAdd(roster,second,2));
        check("two sources share one cap",!tryAdd(roster,third,2)&&roster.size()==3);
        first.online=false;
        check("in-flight or inactive slot still reserved",!tryAdd(roster,third,2));
        roster.remove(first);
        check("deregister makes room for one",!Population.available(roster,2,2)&&tryAdd(roster,third,2));
        NodeList<Player> small=new NodeList<>(1);
        check("physical capacity enforced",tryAdd(small,human,10)&&!tryAdd(small,first,10));
        NodeList<Player> race=new NodeList<>(5);
        CountDownLatch gate=new CountDownLatch(1);
        AtomicInteger admitted=new AtomicInteger();
        Thread[] tests=new Thread[2];
        for(int i=0;i<tests.length;i++){
            final Sample candidate=i==0?first:second;
            tests[i]=new Thread(()->{
                try {gate.await();}
                catch(InterruptedException ex){throw new AssertionError(ex);}
                if(tryAdd(race,candidate,1))admitted.incrementAndGet();
            },"synthetic admission fixture");
            tests[i].start();
        }
        gate.countDown();
        for(Thread job:tests)job.join();
        check("concurrent producers cannot take same final slot",admitted.get()==1&&race.size()==1);
        System.out.println("PASS "+OfflineChecks.count+" population checks");
    }
}
