package rt4;
import java.util.*;
import java.awt.Rectangle;

/** Wrap the native chat components, keeping the message, sender and menu in one slot. */
public final class V4Text {
 static final int GROUP=137<<16,FIRST=58,LAST=157;
 static Component[] laid;
 private static Component[] lastChat;
 static final Row[] rows=new Row[100];
 static final ArrayList<Rectangle> spoken=new ArrayList<>();
 static int vx,vy,vw,vh,previousExtent,previousScroll,previousHeight,previousCount;
 static class Row {
  JagString source,paint;
  JagString[] parts;
  int width,lines,indent,y;
  Font font;
 }
 public static void reset(){
  // CS2 refreshes only the currently populated range on login. A late
  // message may already have replaced the source string since the last
  // rendered frame. Discard the old session's entire native text pool.
  if(lastChat!=null)for(int i=FIRST;i<=LAST;i++){
   Component t=lastChat[i];
   if(t==null||t.id!=GROUP+i||t.type!=4||t.overlayer!=GROUP+56)continue;
   t.text=JagString.EMPTY;t.optionBase=JagString.EMPTY;t.ops=null;t.height=0;t.y=t.baseY;
  }
  lastChat=null;
  moreSpeech=false;captions.clear();
  laid=null;Arrays.fill(rows,null);previousExtent=previousScroll=previousHeight=previousCount=0;spoken.clear();
  vx=vy=vw=vh=0;
 }
 public static void begin(){laid=null;}
 static int next(String s,int i){if(s.charAt(i)=='<'){int e=s.indexOf('>',i);if(e>=0)return e+1;}return i+1;}
 static int measure(Font font,String s){return font.getStringWidth(JagString.of(s));}
 // Give long runs a legal wrap point. The original JagString and chat history are immutable here.
 static JagString breakWords(Font font,JagString value,int width){
  String s=value.toString();StringBuilder out=new StringBuilder();int start=0;
  for(int i=0;i<s.length();){
   int n=next(s,i);if(s.charAt(i)==' '||s.startsWith("<br>",i)){out.append(s,start,n);start=n;}
   else if(i>start&&measure(font,s.substring(start,n))>width){out.append(s,start,i).append(' ');start=i;}
   i=n;
  }
  out.append(s,start,s.length());return out.length()==s.length()?value:JagString.of(out.toString());
 }
 static Font rowFont(Component c){
  if(c.font==495&&Fonts.p12Full!=null)return Fonts.p12Full;
  if(c.font==496&&Fonts.b12Full!=null)return Fonts.b12Full;
  if(c.font==494&&Fonts.p11Full!=null)return Fonts.p11Full;
  try{Font f=c.method491(Sprites.nameIcons);if(f!=null)return f;}catch(RuntimeException ignored){}
  return Fonts.p12Full;
 }
 // CS2 81 inserts the sender before a coloured body. Measure that exact prefix
 // in the native font, including rank icons. Leave system notices flush left.
 static int indent(Font f,Component c,int width){
  if(c.optionBase==null||c.optionBase.length()==0)return 0;
  String s=c.text.toString(),base=c.optionBase.toString();
  int start=base.lastIndexOf('>')+1;
  String name=base.substring(start).trim();
  if(name.isEmpty())return 0;
  int end=s.indexOf(name);
  if(end<0)return 0;
  end+=name.length();
  if(s.startsWith(": ",end))end+=2;
  else if(s.startsWith(" ",end))end++;
  else return 0;
  int px=measure(f,s.substring(0,end));
  return px<=width*2/3?px:0;
 }
 // Native rendering resets markup between draw calls. Carry active text styles
 // over hanging lines without repeating name icons or inserting visible spaces.
 static JagString[] parts(Font font,JagString paint,int width,int indent){
  JagString[] lines=new JagString[Math.max(2,paint.length()+1)];
  int count=font.splitParagraph(paint,new int[]{width,width-indent},lines);
  if(count<=1)return null;
  LinkedHashMap<String,String> active=new LinkedHashMap<>();
  for(int i=0;i<count;i++){
   String original=lines[i].toString();
   if(!active.isEmpty())lines[i]=JagString.of(String.join("",active.values())+original);
   for(int pos=original.indexOf('<');pos>=0;){
    int close=original.indexOf('>',pos+1);
    if(close<0)break;
    String tag=original.substring(pos+1,close);
    if(tag.equals("br"))active.clear();
    else if(tag.startsWith("/"))active.remove(tag.substring(1));
    else{
     int eq=tag.indexOf('=');
     String key=eq<0?tag:tag.substring(0,eq);
     if(key.equals("col")||key.equals("shad")||key.equals("str")||key.equals("u")||key.equals("trans"))
      active.put(key,original.substring(pos,close+1));
    }
    pos=original.indexOf('<',close+1);
   }
  }
  return Arrays.copyOf(lines,count);
 }
 static Row row(Component t,Font font,int width){
  Row r=new Row();r.source=t.text;r.paint=t.text;r.width=width;r.font=font;
  if(font.getStringWidth(t.text)>width){
   r.indent=indent(font,t,width);
   r.paint=breakWords(font,t.text,width-r.indent);
   if(r.indent!=0)r.parts=parts(font,r.paint,width,r.indent);
  }
  r.lines=r.parts!=null?r.parts.length:Math.max(1,font.getParagraphLineCount(r.paint,width));
  return r;
 }
 // Native CS2 31 sizes the thumb and CS2 157 moves its two end caps. A
 // reflow or jump changes the viewport after those scripts have finished.
 static void syncBar(Component area,Component bar){
  if(area==null||bar==null||bar.createdComponents==null||bar.createdComponents.length<4)return;
  Component[] parts=bar.createdComponents;
  Component thumb=parts[1],head=parts[2],foot=parts[3];
  int track=bar.height-32;
  if(thumb==null||head==null||foot==null||track<10||area.height<1)return;
  int range=Math.max(0,area.scrollMaxV-area.height);
  int size=range==0?track:Math.max(10,(int)((long)track*area.height/area.scrollMaxV));
  int offset=range==0?0:(int)((long)(track-size)*V4.clamp(area.scrollY,0,range)/range);
  int y=16+offset;
  if(thumb.y==y&&thumb.height==size&&head.y==y&&foot.y==y+size-5)return;
  thumb.height=thumb.baseHeight=size;
  thumb.y=thumb.baseY=head.y=head.baseY=y;
  foot.y=foot.baseY=y+size-5;
  if(bar.rectangle>=0&&bar.rectangle<InterfaceList.aBooleanArray100.length)InterfaceList.redraw(bar);
 }
 public static void layout(Component[] c){
  if(c==null||c==laid||c.length<=LAST||c[56]==null||c[56].id!=GROUP+56)return;
  laid=c;lastChat=c;
  Component scroll=c[56];
  int h=scroll.height,old=scroll.scrollMaxV,oldPos=scroll.scrollY;
  if(h<=0)return;
  // The native chat script resets its range and position before every arrival.
  // Use the last completed layout to preserve the reader's first visible message.
  boolean rewrite=previousExtent>0&&(old!=previousExtent||Chat.size!=previousCount);
  int pos=rewrite?previousScroll:oldPos;
  boolean bottom=previousExtent==0?oldPos>=old-h-2:pos>=previousExtent-previousHeight-2;
  Row anchor=null;int oldIndex=-1;
  if(!bottom)for(int i=0;i<rows.length;i++){
   Row r=rows[i];
   if(r!=null&&r.y<=pos&&pos<r.y+r.lines*14){anchor=r;oldIndex=i;break;}
  }
  int content=0;
  for(int i=FIRST;i<=LAST;i++){
   Component t=c[i];
   if(t==null||t.type!=4||t.overlayer!=GROUP+56||t.hidden||t.text==null||t.text.length()==0){
    rows[i-FIRST]=null;
    if(t!=null&&t.type==4&&t.overlayer==GROUP+56&&!t.hidden)t.height=0;
    continue;
   }
   Font font=rowFont(t);if(font==null){rows[i-FIRST]=null;continue;}
   Row r=rows[i-FIRST];int width=Math.max(32,t.width-1);
   if(r==null||r.source!=t.text||r.width!=width||r.font!=font){
    if(r!=null&&r.font==font&&r.width==width&&r.source.strEquals(t.text))r.source=t.text;
    else r=rows[i-FIRST]=row(t,font,width);
   }
   content+=r.lines*14;
  }
  int extent=Math.max(h,content),y=extent-content;
  int restored=pos,nearest=Integer.MAX_VALUE,delta=anchor==null?0:pos-anchor.y;
  for(int i=FIRST;i<=LAST;i++){
   Row r=rows[i-FIRST];if(r==null)continue;
   Component t=c[i];
   t.y=r.y=y;t.height=r.lines*14;
   if(anchor!=null&&anchor.source.strEquals(r.source)){
    int d=Math.abs(i-FIRST-oldIndex);
    if(d<nearest){nearest=d;restored=y+Math.min(t.height-1,delta);}
   }
   y+=t.height;
  }
  scroll.scrollMaxV=extent;
  scroll.scrollY=bottom?extent-h:V4.clamp(restored,0,extent-h);
  syncBar(scroll,c[57]);
  if(previousExtent!=extent||old!=extent||scroll.scrollY!=oldPos)InterfaceList.redraw(scroll);
  previousExtent=extent;previousScroll=scroll.scrollY;previousHeight=h;previousCount=Chat.size;
 }
 public static int draw(Font f,JagString text,int x,int y,int width,int height,int color,int shadow,int align,int valign,int pad,Component c){
  if(c.id>=GROUP+FIRST&&c.id<=GROUP+LAST){
   Row r=rows[c.id-GROUP-FIRST];
   if(r!=null&&r.source==c.text&&r.lines>1){
    if(r.parts==null)return f.drawInterfaceText(r.paint,x,y,r.width,height,color,shadow,align,0,14);
    for(int i=0;i<r.parts.length;i++){
     int inset=i==0?0:r.indent;
     f.drawInterfaceText(r.parts[i],x+inset,y+i*14,r.width-inset,14,color,shadow,0,0,14);
    }
    return r.parts.length;
   }
  }
  return f.drawInterfaceText(text,x,y,width,height,color,shadow,align,valign,pad);
 }
 public static void view(int x,int y,int w,int h){vx=x;vy=y;vw=w;vh=h;spoken.clear();moreSpeech=false;}
 static String[] pair(Font font,String s,int width){
  int total=measure(font,s);if(total<=width)return new String[]{s};
  int best=Integer.MAX_VALUE,at=0;
  for(int i=0;i<s.length();){
   i=next(s,i);if(i==s.length())break;
   int a=measure(font,s.substring(0,i).stripTrailing()),b=measure(font,s.substring(i).stripLeading());
   if(a>width||b>width)continue;
   int score=Math.abs(a-b)+(s.charAt(i)==' '||s.charAt(i-1)==' '?0:10000);
   if(score<best){best=score;at=i;}
  }
  if(at==0)return null;return new String[]{s.substring(0,at).stripTrailing(),s.substring(at).stripLeading()};
 }
 // Keep native history intact and use a complete notice instead of truncating
 // a sentence when even two full-width lines would be insufficient.
 private static String notice(Font f,int width,String full){
  if(measure(f,full)<=width)return full;
  if(measure(f,"See chat.")<=width)return "See chat.";
  return "Chat";
 }
 static String[] caption(Font f,String text,int cap,int allowed){
  if(allowed==1 && measure(f,text)<=cap)return new String[]{text};
  String[] lines=pair(f,text,Math.min(245,cap));
  if(lines==null)lines=pair(f,text,cap);
  if(lines!=null && lines.length<=allowed)return lines;
  return new String[]{notice(f,cap,"Full message in chat.")};
 }
 private static final class Caption {
  final Font font;
  final int cap,allowed;
  final JagString[] lines;
  int width;
  Caption(Font f,JagString text,int cap,int allowed){
   font=f;this.cap=cap;this.allowed=allowed;
   String[] parts=caption(f,text.toString(),cap,allowed);
   lines=new JagString[parts.length];
   for(int i=0;i<parts.length;i++){
    lines[i]=JagString.of(parts[i]);width=Math.max(width,f.getStringWidth(lines[i]));
   }
  }
 }
 private static final IdentityHashMap<JagString,Caption> captions=new IdentityHashMap<>();
 static boolean moreSpeech;
 private static boolean place(Rectangle r,int x,int y,int last,boolean above){
  r.x=x;r.y=y;
  Rectangle tracker=V4Skills.trackerBounds();
  for(int n=0;n<=spoken.size()+1 && r.y>=vy && r.y+r.height<=last;n++){
   if(tracker!=null&&tracker.intersects(r)){
    r.y=above?tracker.y-r.height-2:tracker.y+tracker.height+2;
    continue;
   }
   boolean free=true;
   for(Rectangle seen:spoken)if(r.intersects(seen)){
    r.y=above?seen.y-r.height-1:seen.y+seen.height+1;
    free=false;
    break;
   }
   if(free)return true;
  }
  return false;
 }
 private static boolean column(Rectangle rect,int x,int y,int bottom){
  return place(rect,x,y,bottom,true)||place(rect,x,y,bottom,false);
 }
 public static void say(Font f,JagString text,int x,int y,int color,int shadow){
  if(text==null||text.length()==0||vw<12||vh<8)return;
  int line=Math.max(14,f.lineHeight+2);
  int cap=Math.max(1,vw-10);
  int reserve=vh>=4*line?line+4:0;
  int bottom=vy+vh-reserve;
  int allowed=bottom-vy>=2*line+3?2:1;
  Caption item=captions.get(text);
  if(item==null||item.cap!=cap||item.allowed!=allowed||item.font!=f){
   if(captions.size()>=64)captions.clear();
   item=new Caption(f,text,cap,allowed);captions.put(text,item);
  }
  int h=line*item.lines.length;
  int center=V4.clamp(x,vx+5+item.width/2,vx+vw-5-(item.width+1)/2);
  int top=V4.clamp(y-h,vy,bottom-h-3);
  Rectangle r=new Rectangle(0,0,item.width+4,h+3);
  // Prefer the speaker's own column, search below as well as above, and
  // only use the free sides of the viewport when that column is full.
  boolean fits=column(r,center-item.width/2-2,top,bottom);
  if(!fits)fits=column(r,vx+2,top,bottom);
  if(!fits)fits=column(r,vx+vw-r.width-2,top,bottom);
  if(!fits){
   if(!moreSpeech){
    JagString message=JagString.of(notice(f,cap,"More in chat."));
    f.renderCenter(message,vx+vw/2,vy+vh-3,0xffdd88,0);
    moreSpeech=true;
   }
   return;
  }
  spoken.add(r);
  int baseline=r.y+line;
  for(JagString part:item.lines){
   f.renderCenter(part,r.x+2+item.width/2,baseline,color,shadow);
   baseline+=line;
  }
 }
}
