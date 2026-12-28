package rt4;
import static rt4.InterfaceList.*;
/** Keep the native action index and native default. Only oversized menus get a new viewport. */
public final class V4Menu {
 static int count,top,rows,width,height;
 static Target[] items;
 // A server dialogue can attach after the menu is painted. Preserve ordinary
 // chat and widget options while withholding world interactions behind it.
 static boolean dialogue(){
  HashTable open=openInterfaces;
  if(open==null)return false;
  for(Node bucket:open.nodes)for(Node n=bucket.nextNode;n!=bucket&&n!=null;n=n.nextNode){
   if(!(n instanceof ComponentPointer))continue;
   int slot=(int)n.key;
   if(slot==(752<<16|12)||slot==(752<<16|8)&&((ComponentPointer)n).interfaceId!=137)return true;
  }
  return false;
 }
 static final class Target {
  final int op,a,b;final long id;final Object entity;final String name;
  final NpcType npcType;
  final Component comp;final int item,qty;final boolean object;
  Target(int n){
   op=MiniMenu.actions[n]%2000;a=MiniMenu.intArgs1[n];b=MiniMenu.intArgs2[n];id=MiniMenu.keys[n];
   entity=entity();name=entity instanceof Player?String.valueOf(((Player)entity).username):"";
   npcType=entity instanceof Npc?((Npc)entity).type:null;
   object=op==46||op==42||op==1001||op==49||op==14||op==38||op==50;
   comp=component();item=item();qty=qty();
  }
  Object entity(){
   int i=(int)id;if(i<0)return null;
   switch(op){
    case 31:case 44:case 10:case 37:case 29:case 15:case 1:case 57:case 30:case 6:return i<PlayerList.players.length?PlayerList.players[i]:null;
    case 19:case 17:case 45:case 1007:case 4:case 2:case 26:case 16:return i<NpcList.npcs.length?NpcList.npcs[i]:null;
   }
   return null;
  }
  Component component(){
   if(b<65536||components==null||components.length<=b>>>16)return null;
   Component[] group=components[b>>>16];int i=b&65535;
   if(group==null||i>=group.length)return null;
   Component c=group[i];if(c==null)return null;
   if(a>=0&&c.createdComponents!=null&&a<c.createdComponents.length&&c.createdComponents[a]!=null)return c.createdComponents[a];
   return c;
  }
  int item(){return comp==null?-1:a>=0&&comp.objTypes!=null&&a<comp.objTypes.length?comp.objTypes[a]:comp.objId;}
  int qty(){return comp==null?-1:a>=0&&comp.objCounts!=null&&a<comp.objCounts.length?comp.objCounts[a]:comp.objCount;}
  boolean matches(int i){
   if(MiniMenu.keys[i]!=id||MiniMenu.actions[i]%2000!=op||MiniMenu.intArgs1[i]!=a||MiniMenu.intArgs2[i]!=b)return false;
   if(entity!=entity()||entity instanceof Player&&!name.equals(String.valueOf(((Player)entity).username)))return false;
   if(entity instanceof Npc&&(((Npc)entity).type!=npcType||npcType==null))return false;
   if((entity!=null||object||op==MiniMenu.WALK_HERE)&&dialogue())return false;
   if(comp!=component()||item()!=item||qty()!=qty)return false;
   if(object)try{return SceneGraph.isLocValid(Player.plane,a,b,id);}catch(RuntimeException e){return false;}
   return true;
  }
 }
 public static void snapshot(){
  if(!Cs1ScriptRunner.aBoolean108||MiniMenu.size<=0)return;
  count=MiniMenu.size;top=0;items=new Target[count];
  for(int i=0;i<count;i++)items[i]=new Target(i);
  width=GameShell.canvasWidth;height=GameShell.canvasHeight;rows=Math.min(count,Math.max(1,(height-26)/15));
  if(rows<count){anInt436=22+rows*15;anInt761=Math.max(165,anInt761);}
  anInt761=Math.min(width,anInt761);
  anInt4271=V4.clamp(anInt4271,0,Math.max(0,width-anInt761));anInt5138=V4.clamp(anInt5138,0,Math.max(0,height-anInt436));
 }
 static void cancel(){
  if(Cs1ScriptRunner.aBoolean108){Cs1ScriptRunner.aBoolean108=false;redrawScreen(anInt4271,anInt761,anInt5138,anInt436);}
  items=null;top=count=rows=0;
 }
 static void scroll(int d){if(Cs1ScriptRunner.aBoolean108)top=V4.clamp(top+d,0,count-rows);}
 static int index(int x,int y){
  int rel=y-anInt5138-19-(rows==count&&aBoolean298?4:0);
  if(x<=anInt4271||x>=anInt4271+anInt761||rel<0||rel>=rows*15)return -1;
  return count-1-top-rel/15;
 }
 public static boolean process(){
  if(!Cs1ScriptRunner.aBoolean108)return false;
  if(items==null)snapshot();
  if(count!=MiniMenu.size||width!=GameShell.canvasWidth||height!=GameShell.canvasHeight){cancel();return true;}
  if(Mouse.clickButton==1){
   int i=index(Mouse.clickX,Mouse.clickY);
   if(i>=0&&items[i].matches(i))MiniMenu.doAction(i);
   cancel();return true;
  }
  return false;
 }
 static void rect(int x,int y,int w,int h,int c){if(GlRenderer.enabled)GlRaster.fillRect(x,y,w,h,c);else SoftwareRaster.fillRect(x,y,w,h,c);}
 static void draw(){
  int x=anInt4271,y=anInt5138,w=anInt761,h=anInt436;rect(x,y,w,h,6116423);rect(x+1,y+1,w-2,16,0);
  Fonts.b12Full.renderLeft(JagString.of("Choose Option  "+(top+1)+"-"+(top+rows)+"/"+count),x+3,y+14,0xe1c186,-1);
  int selected=index(Mouse.lastMouseX,Mouse.lastMouseY);
  for(int r=0;r<rows;r++){int i=count-top-1-r;Fonts.b12Full.renderLeft(MiniMenu.getOp(i),x+3,y+31+15*r,i==selected?0xffff00:0xffffff,0);}
  forceRedrawScreen(x,y,h,w);
 }
 public static void drawA(){if(rows<count)draw();else MiniMenu.drawA();}
 public static void drawB(){if(rows<count)draw();else MiniMenu.drawB();}
}
