package rt4;
import static rt4.Purse16.*;
public class Settlement16{
 static int n;
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);n++;}
 static void run(boolean good, boolean legacyFirst){
  reset();
  long t=80*SECOND;
  Session s=new Session("test",null,++sequence);current=s;
  check(request(s,t)!=null,"fresh query");
  receive("LW16|P|75|75|OK|"+s.nonce,t+SECOND);
  check(post(s,new Transfer(false,"30",s),t+SECOND),"post");
  check(request(s,t+SECOND)!=null,"request sent");
  long after=good?45:75;
  if(legacyFirst)pouch(""+after,"OK","1");
  receive("LW16|P|"+after+"|75|OK|"+s.nonce,t+2*SECOND);
  if(!legacyFirst)pouch(""+after,"OK","1");
  String expected=s.caption;
  check(expected.startsWith(good?"Server balance matches":"Balance differs"),"first caption");
  System.out.println("settlement="+expected+" balance="+s.gp);
  check(s.nonce==0,"consumed request");
  check(request(s,t+2*SECOND+1)!=null,"prompt followup");
  check(request(s,t+2*SECOND+40_000_000)==null,"no duplicate query");
  System.out.println("after 40ms="+s.caption+" balance="+s.gp);
  boolean transientIssue=s.gp!=after||!s.caption.equals(expected);
  receive("LW16|P|"+after+"|75|OK|"+s.nonce,t+3*SECOND);
  System.out.println("after 1s="+s.caption+" balance="+s.gp);
  check(!transientIssue&&s.caption.equals(expected)&&s.gp==after,"still showing transfer status");
  check(post(s,new Transfer(true,"1",s),t+3*SECOND),"can submit next");
  request(s,t+3*SECOND);
  request(s,t+9*SECOND);
  check(s.gp<0&&s.state.equals("Unavailable"),"timeout still protected");
 }
 public static void main(String[] args){for(boolean good:new boolean[]{true,false})for(boolean legacy:new boolean[]{true,false})run(good,legacy);
  System.out.println("PASS "+n+" settlement lifecycle checks");}
}
