package lw4.server;
import static lw4.server.OfflineChecks.*;
import static lw4.server.NativeCases.*;
import content.global.skill.gather.fishing.FishingPulse;
import content.global.skill.fishing.FishingOption;
import content.global.skill.cooking.*;
import core.cache.def.impl.*;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.info.login.*;
import core.game.node.entity.skill.Skills;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import org.json.simple.*;

@SuppressWarnings({"deprecation","unchecked"})
public final class SkillCases {
    public static java.util.function.Consumer<int[]> observer;
    private static void emit(int step,Sample p){
        if(observer!=null)observer.accept(new int[]{step,(int)p.getSkills().getExperience(F),(int)p.getSkills().getExperience(C),
            p.getSkills().getStaticLevelByExperience(F),p.getSkills().getStaticLevelByExperience(C)});
    }
    static final int F=Skills.FISHING,C=Skills.COOKING,RAW=317,FOOD=315,NET=303,SPOT=316,RANGE=2728;
    static void seed(Sample p,int id,int level)throws Exception{
        Skills skills=p.getSkills();
        ((double[])field(Skills.class,"experience").get(skills))[id]=skills.getExperienceByLevel(level)+10;
        skills.setStaticLevel(id,level);skills.setLevel(id,level);
    }
    static Sample restored(Sample p)throws Exception{
        PlayerSaver saver=new PlayerSaver(p);
        JSONObject save=new JSONObject();
        saver.saveSkills(save);saver.saveCoreData(save);saver.saveAttributes(save);
        String serialized=save.toJSONString();
        System.out.println("inventory encoded="+((JSONObject)save.get("core_data")).get("inventory"));
        Sample copy=owner(p.getName());
        PlayerSaveParser parser=new PlayerSaveParser(copy);
        parser.setSaveFile((JSONObject)JSONValue.parse(serialized));
        parser.parseAttributes();parser.parseSkills();parser.parseCore();
        return copy;
    }
    static void test()throws Exception{
        init();
        // Container.parse validates IDs against the number of loaded definitions.
        for(int id=0;id<=323;id++)item(id,"Unused"+id,1,false);
        item(RAW,"Raw shrimps",5,false);item(FOOD,"Shrimps",5,false);item(323,"Burnt fish",1,false);item(NET,"Small fishing net",5,false);
        NPCDefinition spotDef=new NPCDefinition(SPOT);spotDef.setName("Fishing spot");NPCDefinition.getDefinitions().put(SPOT,spotDef);
        SceneryDefinition rangeDef=new SceneryDefinition();rangeDef.setName("Range");SceneryDefinition.getDefinitions().put(RANGE,rangeDef);
        Sample seed=owner("Gatherer");seed.setAttribute("/save:tutorial:complete",true);
        seed(seed,F,10);seed(seed,C,60);
        seed.getInventory().replace(new Item(NET),0,false);
        Sample p=restored(seed);
        double f=p.getSkills().getExperience(F),c=p.getSkills().getExperience(C);
        System.out.println("prior Fishing="+f+" Cooking="+c+" net="+p.getInventory().getAmount(NET));
        check("C01 existing XP and tool loaded by native JSON parsers",f>0&&c>0&&f==seed.getSkills().getExperience(F)
            &&c==seed.getSkills().getExperience(C)&&p.getInventory().getAmount(NET)==1);
        emit(0,p);
        NPC spot=new NPC(SPOT,Location.create(3223,3218,0));
        FishingPulse pulse=new FishingPulse(p,spot,FishingOption.SMALL_NET);
        int attempts=0;
        while(p.getInventory().getAmount(RAW)==0&&++attempts<=128){
            GameWorld.setTicks(GameWorld.getTicks()+5);
            pulse.reward();
        }
        double afterFish=p.getSkills().getExperience(F);
        System.out.println("after catch Fishing="+afterFish+" Cooking="+p.getSkills().getExperience(C)+" raw="+p.getInventory().getAmount(RAW)+" attempts="+attempts+" messages="+p.messages);
        check("C01 one native catch and only Fishing XP",p.getInventory().getAmount(RAW)==1&&afterFish>f&&p.getSkills().getExperience(C)==c);
        emit(1,p);
        Sample catchSave=restored(p);
        check("C01 native caught loot and XP round-trip",catchSave.getInventory().getAmount(RAW)==1
            &&catchSave.getSkills().getExperience(F)==afterFish&&catchSave.getSkills().getExperience(C)==c);
        Scenery range=new Scenery(RANGE,Location.create(3221,3218,0));
        StandardCookingPulse cook=new StandardCookingPulse(p,range,RAW,FOOD,1);
        cook.start();
        double afterCook=p.getSkills().getExperience(C);
        System.out.println("after cooking Fishing="+p.getSkills().getExperience(F)+" Cooking="+afterCook
            +" raw="+p.getInventory().getAmount(RAW)+" cooked="+p.getInventory().getAmount(FOOD)+" messages="+p.messages);
        check("C01 one native conversion and only Cooking XP",p.getInventory().getAmount(RAW)==0&&p.getInventory().getAmount(FOOD)==1
            &&afterCook>c&&p.getSkills().getExperience(F)==afterFish);
        emit(2,p);
        Sample saved=restored(p);
        emit(3,saved);
        check("C01 cooked item, tool and XP survive save restoration",saved.getInventory().getAmount(FOOD)==1
            &&saved.getInventory().getAmount(NET)==1&&saved.getInventory().getAmount(RAW)==0&&saved.getSkills().getExperience(F)==afterFish
            &&saved.getSkills().getExperience(C)==afterCook);
        double gain=(afterFish-f)+(afterCook-c);
        System.out.println("C01 baseline="+f+","+c+" final="+afterFish+","+afterCook+" deltas="+(afterFish-f)+","+(afterCook-c)+" total="+gain);
        check("C01 combined saved difference matches deltas",gain==saved.getSkills().getExperience(F)+saved.getSkills().getExperience(C)-f-c);
        System.out.println("PASS "+count+" native skill actions and save checks");
    }
    public static void main(String[] args){
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        int result=1;
        try{test();result=0;}catch(Throwable failure){failure.printStackTrace(System.out);}
        finally{OfflineChecks.finished=true;System.exit(result);}
    }
}
