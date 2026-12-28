package rt4;

import java.nio.file.*;
import java.io.*;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
import static rt4.V4GuideAuditTest.*;
import static rt4.V4Skills.*;
import core.cache.def.impl.ItemDefinition;
import core.game.system.config.ItemConfigParser;
import core.game.node.entity.player.info.PlayerDetails;

public final class RequirementCheck {
    static core.game.node.entity.player.Player actor;
    static int checked,overlap,fixed,supplementary;
    static int[] ids={11061,4158,10547,10548,10549,10550};
    static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);}
    static void definitions()throws Exception{
        Path out=Path.of("fixture").toAbsolutePath();
        Files.createDirectories(out);
        StringBuilder records=new StringBuilder("[");
        try(BufferedReader in=Files.newBufferedReader(cacheRoot.resolveSibling("configs").resolve("item_configs.json"))){
            String line;int id=-1;boolean equip=false;String req=null,name="";
            while((line=in.readLine())!=null){
                String field=line.trim();
                if(field.startsWith("\"id\": \"")){id=Integer.parseInt(field.split("\"")[3]);equip=false;req=null;}
                if(field.startsWith("\"equipment_slot\": \""))equip=true;
                if(field.startsWith("\"name\": \""))name=field.split("\"")[3];
                if(field.startsWith("\"requirements\": \""))req=field.split("\"")[3];
                if(!field.startsWith("}")||!equip||req==null)continue;
                ItemDefinition def=new ItemDefinition();def.setId(id);def.setName(name);
                ItemDefinition.getDefinitions().put(id,def);
                if(records.length()>1)records.append(",");
                records.append("{\"id\":\"").append(id).append("\",\"requirements\":\"").append(req).append("\"}");
            }
        }
        Files.writeString(out.resolve("item_configs.json"),records.append("]"));
        core.ServerConstants.Companion.setCONFIG_PATH(out.toString()+File.separator);
        ItemConfigParser parser=new ItemConfigParser();parser.load();parser.getReader().close();
        for(int id:ids){
           ItemDefinition def=ItemDefinition.getDefinitions().get(id);
           Map<Integer,Integer> gates=def.getConfiguration("requirements");
           check(gates!=null&&!gates.isEmpty(),"parsed requirements "+id);
           System.out.printf("ITEM %d %s%n",id,gates);
        }
    }
    static int inspectEquipment(int config,int sub,boolean adjusted){
        int wrong=0;
        Component[] rows=page[7].createdComponents;
        for(int i=0;i+2<rows.length;i++){
            Component lvl=rows[i],icon=rows[i+1],name=rows[i+2];
            if(lvl==null||icon==null||name==null||lvl.type!=4||lvl.baseX!=0||lvl.hidden||icon.type!=5||icon.objId<=0||lvl.baseY!=icon.baseY||name.baseY!=lvl.baseY)continue;
            if(!lvl.text.toString().matches("[0-9]{1,2}"))continue;
            int skill=GUIDE[config],id=icon.objId,n=Integer.parseInt(lvl.text.toString());
            ItemDefinition d=ItemDefinition.getDefinitions().get(id);
            if(d==null||!clean(name.text.toString().split("<br>|\\(")[0]).equals(clean(d.getName())))continue;
            Map<Integer,Integer> gates=d.getConfiguration("requirements");
            if(gates==null||!gates.containsKey(skill))continue;
            int need=gates.get(skill);
            for(int stat:gates.keySet())if(stat>=0&&stat<24)actor.getSkills().setStaticLevel(stat,gates.get(stat));
            actor.getSkills().setStaticLevel(skill,need-1);
            check(!d.hasRequirement(actor,true,false),"below-level "+id);
            actor.getSkills().setStaticLevel(skill,need);
            check(d.hasRequirement(actor,true,false),"exact-level "+id);
            checked++;
            if(n!=need){
                wrong++;
                System.out.printf("CONFLICT %d.%d %d %s native=%d rule=%d%n",config,sub,id,name.text,n,need);
            }
            if(adjusted&&(id==11061||id==4158||id>=10547&&id<=10550)){
               requireText(name,skill,id);
               for(int other:gates.keySet())if(other!=skill){
                   actor.getSkills().setStaticLevel(other,gates.get(other)-1);
                   check(!d.hasRequirement(actor,true,false),"secondary one below "+id);
                   actor.getSkills().setStaticLevel(other,gates.get(other));
                   check(d.hasRequirement(actor,true,false),"secondary level "+id);
                   supplementary++;
               }
               Guide state=new Guide();
               progress.xp[skill]=threshold(need)-1;
               state.attach(page[7],config,sub);
               check(state.upcoming==need&&state.next<=lvl.baseY,"incorrect upcoming "+id);
               progress.xp[skill]=threshold(need);
               state.attach(page[7],config,sub);
               check(state.currentRequirement==need&&state.prior<=lvl.baseY,"wrong tier "+id);
               System.out.printf("MATCH %d.%d %d level %d %s%n",config,sub,id,n,name.text);
               fixed++;
            }
        }
        return wrong;
    }
    static void requireText(Component name,int skill,int id){
        String s=name.text.toString();
        if(id==11061)check(s.contains(skill==0?"15 Prayer":"25 Attack")&&s.contains("Another Slice of H.A.M."),"mace quest and second stat");
        if(id==4158)check(s.contains(skill==0?"50 Slayer":"55 Attack"),"spear second stat");
        if(skill==0||skill==1)check(s.startsWith("Members:"),"native membership");
    }
    static String fingerprint(){
        StringBuilder out=new StringBuilder();
        for(Component c:page[7].createdComponents)if(c!=null)out.append(c.baseY).append('/').append(c.text).append('/').append(c.objId).append(';');
        return out.toString();
    }
    static void geometry(){
        Component[] cells=page[7].createdComponents;
        java.util.TreeMap<Integer,Integer> order=new java.util.TreeMap<>();
        for(int i=0;i+2<cells.length;i++){
            Component level=cells[i],icon=cells[i+1],desc=cells[i+2];
            if(level==null||level.baseX!=0||level.hidden||level.type!=4||level.text==null||!level.text.toString().matches("[0-9]{1,2}"))continue;
            check(icon.baseY==level.baseY&&desc.baseY==level.baseY,"split row");
            check(order.put(level.baseY,Integer.parseInt(level.text.toString()))==null,"overlap");
        }
        int y=-40,prior=0;
        for(Map.Entry<Integer,Integer> entry:order.entrySet()){
            check(entry.getKey()>=y+32,"row height");
            check(entry.getValue()>=prior,"order "+entry);
            prior=entry.getValue();y=entry.getKey();
        }
    }
    static void survey(){
        int errors=0,after=0,pages=0;
        for(int config:new int[]{1,2,3,4,5,7,20}){
            load(config,0);java.util.List<Integer> visible=new java.util.ArrayList<>();
            for(int i=10;i<=25;i++)if(!page[i].hidden&&!page[i].text.toString().isEmpty())visible.add(i-10);
            for(int sub:visible){
                load(config,sub);
                int old=inspectEquipment(config,sub,false);
                errors+=old;
                String before=fingerprint();
                V4.paired=false;
                Guide.correctEquipment(page[7].createdComponents,config,sub);
                check(before.equals(fingerprint()),"unpaired altered");
                V4.paired=true;
                Guide.correctEquipment(page[7].createdComponents,config,sub);
                String corrected=fingerprint();
                check((old==0)==before.equals(corrected),"only known conflicts changed");
                Guide.correctEquipment(page[7].createdComponents,config,sub);
                check(corrected.equals(fingerprint()),"applied twice");
                if(old!=0){geometry();pages++;}
                after+=inspectEquipment(config,sub,true);
            }
        }
        check(errors==8&&after==0&&fixed==8&&pages==4&&supplementary==4,"expected corrections");
        System.out.printf("PASS %d direct equipment rows compared twice. Before %d mismatches. After %d. %d pages corrected, %d companion stats retested. Native order, eligibility levels and labels checked. Unpaired pages unchanged.%n",checked/2,errors,after,pages,supplementary);
    }
    public static void main(String[]args)throws Exception{
        cacheRoot=Path.of(args[0]);
        actor=new core.game.node.entity.player.Player(new PlayerDetails("Example"));
        definitions();
        V4.paired=true;
        Guide.rulesKnown=Guide.matchRules(cacheRoot.resolveSibling("configs").resolve("item_configs.json"));
        check(Guide.rulesKnown,"Stock rules recognized");
        check(!Guide.matchRules(Path.of("fixture/item_configs.json")),"Custom rules skipped");
        check(Guide.credited("Training (after Monkey Madness)")!=null,"Automatic quest missing");
        check(Guide.credited("Training (after Dragon Slayer)")==null,"Active quest mislabelled");
        try(V4SkillCache widgets=new V4SkillCache(args[0],3);
            V4SkillCache sprites=new V4SkillCache(args[0],8);
            V4SkillCache scripts=new V4SkillCache(args[0],12);
            V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache enums=new V4SkillCache(args[0],17);
            V4SkillCache vars=new V4SkillCache(args[0],22);
            V4SkillCache items=new V4SkillCache(args[0],19)){
            client.js5Archive12=scripts.js;client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,widgets.js,null);EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
            ObjTypeList.archive=items.js; page=InterfaceList.components[499]=widgets.components(499);
            for(Component c:page)if(c!=null){c.x=c.baseX;c.y=c.baseY;c.width=c.baseWidth;c.height=c.baseHeight;}
            survey();
        }
    }
}
