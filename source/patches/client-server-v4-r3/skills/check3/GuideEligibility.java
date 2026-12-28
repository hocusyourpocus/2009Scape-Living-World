package rt4;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.Map;
import java.util.regex.*;
import static rt4.V4GuideAuditTest.*;
import static rt4.V4Skills.*;
import core.game.node.entity.player.info.PlayerDetails;
import core.game.requirement.SkillReq;
import core.game.requirement.QuestReq;
import core.game.requirement.QuestRequirements;
import core.game.node.entity.player.link.quest.QuestRepository;
import core.cache.def.impl.ItemDefinition;
import content.data.Quests;

public final class GuideEligibility {
    static final int[] sectionsByGuide={-1,7,0,0,0,7,1,0,0,1,0,5,0,0,0,1,0,0,0,0,1,0,0,0,0};
    static final String[] names={"","rune scimitar","granite maul with 50 attack","oak bow","fire strike",
        "rune platelegs","zamorak s fortress in the god wars dungeon","sharp eye","wilderness agility course",
        "guam","farmer","cut sapphire","mind","iron","steel","lobster","lobster",
        "oak","oak tree","iron","banshee","onion","kitchen","set a box trap","dreadfowl"};
    static core.game.node.entity.player.Player sample;
    static final Map<String,Map<Integer,Integer>> equipment=new TreeMap<>();
    static final Set<String> ambiguous=new TreeSet<>();
    static int assertions,comparisons,conflicts;
    static void require(boolean result,String test){assertions++;if(!result)throw new AssertionError(test);}
    static void equipment()throws Exception{
        Pattern r=Pattern.compile("\\{([0-9]+),([0-9]+)\\}");
        try(BufferedReader in=Files.newBufferedReader(cacheRoot.resolveSibling("configs").resolve("item_configs.json"))){
            String line,name="";
            while((line=in.readLine())!=null){
                line=line.trim();
                if(line.startsWith("\"name\": \""))name=clean(line.split("\"")[3]);
                if(!line.startsWith("\"requirements\": \""))continue;
                Matcher m=r.matcher(line);
                Map<Integer,Integer> gate=new TreeMap<>();
                while(m.find())gate.put(Integer.parseInt(m.group(1)),Integer.parseInt(m.group(2)));
                if(gate.isEmpty())continue;
                Map<Integer,Integer> prev=equipment.putIfAbsent(name,gate);
                if(prev!=null&&!gate.equals(prev))ambiguous.add(name);
            }
        }
        ItemDefinition maul=new ItemDefinition();
        Map<Integer,Integer> req=equipment.get("granite maul");
        maul.getHandlers().put("requirements",req);
        require(req.size()==2&&req.get(0)==50&&req.get(2)==50,"maul rule");
        for(int a:new int[]{49,50})for(int s:new int[]{49,50}){
            sample.getSkills().setStaticLevel(0,a);sample.getSkills().setStaticLevel(2,s);
            require(maul.hasRequirement(sample,false,false)==(a==50&&s==50),"maul eligibility "+a+"/"+s);
        }
        System.out.println("PASS real ItemDefinition.hasRequirement on Granite maul. 49/49, 49/50, 50/49 denied. 50/50 allowed.");
    }
    static void quests(){
        local.quest.AutoCompletedQuest.install();
        QuestRepository repository=sample.getQuestRepository();
        content.region.misthalin.varrock.quest.dragonslayer.DragonSlayer dragon=new content.region.misthalin.varrock.quest.dragonslayer.DragonSlayer();
        QuestRepository.getQuests().put(Quests.DRAGON_SLAYER,dragon);
        QuestReq dr=new QuestReq(QuestRequirements.DRAGON_SLAYER,100);
        for(int stage:new int[]{0,99,100}){
            repository.getQuestList().put(dragon.getIndex(),stage);
            require(dr.evaluate(sample).getFirst()==(stage==100),"Dragon Slayer stage "+stage);
        }
        QuestReq mm=new QuestReq(QuestRequirements.MONKEY,100);
        require(mm.evaluate(sample).getFirst(),"Monkey Madness rule");
        // Keep a genuinely incomplete playable quest during the guide checks.
        repository.getQuestList().put(dragon.getIndex(),99);
        require(!dr.evaluate(sample).getFirst(),"Dragon Slayer still incomplete for guide");
        System.out.println("PASS real QuestReq Dragon Slayer gate rejects stages 0/99, accepts 100. AutoCompletedQuest supplies Monkey Madness at stage 100.");
    }
    // Check the original guide's notes against the registered server quests. Do not use
    // Guide.CREDITED to derive expected names or infer player access from a level.
    static String autoReference(String text,Set<String> autoNames){
        int after=text.indexOf("after ");
        if(after<0)return null;
        String gate=" "+clean(text.substring(after))+" ";
        for(String q:autoNames)if(!q.isEmpty()&&gate.contains(" "+q+" "))return q;
        return null;
    }
    static void verifyNotes(Set<String> autoNames){
        int notices=0,conditions=0,credited=0,active=0,automatic=0,checkedRows=0,pages=0;
        boolean stock=Guide.matchRules(cacheRoot.resolveSibling("configs").resolve("item_configs.json"));
        require(stock,"expected item configuration");
        Set<String> seen=new TreeSet<>();
        for(int config=1;config<=24;config++){
            load(config,0);
            List<Integer> visible=new ArrayList<>();
            for(int i=10;i<=25;i++)if(!page[i].hidden&&!page[i].text.toString().isEmpty())visible.add(i-10);
            for(int sub:visible){
                load(config,sub);
                String at=config+"."+sub;
                pages++;
                Guide shown=new Guide();
                V4.paired=false;Guide.rulesKnown=stock;
                shown.attach(page[7],config,sub);
                require(shown.credits.isEmpty(),"unpaired quest note "+at);
                shown.clear();
                V4.paired=true;Guide.rulesKnown=false;
                shown.attach(page[7],config,sub);
                require(shown.credits.isEmpty(),"unknown configuration quest note "+at);
                shown.clear();
                Guide.rulesKnown=stock;
                shown.attach(page[7],config,sub);
                int req=0,matching=0;
                for(Component c:page[7].createdComponents){
                    if(c==null||c.hidden||c.type!=4||c.text==null)continue;
                    String text=c.text.toString().trim();
                    if(c.baseX==0){req=text.matches("[0-9]{1,2}")?Integer.parseInt(text):0;continue;}
                    if(req==0)continue;
                    checkedRows++;
                    String expected=autoReference(text,autoNames);
                    String note=shown.credits.get(c.baseY);
                    require(java.util.Objects.equals(expected,note),"credited quest mismatch "+at+" "+text+" expected "+expected+" actual "+note);
                    if(text.startsWith("Members:"))notices++;
                    if(text.contains("after ")){
                        conditions++;
                        require(shown.description(c.baseY).equals(text.replaceAll("<[^>]+>"," ").replaceAll("\\s+"," ").trim()),"lost condition "+at);
                    }
                    if(expected!=null){matching++;credited++;seen.add(expected);}
                    if(text.contains("Dragon Slayer")){
                        active++;require(note==null,"active quest treated as automatic "+text);
                    }
                    if(text.contains("Monkey Madness")){
                        automatic++;require("monkey madness".equals(note),"automatic quest omitted "+text);
                    }
                }
                require(shown.credits.size()==matching,"extra quest indicator "+at+" "+shown.credits);
                shown.leave();
                require(shown.credits.isEmpty(),"quest notes survived guide close "+at);
            }
        }
        require(pages==197&&checkedRows==2974,"guide coverage "+pages+"/"+checkedRows);
        require(notices==739&&conditions==250&&credited==125&&seen.size()==38,"quest and membership coverage");
        require(active>0&&automatic>0,"missing playable or automatic quest exemplar");
        System.out.printf("PASS %d installed guide sections, %d descriptions, %d member notices. Of %d after-conditions, %d received automatic quest notes for %d registered quests and %d did not.%n",pages,checkedRows,notices,conditions,credited,seen.size(),conditions-credited);
        System.out.printf("PASS Dragon Slayer (incomplete, rows checked %d) and Monkey Madness (already credited, rows checked %d). Unpaired, unknown configuration and closed guides had no automatic quest notes.%n",active,automatic);
        System.out.println("These checks exercise native guide data and client row annotations. They do not prove entry into every activity or character-specific eligibility.");
    }
    static void test(int config,PrintWriter csv){
        int sub=sectionsByGuide[config];
        int skill=GUIDE[config];
        load(config,sub);
        String skillName=page[6].text.toString(),key=names[config];
        Map<String,Integer> nativeRules=gameRules.get(config<<8|sub);
        require(nativeRules!=null&&nativeRules.get(key)!=null,"rule "+key+" "+nativeRules);
        int level=nativeRules.get(key);
        String found="";
        int sectionY=-1,req=0;
        for(Component c:page[7].createdComponents){
            if(c==null||c.hidden||c.type!=4||c.text==null)continue;
            String text=c.text.toString().trim();
            if(c.baseX==0)req=text.matches("\\d{1,2}")?Integer.parseInt(text):0;
            else if(req==level&&(clean(text).equals(key)||clean(text).startsWith(key+" "))){
                found=text.replaceAll("<[^>]+>"," ").replaceAll("\\s+"," ");sectionY=c.baseY;break;
            }
        }
        require(level>1&&!found.isEmpty(),skillName+" row "+key);
        Guide g=new Guide();
        SkillReq gate=new SkillReq(skill,level,false);
        sample.getSkills().setStaticLevel(skill,level-1);
        require(!gate.evaluate(sample).getFirst(),"deny below "+skillName);
        progress.xp[skill]=threshold(level)-1;
        g.attach(page[7],config,sub);
        require(g.upcoming==level&&g.next<=sectionY,"next "+skillName);
        progress.xp[skill]=threshold(level);
        sample.getSkills().setStaticLevel(skill,level);
        require(gate.evaluate(sample).getFirst(),"allow at "+skillName);
        g.attach(page[7],config,sub);
        require(g.currentRequirement==level&&g.prior<=sectionY,"current "+skillName);
        String row=g.description(sectionY);
        require(row.equals(found),"description "+skillName+" "+row+" / "+found);
        csv.printf("%s,%d,%d,\"%s\",%d,%d,denied,met,pass%n",skillName,config,sub,found.replace("\"","\"\""),level,level-1);
    }
    static void extra(){
        System.out.println("Unmodified CS2 baseline before paired guide overrides. See RequirementCheck.log for the installed equipment corrections.");
        int questRows=0,gateLabels=0,members=0,virtual=0;
        Set<String> autoNames=new TreeSet<>(),matched=new TreeSet<>();
        QuestRepository.getQuests().forEach((q,entry)->{
            if(entry instanceof local.quest.AutoCompletedQuest)autoNames.add(clean(q.getQuestName()));
        });
        for(int config=1;config<=24;config++){
            load(config,0);List<Integer> visible=new ArrayList<>();
            for(int i=10;i<=25;i++)if(!page[i].hidden&&!page[i].text.toString().isEmpty())visible.add(i-10);
            for(int sub:visible){
                load(config,sub);
                int req=0;
                for(Component c:page[7].createdComponents){
                    if(c==null||c.hidden||c.type!=4||c.text==null)continue;
                    String text=c.text.toString().trim();
                    if(c.baseX==0){req=text.matches("\\d{1,2}")?Integer.parseInt(text):0;continue;}
                    if(req==0)continue;
                    String key=clean(text.split("<br>|\\(")[0]);
                    if(text.startsWith("Members:"))members++;
                    int after=text.indexOf("after ");
                    if(after>=0){
                        gateLabels++;
                        String gate=" "+clean(text.substring(after))+" ";
                        for(String q:autoNames)if(!q.isEmpty()&&gate.contains(" "+q+" ")){
                            virtual++;matched.add(q);break;
                        }
                    }
                    if(config<=5&&!ambiguous.contains(key)&&equipment.containsKey(key)&&equipment.get(key).containsKey(GUIDE[config])){
                        comparisons++;
                        int need=equipment.get(key).get(GUIDE[config]);
                        if(req!=need){conflicts++;System.out.printf("REVIEW %d.%d %s, cache %d config %d%n",config,sub,key,req,need);}
                    }
                    if(text.contains("Dragon Slayer")||text.contains("Monkey Madness")){
                        questRows++;
                        if(questRows<10)System.out.printf("LABEL %d.%d %d %s%n",config,sub,req,text);
                    }
                }
            }
        }
        System.out.printf("Quest label examples %d, additional equipment comparisons %d, differences %d%n",questRows,comparisons,conflicts);
        System.out.printf("Preserved %d membership labels and %d after-conditions. %d refer by name to %d auto-completed quests.%n",members,gateLabels,virtual,matched.size());
        System.out.println("Automatic quest references "+matched);
        verifyNotes(autoNames);
    }
    public static void main(String[] args)throws Exception{
        cacheRoot=Path.of(args[0]);
        sample=new core.game.node.entity.player.Player(new PlayerDetails("GuideSample"));
        equipment();quests();
        try(V4SkillCache widgets=new V4SkillCache(args[0],3);
            V4SkillCache sprites=new V4SkillCache(args[0],8);
            V4SkillCache scripts=new V4SkillCache(args[0],12);
            V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache enums=new V4SkillCache(args[0],17);
            V4SkillCache vars=new V4SkillCache(args[0],22);
            V4SkillCache items=new V4SkillCache(args[0],19)){
            client.js5Archive12=scripts.js;
            client.js5Archive13=fonts.js;
            client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,widgets.js,null);
            EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
            ObjTypeList.archive=items.js;
            page=InterfaceList.components[499]=widgets.components(499);
            for(Component c:page)if(c!=null){c.x=c.baseX;c.y=c.baseY;c.width=c.baseWidth;c.height=c.baseHeight;}
            inspect();
            V4.paired=true;
            Guide.rulesKnown=Guide.matchRules(cacheRoot.resolveSibling("configs").resolve("item_configs.json"));
            require(Guide.rulesKnown,"verified paired rules for sampled rows");
            try(PrintWriter out=new PrintWriter("C07.csv","UTF-8")){
                out.println("Skill,Guide,Section,Native label,Required level,Lower level,SkillReq below,SkillReq at level,V4 navigation");
                for(int index=1;index<=24;index++)test(index,out);
            }
            V4.paired=false;
            Guide.rulesKnown=false;
            extra();
            System.out.println("PASS "+assertions+" additional eligibility and navigation checks.");
        }
    }
}
