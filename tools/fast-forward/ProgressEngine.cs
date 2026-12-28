using System;
using System.IO;
using System.Text;
using System.Runtime.InteropServices;

public sealed class ProgressEngine : IDisposable {
    const string JS="Chakra.dll";
    [DllImport(JS)] static extern int JsCreateRuntime(uint attrs,IntPtr callback,out IntPtr runtime);
    [DllImport(JS)] static extern int JsCreateContext(IntPtr rt,out IntPtr ctx);
    [DllImport(JS)] static extern int JsSetCurrentContext(IntPtr ctx);
    [DllImport(JS)] static extern int JsDisposeRuntime(IntPtr rt);
    [DllImport(JS,CharSet=CharSet.Unicode,ExactSpelling=true)] static extern int JsRunScript(string code,UIntPtr id,string name,out IntPtr value);
    [DllImport(JS)] static extern int JsGetAndClearException(out IntPtr ex);
    [DllImport(JS)] static extern int JsConvertValueToString(IntPtr v,out IntPtr text);
    [DllImport(JS)] static extern int JsStringToPointer(IntPtr text,out IntPtr ptr,out UIntPtr length);
    [DllImport(JS)] static extern int JsGetGlobalObject(out IntPtr obj);
    [DllImport(JS,CharSet=CharSet.Unicode,ExactSpelling=true)] static extern int JsGetPropertyIdFromName(string name,out IntPtr prop);
    [DllImport(JS,CharSet=CharSet.Unicode,ExactSpelling=true)] static extern int JsPointerToString(string text,UIntPtr length,out IntPtr value);
    [DllImport(JS)] static extern int JsSetProperty(IntPtr obj,IntPtr prop,IntPtr value,byte strict);
    IntPtr runtime,context;
    uint seq=0;
    static void Check(int c){if(c!=0)throw new Exception("Windows script runtime returned "+c);}
    public ProgressEngine(){
        Check(JsCreateRuntime(0,IntPtr.Zero,out runtime));
        try {
            Check(JsCreateContext(runtime,out context));
            Check(JsSetCurrentContext(context));
        } catch { JsDisposeRuntime(runtime); throw; }
    }
    public void Set(string key,string value){
        IntPtr global,prop,str;
        Check(JsGetGlobalObject(out global));Check(JsGetPropertyIdFromName(key,out prop));
        Check(JsPointerToString(value,(UIntPtr)(uint)value.Length,out str));
        Check(JsSetProperty(global,prop,str,1));
    }
    static string TextOf(IntPtr value){
        IntPtr str,ptr; UIntPtr len;
        Check(JsConvertValueToString(value,out str));Check(JsStringToPointer(str,out ptr,out len));
        return Marshal.PtrToStringUni(ptr,(int)(uint)len);
    }
    public string Run(string code){
        IntPtr v;
        int c=JsRunScript(code,(UIntPtr)(++seq),"advance.js",out v);
        if(c!=0){
            if(JsGetAndClearException(out v)==0)throw new Exception(TextOf(v));
            Check(c);
        }
        return TextOf(v);
    }
    public void Dispose(){ JsSetCurrentContext(IntPtr.Zero); JsDisposeRuntime(runtime); }
}
