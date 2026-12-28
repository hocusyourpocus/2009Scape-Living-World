package lw4.server;

import static lw4.server.OfflineChecks.*;
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import core.net.IoSession;
import core.net.event.JS5WriteEvent;

/** A Java channel test double. No Socket or Selector is opened. */
public final class WriterChecks {
    static final class MemoryChannel extends SocketChannel {
        final ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        int budget=Integer.MAX_VALUE;
        IOException fault;
        MemoryChannel(){super(null);}
        public int write(ByteBuffer b)throws IOException{
            if(fault!=null)throw fault;
            int n=Math.min(b.remaining(),budget);
            for(int i=0;i<n;i++)bytes.write(b.get());
            return n;
        }
        public long write(ByteBuffer[] b,int offset,int length){throw new AssertionError();}
        public int read(ByteBuffer b){throw new AssertionError();}
        public long read(ByteBuffer[] b,int offset,int length){throw new AssertionError();}
        public SocketChannel shutdownInput(){return this;}
        public SocketChannel shutdownOutput(){return this;}
        public Socket socket(){throw new AssertionError();}
        public boolean isConnected(){return true;}
        public boolean isConnectionPending(){return false;}
        public boolean connect(SocketAddress address){throw new AssertionError();}
        public boolean finishConnect(){throw new AssertionError();}
        public SocketAddress getRemoteAddress(){throw new AssertionError();}
        public SocketAddress getLocalAddress(){throw new AssertionError();}
        public SocketChannel bind(SocketAddress address){throw new AssertionError();}
        public <T> SocketChannel setOption(SocketOption<T> o,T value){return this;}
        public <T> T getOption(SocketOption<T> o){return null;}
        public Set<SocketOption<?>> supportedOptions(){return Set.of();}
        protected void implCloseSelectableChannel(){}
        protected void implConfigureBlocking(boolean blocking){}
    }
    static final class Key extends SelectionKey {
        MemoryChannel channel=new MemoryChannel();
        boolean valid=true;
        int ops;
        public SelectableChannel channel(){return channel;}
        public Selector selector(){throw new AssertionError();}
        public boolean isValid(){return valid;}
        public void cancel(){valid=false;}
        public int interestOps(){return ops;}
        public SelectionKey interestOps(int value){ops=value;return this;}
        public int readyOps(){return ops;}
    }
    static final class Peer extends IoSession {
        boolean closed;
        Peer(Key key){super(key,null,"offline");}
        @Override public void disconnect(){
            if(((ReentrantLock)getWritingLock()).isHeldByCurrentThread())throw new AssertionError("cleanup inside lock");
            closed=true;
        }
    }
    static void run()throws Exception {
        Key key=new Key();
        Peer peer=new Peer(key);
        MemoryChannel out=key.channel;
        ReentrantLock lock=(ReentrantLock)peer.getWritingLock();
        int[] input={255,255,1};
        field(JS5WriteEvent.class,"cachedReference").set(null,new byte[]{1,2,3,4,5,6,7,8});
        JS5WriteEvent event=new JS5WriteEvent(peer,input);
        event.write(peer,input);
        byte[] frame=out.bytes.toByteArray();
        check("JS5 reference initial write",frame.length==16&&frame[15]==8);
        out.bytes.reset();
        ExecutorService pool=Executors.newFixedThreadPool(2);
        try{
            Future<?> queued,flush;
            lock.lock();
            try{
                queued=pool.submit(()->event.write(peer,input));
                flush=pool.submit(()->{peer.write();return null;});
                long until=System.nanoTime()+2_000_000_000L;
                while(lock.getQueueLength()<2&&System.nanoTime()<until)Thread.sleep(5);
                Thread.sleep(1150);
                check("queue and write still wait past old 1000ms timeout",lock.getQueueLength()==2
                    &&!queued.isDone()&&!flush.isDone()&&out.bytes.size()==0);
            }finally{lock.unlock();}
            queued.get(2,TimeUnit.SECONDS);flush.get(2,TimeUnit.SECONDS);
            check("one intact JS5 frame after contention",Arrays.equals(frame,out.bytes.toByteArray())&&!lock.isLocked());
            out.bytes.reset();
            Future<Boolean> interrupted=pool.submit(()->{
                Thread.currentThread().interrupt();event.write(peer,input);return Thread.interrupted();
            });
            check("interrupt preserved and single frame sent",interrupted.get(2,TimeUnit.SECONDS)
                &&Arrays.equals(frame,out.bytes.toByteArray())&&!lock.isLocked());
            out.bytes.reset();
            List<Future<?>> writes=new ArrayList<>();
            for(int i=0;i<64;i++)writes.add(pool.submit(()->event.write(peer,input)));
            for(Future<?> write:writes)write.get(2,TimeUnit.SECONDS);
            byte[] actual=out.bytes.toByteArray();
            for(int i=0;i<actual.length;i++)if(actual[i]!=frame[i%frame.length])throw new AssertionError("split frame");
            check("64 concurrent frames intact",actual.length==64*frame.length&&!lock.isLocked());
        }finally{pool.shutdownNow();}
        out.bytes.reset();out.budget=2;
        event.write(peer,input);
        check("partial write retains pending frame",out.bytes.size()==2&&(key.ops&SelectionKey.OP_WRITE)!=0&&!lock.isLocked());
        out.budget=Integer.MAX_VALUE;
        peer.queue(ByteBuffer.wrap(new byte[]{10,11}));
        byte[] ordered=Arrays.copyOf(frame,frame.length+2);ordered[frame.length]=10;ordered[frame.length+1]=11;
        check("original FIFO and no repeated prefix",Arrays.equals(ordered,out.bytes.toByteArray())&&!lock.isLocked());
        out.fault=new IOException("simulated closed channel");
        event.write(peer,input);
        check("I/O fault disconnects after lock release",peer.closed&&!lock.isLocked());
        peer.closed=false;key.cancel();peer.write();
        check("invalid selector cleanup leaves no writer lock",peer.closed&&!lock.isLocked());
        System.out.println("PASS "+count+" native writer checks");
    }
    public static void main(String[] args){
        System.setSecurityManager(new Offline());
        int result=1;
        try{run();result=0;}catch(Throwable failure){failure.printStackTrace(System.out);}
        finally{OfflineChecks.finished=true;System.exit(result);}
    }
}
