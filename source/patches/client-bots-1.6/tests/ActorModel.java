package rt4;

import java.util.Arrays;

/** Exercise the client's appearance and movement state in a stand-alone process.
 * The test does not synthesize or render a character model. */
public final class ActorModel {
 public static void main(String[] args)throws Exception{
  Player p=new Player();p.username=JagString.of("Probe");p.appearance=new PlayerAppearance();
  java.lang.reflect.Field id=PlayerAppearance.class.getDeclaredField("identikit"),ck=PlayerAppearance.class.getDeclaredField("checksum");
  id.setAccessible(true);ck.setAccessible(true);
  int[] slots=new int[12]; long previous=0;int tests=0;
  for(int weapon:new int[]{1277,1291,1321,0,1277}){
   slots[3]=weapon==0?0:0x40000000|weapon;
   p.appearance.set(new int[]{1,1,1,1,1},-1,false,slots.clone(),-1);
   long checksum=ck.getLong(p.appearance);
   if(!Arrays.equals(slots,(int[])id.get(p.appearance))||checksum==previous)throw new AssertionError("appearance "+weapon);
   tests++;previous=checksum;
   p.teleport(54,true,51);
   if(p.movementQueueSize!=0)throw new AssertionError("reset");tests++;
   for(int dir=0;dir<8;dir++){
    p.move(1,dir);
    if(p.movementQueueSize!=dir+1||!Arrays.equals(slots,(int[])id.get(p.appearance)))throw new AssertionError("movement "+dir);
    tests++;
   }
   System.out.println("MODEL "+weapon+" "+checksum+" "+Arrays.toString(p.movementQueueX)+" "+Arrays.toString(p.movementQueueZ));
  }
  System.out.println("PASS "+tests+" actor state checks");
 }
}