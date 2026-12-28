package rt4;
/** Verify old V4 can still read its prior opt-in channel at the new thresholds. */
public final class LegacyV4{
 public static void main(String[] args){
  V4.active=true;V4.paired=true;
  for(long amount:new long[]{2147483648L,99999999999999L,100000000000000L}){
   if(!V4.packet(0,JagString.of("LWV4|P|"+amount+"|OK|1"),JagString.of(""))||V4.amount!=amount||!V4.auto)throw new AssertionError("read "+amount);
  }
  if(!V4.packet(0,JagString.of("LWV4|P|-1|LOCK|0"),JagString.of(""))||V4.amount!=-1||V4.auto)throw new AssertionError("hidden");
  System.out.println("PASS 4 legacy client decoder checks");
 }
}