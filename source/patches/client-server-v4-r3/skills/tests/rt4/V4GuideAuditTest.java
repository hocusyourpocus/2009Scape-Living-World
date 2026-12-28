package rt4;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static rt4.V4Skills.*;

/** Render native guide scripts for every visible section and verify their navigation. */
public final class V4GuideAuditTest {
    static Component[] page;
    static int checks;
    static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    static void load(int config,int sub){
        VarbitType section=VarbitTypeList.get(3289);
        VarpDomain.activeVarps[965]=config | sub<<section.startBit;
        HookRequest run=new HookRequest();run.source=page[7];run.arguments=page[7].onVarpTransmit;
        ScriptRunner.run(500000,run);
    }
    static int sections,rows,tiers,restrictions,compared;
    static String clean(String label){
        return label.toLowerCase(java.util.Locale.ENGLISH).replaceAll("<[^>]+>"," ").replaceAll("[^a-z0-9]+"," ").trim().replaceFirst("^members ","");
    }
    static final java.util.Map<Integer,java.util.Map<String,Integer>> gameRules=new java.util.HashMap<>();
    static Path cacheRoot;
    static void add(int config,int section,String label,int required){
        gameRules.computeIfAbsent((config<<8)|section,k->new java.util.HashMap<>()).put(clean(label),required);
    }
    static int itemLevel(String text,int skill){
        Matcher req=Pattern.compile("\\{"+skill+",([0-9]+)\\}").matcher(text);
        if(!req.find())throw new AssertionError("Missing equipment stat "+skill);
        return Integer.parseInt(req.group(1));
    }
    static int comparison(String code,String marker){
        Matcher match=Pattern.compile(marker+"\\s+\\d+: bipush\\s+(\\d+)").matcher(code);
        if(!match.find())throw new AssertionError("Missing game guard "+marker);
        return Integer.parseInt(match.group(1));
    }
    static void remainingTables()throws Exception{
        Path items=cacheRoot.resolveSibling("configs").resolve("item_configs.json");
        try(java.io.BufferedReader in=Files.newBufferedReader(items)){
            String line,item="";
            while((line=in.readLine())!=null){
                String field=line.trim();
                if(field.startsWith("\"name\": \""))item=field.split("\"")[3];
                if(!field.startsWith("\"requirements\": \""))continue;
                switch(item){
                    case "Rune scimitar":add(1,7,item,itemLevel(field,0));break;
                    case "Granite maul":
                        int other=itemLevel(field,0),strength=itemLevel(field,2);
                        add(2,0,"Granite maul with "+other+" Attack",strength);
                        add(1,10,"Granite maul with "+strength+" Strength",other);
                        break;
                    case "Oak shortbow":add(3,0,"Oak bow",itemLevel(field,4));break;
                    case "Rune platelegs":add(5,7,item,itemLevel(field,1));break;
                }
            }
        }
        // Read the actual 1.4 method guards for entries with no public rule table.
        // javap reads class files only. It never instantiates the game plugins.
        Process inspector=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","javap.exe").toString(),
            "-J-XX:ActiveProcessorCount=1","-J-XX:-UsePerfData","-J-Xmx64m","-p","-c",
            "-classpath",System.getProperty("java.class.path"),
            "content.global.skill.magic.modern.FireSpell",
            "content.region.asgarnia.trollheim.handlers.gwd.GodwarsMapzone",
            "content.global.skill.agility.WildernessCourse").redirectErrorStream(true).start();
        String code=new String(inspector.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        check(inspector.waitFor()==0,"inspect game requirements");
        String[] body=code.split("Compiled from ");
        check(body.length==4,"three 1.4 plugin classes");
        add(4,0,"Fire Strike",comparison(body[1],"SpellType\\.STRIKE:[^\\r\\n]+"));
        String ice=body[2].split("private void handleIceBridge")[1];
        check(ice.contains("You need 70 Hitpoints to cross this bridge."),"Hitpoints gate");
        add(6,1,"Zamorak's Fortress in the God Wars Dungeon",comparison(ice,"Skills\\.getStaticLevel:\\(I\\)I"));
        add(8,0,"Wilderness Agility Course",comparison(body[3],"bipush\\s+16\\s+\\d+: invokevirtual[^\\r\\n]*Skills\\.getLevel:\\(I\\)I"));
        add(7,0,"Sharp Eye",core.game.node.entity.player.link.prayer.PrayerType.SHARP_EYE.getLevel());
        add(11,5,"Cut sapphire",content.global.skill.crafting.gem.Gems.SAPPHIRE.getLevel());
        add(18,0,"Oak tree",content.global.skill.gather.woodcutting.WoodcuttingNode.OAK_TREE_1.getLevel());
        add(20,1,"Banshee",content.global.skill.slayer.Tasks.BANSHEE.levelReq);
        add(22,0,"Kitchen",content.global.skill.construction.RoomProperties.KITCHEN.getLevel());
        add(23,0,"Set a box trap",content.global.skill.hunter.Traps.BOX_TRAP.getSettings().getLevel());
    }
    static void rules(int config,int sub,String type,String getter,String suffix,String... chosen)throws Exception{
        Class<?> definition=Class.forName("content.global.skill."+type);
        java.util.Map<String,Integer> rules=gameRules.computeIfAbsent((config<<8)|sub,k->new java.util.HashMap<>());
        for(Object item:definition.getEnumConstants()){
            String name=((Enum<?>)item).name();
            if(chosen.length>0 && !Arrays.asList(chosen).contains(name))continue;
            int level=(int)(getter.startsWith("get") ?
                definition.getMethod(getter).invoke(item):definition.getField(getter).get(item));
            String key=clean(name.replaceFirst(suffix+"$",""));
            if(!key.isEmpty() && level>=1 && level<=99)rules.put(key,level);
        }
    }
    static void tables()throws Exception{
        rules(15,1,"fishing.Fish","getLevel","","CRAYFISH","SHRIMP","TROUT","LOBSTER","TUNA","SWORD FISH","SALMON","SHARK","SARDINE","HERRING","ANCHOVIES","MACKEREL","MONKFISH");
        rules(16,0,"cooking.CookableItems","level","","CRAYFISH","SHRIMP","TROUT","LOBSTER","TUNA","SALMON","SHARK","SARDINE","HERRING","ANCHOVIES","MACKEREL","MONKFISH");
        rules(17,0,"firemaking.Log","getLevel","","OAK","WILLOW","TEAK","MAPLE","MAHOGANY","YEW","MAGIC");
        rules(14,0,"smithing.smelting.Bar","getLevel","");
        rules(12,0,"runecrafting.Rune","getLevel","","AIR","MIND","WATER","EARTH","FIRE","BODY","COSMIC","CHAOS","ASTRAL","NATURE","LAW","DEATH","BLOOD");
        rules(9,1,"herblore.Herbs","getLevel","");
        rules(10,0,"thieving.Pickpockets","getRequiredLevel","","FARMER","MASTER_FARMER","CAVE_GOBLIN","ROGUE","WARRIOR","ELF","KNIGHT");
        rules(19,0,"fletching.arrow.ArrowCraftInfo","getLevel","_ARROW");
        rules(24,0,"summoning.SummoningPouch","getLevelRequired","_POUCH");
        rules(21,0,"farming.Plantable","getRequiredLevel","_SEED","POTATO_SEED","ONION_SEED","CABBAGE_SEED","TOMATO_SEED","SWEETCORN_SEED","STRAWBERRY_SEED","WATERMELON_SEED");
        rules(13,0,"gather.mining.MiningNode","getLevel","_ORE_0","COPPER_ORE_0","TIN_ORE_0","IRON_ORE_0","SILVER_ORE_0","GOLD_ORE_0","MITHRIL_ORE_0","ADAMANTITE_ORE_0","RUNITE_ORE_0");
    }
    static void inspect()throws Exception{
        tables();
        remainingTables();
        for(int config=1;config<=24;config++){
            load(config,0);
            String name=page[6].text.toString();
            List<Integer> visible=new ArrayList<>();
            for(int i=10;i<=25;i++)if(!page[i].hidden&&!page[i].text.toString().isEmpty())visible.add(i-10);
            check(!visible.isEmpty(),"no sections for "+name);
            int before=compared;
            String example=null;
            for(int sub:visible){
                load(config,sub);sections++;
                check(page[6].text.toString().equals(name),"skill title "+config+"."+sub);
                java.util.TreeMap<Integer,Integer> levels=new java.util.TreeMap<>();
                java.util.Map<Integer,String> descriptions=new java.util.HashMap<>();
                int requirement=0;
                check(page[7].createdComponents!=null,"empty guide "+config+"."+sub);
                for(Component c:page[7].createdComponents){
                    if(c==null||c.hidden||c.type!=4||c.text==null)continue;
                    String text=c.text.toString().trim();
                    if(c.baseX==0){
                        requirement=text.matches("[0-9]{1,2}")?Integer.parseInt(text):0;
                        if(requirement>0){levels.putIfAbsent(requirement,c.baseY);rows++;}
                    }else if(requirement>0){
                        descriptions.putIfAbsent(c.baseY,text.replaceAll("<[^>]+>"," ").replaceAll("\\s+"," ").trim());
                        if(text.startsWith("Members:"))restrictions++;
                        java.util.Map<String,Integer> named=gameRules.get((config<<8)|sub);
                        if(named==null)continue;
                        String label=clean(text),best=null;
                        for(String key:named.keySet())if((label.equals(key)||label.startsWith(key+" "))&&(best==null||best.length()<key.length()))best=key;
                        // Pyre logs and brutal arrows have different requirements
                        // from the ordinary logs and arrows with the same prefix.
                        if(best!=null && !label.contains(" pyre ") && !label.contains(" brutal ")){
                            compared++;
                            if(example==null||example.endsWith(" level 1"))
                                example=best+" level "+requirement;
                            check(named.get(best)==requirement,"Rule mismatch "+name+" "+label+" native "+requirement+" server "+named.get(best));
                        }
                    }
                }
                int skill=GUIDE[config];
                Guide state=new Guide();
                for(int level:levels.keySet()){
                    tiers++;
                    if(level>1){
                        progress.xp[skill]=threshold(level)-1;
                        state.attach(page[7],config,sub);
                        check(state.next==levels.get(level),"upcoming row "+name+"."+sub+" level "+level);
                        check(state.upcoming==level,"next level");
                        check(state.nextName.equals(descriptions.get(state.next))&&!state.nextName.isEmpty(),"full upcoming description "+name+"."+sub+" level "+level);
                    }
                    progress.xp[skill]=threshold(level);
                    state.attach(page[7],config,sub);
                    check(state.prior==levels.get(level),"current row "+name+"."+sub+" level "+level);
                    check(state.currentRequirement==level,"preview level");
                    check(state.currentName.equals(descriptions.get(state.prior))&&!state.currentName.isEmpty(),"full current description "+name+"."+sub+" level "+level);
                    state.jump(false);
                    check(page[7].scrollY>=0&&page[7].scrollY<=state.limit(),"scroll range");
                }
            }
            check(compared>before,"No applicable server rule for "+name);
            System.out.printf("%s %d sections, %d rule comparisons including %s%n",name,visible.size(),compared-before,example);
        }
        check(sections==197 && rows>=2900 && tiers>=1800 && restrictions>700 && compared>=170,"all cache sections and representative rules covered");
        System.out.printf("PASS C07/C08 %d pages, %d rows, %d tiers, %d restriction labels, %d rule comparisons%n",sections,rows,tiers,restrictions,compared);
        System.out.println("PASS "+checks+" guide assertions");
    }
    public static void main(String[] args)throws Exception{
        cacheRoot=Path.of(args[0]);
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
        }
    }
}
