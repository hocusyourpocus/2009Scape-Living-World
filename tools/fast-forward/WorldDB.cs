using System;
using System.Text;
using System.IO;
using System.Runtime.InteropServices;
using System.Globalization;
using System.Collections.Generic;

// Use only the Windows system library. A staged database must already exist.
public sealed class WorldDB : IDisposable {
    const string Lib="winsqlite3.dll";
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_open_v2(byte[] file,out IntPtr db,int flags,IntPtr vfs);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_close(IntPtr db);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_prepare_v2(IntPtr db,byte[] sql,int n,out IntPtr st,IntPtr tail);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_bind_text(IntPtr st,int k,byte[] buf,int len,IntPtr lifetime);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_step(IntPtr st);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_changes(IntPtr db);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_finalize(IntPtr st);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern IntPtr sqlite3_column_text16(IntPtr st,int k);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_column_bytes16(IntPtr st,int k);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern IntPtr sqlite3_errmsg16(IntPtr db);
    IntPtr db;
    void Check(int c){if(c!=0)throw new Exception("Database error "+c+" "+Marshal.PtrToStringUni(sqlite3_errmsg16(db)));}
    static byte[] Z(string s){return Encoding.UTF8.GetBytes(s+"\0");}
    public WorldDB(string path){
        try {
        Check(sqlite3_open_v2(Z(path),out db,2,IntPtr.Zero));
        Run("PRAGMA trusted_schema=OFF");
        if(Get("PRAGMA journal_mode")!="delete") throw new Exception("Close the game normally before advancing this world.");
        if(Get("SELECT count(*) FROM sqlite_master WHERE name IN ('hybrid_profiles_v1','hybrid_base_v2')")!="0") throw new Exception("Unmerged profiles. Start this world in "+FastForward.Game+" and quit normally before trying again.");
        if(Get("PRAGMA integrity_check")!="ok") throw new Exception("Integrity check failed.");
        if(Get("SELECT count(*) FROM sqlite_master WHERE type='trigger'")!="0")throw new Exception("Unexpected database triggers.");
        if(Get("SELECT count(*) FROM hybrid_world_v2 WHERE id=1")!="1") throw new Exception("No saved hybrid world. Start the game and save it first.");
        if(Get("SELECT substr(state,1,8) FROM hybrid_world_v2 WHERE id=1")=="LW-ROWS-") throw new Exception("Interrupted save. Start this world in "+FastForward.Game+" and quit normally before trying again.");
        if(Get("SELECT count(*) FROM (SELECT item_id FROM bot_offers GROUP BY item_id HAVING count(*)<>1)")!="0") throw new Exception("Duplicate stock entries.");
        if(Get("SELECT count(*) FROM bot_offers WHERE typeof(item_id)<>'integer' OR typeof(amount)<>'integer' OR item_id<=0 OR amount<0 OR amount>2147483647")!="0")throw new Exception("Invalid stock.");
        } catch { Dispose(); throw; }
    }
    IntPtr Prepare(string code){IntPtr s;Check(sqlite3_prepare_v2(db,Z(code),-1,out s,IntPtr.Zero));return s;}
    void Exec(string sql,string json){
        IntPtr s=Prepare(sql);
        try{
            if(json!=null){
                byte[] data=new UTF8Encoding(false,true).GetBytes(json);
                Check(sqlite3_bind_text(s,1,data,data.Length,new IntPtr(-1)));
            }
            int rc=sqlite3_step(s);
            if(rc!=101)Check(rc);
            if(json!=null&&sqlite3_changes(db)!=1)throw new Exception("Missing world record.");
        }finally{sqlite3_finalize(s);}
    }
    public void Run(string sql){Exec(sql,null);}
    public string Get(string sql){
        IntPtr s=Prepare(sql);
        try{
            int rc=sqlite3_step(s);
            if(rc!=100)Check(rc);
            IntPtr p=sqlite3_column_text16(s,0);
            return Marshal.PtrToStringUni(p,sqlite3_column_bytes16(s,0)/2);
        }finally{sqlite3_finalize(s);}
    }
    public string State(){return Get("SELECT state FROM hybrid_world_v2 WHERE id=1");}
    public string Stock(){return Get("SELECT '{'||coalesce(group_concat(char(34)||item_id||char(34)||':'||amount),'')||'}' FROM bot_offers");}
    public void Save(string state){Exec("UPDATE hybrid_world_v2 SET state=? WHERE id=1",state);}
    public void StockChange(int id,int n){
        if(id<=0||n<0)throw new Exception("Bad stock adjustment");
        Run("UPDATE bot_offers SET amount="+n+" WHERE item_id="+id);
        if(sqlite3_changes(db)==0)Run("INSERT INTO bot_offers(item_id,amount) VALUES("+id+","+n+")");
        if(Get("SELECT amount FROM bot_offers WHERE item_id="+id)!=n.ToString(CultureInfo.InvariantCulture))throw new Exception("Stock readback failed.");
    }
    public void Dispose(){ if(db!=IntPtr.Zero){sqlite3_close(db);db=IntPtr.Zero;} }
}
