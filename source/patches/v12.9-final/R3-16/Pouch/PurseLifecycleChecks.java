package rt4;

import static rt4.Purse16.*;
import javax.swing.SwingUtilities;

/** Exercise the packaged inspector using synthetic local accounts and a monotonic clock.
 * No world, network, saved account, game loop, physical clock delay, or display is needed.
 */
public final class PurseLifecycleChecks {
    static int n;
    static long t;
    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
        ++n;
    }

    static int query(Session s) {
        String call = request(s,t);
        check(call!=null && call.matches("::gp16 [0-9]{8}"), "read only, eight digits");
        check(s.outstanding && call.equals("::gp16 "+s.nonce), "single private read");
        return s.nonce;
    }
    static String packetText(int nonce,long gp) {
        return "LW16|P|"+gp+"|500|OK|"+nonce;
    }
    static void deliver(int nonce,long gp) {
        t+=10_000_000L;
        receive(packetText(nonce,gp),t);
    }
    static Session start() {
        reset();
        t=System.nanoTime();
        Session s = new Session(who(), PlayerList.self, ++sequence);
        current=s;
        deliver(query(s),100);
        check("OK".equals(s.state) && s.gp==100 && !s.outstanding, "start fresh");
        return s;
    }
    static int submit(Session s) {
        Transfer transfer=new Transfer(false,"25",s);
        int issued=s.nonce;
        check(post(s,transfer,t), "queue transfer");
        check(!post(s,transfer,t), "double-click rejected");
        check(("::gp16 "+issued+" withdraw 25 100").equals(request(s,t)), "exact withdrawal");
        check(s.gp<0 && request(s,t+1)==null, "balance private until reply");
        return issued;
    }
    static String settle(Session s,boolean accepted) {
        int consumed=submit(s);
        long actual=accepted ? 75 : 100;
        deliver(consumed,actual);
        String text=s.caption;
        check(text.startsWith(accepted?"Server balance matches":"Balance differs"),"transaction result");
        check(s.received==t && s.nonce==0, "timestamp retained independently of consumed request");
        check(!post(s,new Transfer(true,"1",s),t),"spent request cannot be reused");
        int next=query(s);
        check(next!=consumed,"fresh request identifier");
        receive(packetText(consumed,33),t);
        check(s.outstanding && s.gp==actual && text.equals(s.caption),"late result cannot overwrite newer request");
        t+=50_000_000L;
        check(request(s,t)==null && s.gp==actual && text.equals(s.caption), "status persists at next frame");
        deliver(next,actual);
        check(text.equals(s.caption)&&s.gp==actual,"unchanged balance preserves status");
        return text;
    }
    static void refreshCases(boolean accepted) {
        Session s=start();
        String text=settle(s,accepted);
        long actual=s.gp, version=s.revision;
        for (int k=0;k<6;k++) {
            t+=4*SECOND;
            int read=query(s);
            check(!post(s,new Transfer(true,"1",s),t),"no transfer during refresh");
            deliver(read,actual);
            check(s.revision==version && text.equals(s.caption),"unchanged refresh "+k);
        }
        t+=4*SECOND;
        deliver(query(s),actual+1);
        check(!text.equals(s.caption)&&s.revision>version && s.gp==actual+1,"changed read clears status");
        s=start();
        text=settle(s,accepted);
        pouch("90","OK","1");
        check(s.gp<0&&!text.equals(s.caption)&&s.nonce==0,"changed minimap clears status");
        deliver(query(s),90);
        check(s.gp==90&&s.state.equals("OK"),"minimap can refresh");

        s=start();
        text=settle(s,accepted);
        t+=4*SECOND;
        int read=query(s);
        t+=SECOND;
        check(request(s,t)==null && s.gp<0 && !text.equals(s.caption),"stale balance masked at five seconds");
        t+=4*SECOND;
        check(request(s,t)==null && !s.outstanding && s.nonce==0 && s.state.equals("Unavailable"),"request timeout");
        deliver(read,actual);
        check(s.gp<0 && !text.equals(s.caption),"late reply ignored");
        t+=4*SECOND;
        deliver(query(s),actual);
        check(s.gp==actual && !text.equals(s.caption),"fresh recovery clears expired confirmation");
    }
    static void lockCases(String block) {
        Session s=start();
        int old=submit(s);
        pouch("-1",block,"0");
        check(s.gp<0 && !s.outstanding && s.expected==null && s.nonce==0,"interrupt pending transfer on "+block);
        int read=query(s);
        deliver(old,75);
        check(s.gp<0 && s.outstanding, "no late balance leak on "+block);
        receive("LW16|P|-1|-1|"+block+"|"+read,t);
        Panel p=new Panel(s);
        check(s.state.equals(block) && s.gp<0 && !p.approve.isEnabled() && !p.field.isVisible(),"locked controls "+block);
        check(!p.balance.getText().contains(" GP") && !p.caption.getText().contains("matches"),"masked labels "+block);
        t+=4*SECOND;
        deliver(query(s),75);
        p.refresh();
        check(s.state.equals("OK") && s.gp==75 && p.field.isVisible()&& p.review==null,"unlock requires fresh input "+block);

        s=start();
        String text=settle(s,false);
        t+=4*SECOND;
        receive("LW16|P|-1|-1|"+block+"|"+query(s),t);
        check(s.gp<0&&!text.equals(s.caption)&&s.state.equals(block),"lock replaces prior result "+block);
    }
    static void controls(boolean accepted) {
        Session s=start();
        String text=settle(s,accepted);
        Panel p=new Panel(s);
        check(text.equals(p.caption.getText()), "result visible in Swing");
        p.field.setText("5");
        check(!text.equals(p.caption.getText()) && p.approve.isEnabled(),"editing clears previous result");
        p.approve.doClick(0);
        check(p.review!=null && !text.equals(p.caption.getText()),"second review has no stale result");
        p.approve.doClick(0);
        check(s.pending!=null && p.field.getText().isEmpty() && !p.approve.isEnabled(),"pending control locked");
        check(s.caption.startsWith("Waiting") && p.caption.getText().equals(s.caption),"pending status during new transaction");
        check(request(s,t).contains("deposit 5 "), "next transaction sent");
        deliver(s.nonce,accepted?80:105);
        p.refresh();
        check(p.caption.getText().startsWith("Server balance matches"),"second success");
        p.direction.setSelectedIndex(1);
        check(!p.caption.getText().startsWith("Server balance matches"),"changing direction clears result");
        t+=4*SECOND;
        deliver(query(s),100);
        p.refresh();
        p.field.setText("4");
        p.approve.doClick(0);
        check(p.review!=null, "fresh review");
        pouch("25","OK","1");
        p.refresh();
        check(p.review==null && !p.field.isVisible() && !p.approve.isEnabled(), "balance update cancels review");
    }
    static void identities() {
        Session s=start();
        String text=settle(s,true);
        Player.worldId++;
        frame();
        check(current==null && s.gp<0 && !text.equals(s.caption),"world switch scrubbed");
        s=start();
        int old=submit(s);
        PlayerList.self=new Player();
        PlayerList.self.username=JagString.of("Probe");
        frame();
        check(current==null && s.closing && s.expected==null && s.pending==null && s.expectedBalance==0,"actor switch clears intent");
        s=start();
        deliver(old,95);
        check(s.gp==100,"new session ignores stale reply");
        int before=Chat.size;
        Chat.add(-1,0,JagString.of(packetText(old,77)),null,JagString.of(""));
        check(Chat.size==before && s.gp==100,"private response hidden even when obsolete");
        submit(s);
        client.gameState=10;
        frame();
        check(current==null && s.gp==-1 && !s.outstanding && s.nonce==0,"disconnect scrubbed");
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->{
            client.gameState=30;
            PlayerList.self=new Player();
            PlayerList.self.username=JagString.of("Probe");
            GlobalJsonConfig.instance=new GlobalJsonConfig();
            GlobalJsonConfig.instance.ip_address="127.0.0.1";
            refreshCases(true);refreshCases(false);
            for(String block:new String[]{"PIN","LOCK","OFF"})lockCases(block);
            controls(true);controls(false);identities();
        });
        System.out.println("PASS "+n+" extended settlement, refresh, controls, lock and identity assertions");
    }
}
