package lw4.server;

import core.net.IoSession;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.List;
import java.util.concurrent.locks.Lock;

/** Use the session's existing per-connection lock for every access to the original output queue. */
public final class SafeWrites {
    private SafeWrites(){}
    public static void queue(IoSession session,List<ByteBuffer> pending,ByteBuffer buffer){
        Lock lock=session.getWritingLock();
        lock.lock();
        try{pending.add(buffer);}
        finally{lock.unlock();}
        session.write();
    }
    public static void write(IoSession session,List<ByteBuffer> pending){
        SelectionKey key=session.getKey();
        Lock lock=session.getWritingLock();
        lock.lock();
        try{
            if(key!=null&&key.isValid()){
                SocketChannel socket=(SocketChannel)key.channel();
                while(!pending.isEmpty()){
                    ByteBuffer next=pending.get(0);
                    socket.write(next);
                    if(next.hasRemaining()){
                        key.interestOps(key.interestOps()|SelectionKey.OP_WRITE);
                        return;
                    }
                    pending.remove(0);
                }
                return;
            }
        }catch(IOException|CancelledKeyException closed){
            // Disconnect only after releasing the writer so cleanup cannot hold the queue.
        }finally{lock.unlock();}
        session.disconnect();
    }
}
