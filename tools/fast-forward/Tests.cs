// The input is read only. Every test operates on a new launcher profile under TEMP.
using System;
using System.IO;
using System.Text;
using System.Linq;
using System.Threading;
using System.Threading.Tasks;
using System.Security.Cryptography;
using System.Web.Script.Serialization;
using System.Windows.Forms;

class Tests
{
    static int passed;
    static string root, data, folder, db, player, jar, config;
    static FastForward app;
    static readonly JavaScriptSerializer Json = new JavaScriptSerializer { MaxJsonLength = 16777216 };
    static readonly Action<int,string> Quiet = (p,t) => {};
    static string Digest(string path)
    {
        using (var file = File.OpenRead(path))
        using (var hash = SHA256.Create()) return BitConverter.ToString(hash.ComputeHash(file));
    }
    static void Check(bool ok, string label)
    {
        if (!ok) throw new Exception("Failed " + label);
        Console.WriteLine("PASS " + label);
        passed++;
    }
    static void Refuse(string label, string expected, Action action)
    {
        try { action(); }
        catch (Exception e)
        {
            if (e.Message.IndexOf(expected, StringComparison.OrdinalIgnoreCase) < 0) throw;
            Check(true, label);
            return;
        }
        throw new Exception("Unexpected success " + label);
    }
    static void Register(string version, string path)
    {
        File.WriteAllText(config, Json.Serialize(new { worlds = new[] {
            new World { id="first", path=Path.Combine(data,"worlds",Guid.NewGuid().ToString()), name="Other", releaseVersion="12.9" },
            new World { id="second", path=path, name="Herbs & Logs </script>", releaseVersion=version }
        }}));
    }
    static void Execute(FastForward tool, int hours, Action<int,string> progress, CancellationToken ct)
    {
        World w = tool.Worlds().Single(v => v.id=="second");
        Task.Run(() => tool.Execute(w, hours, progress, ct)).GetAwaiter().GetResult();
    }
    static void Day() { Execute(app, 24, Quiet, CancellationToken.None); }
    static void Undo(FastForward tool) { Execute(tool, 0, Quiet, CancellationToken.None); }
    static void Setup(string input)
    {
        root = Path.Combine(Path.GetTempPath(), "LW FF " + Guid.NewGuid().ToString("N").Substring(0,8));
        data = Path.Combine(root, @"AppData\Local\LivingWorldLauncher\data");
        folder = Path.Combine(data, "worlds", Guid.NewGuid().ToString());
        config = Path.Combine(data, "launcher.json");
        db = Path.Combine(folder, @"data\eco\grandexchange.db");
        jar = Path.Combine(folder, "server.jar");
        player = Path.Combine(folder, @"data\players\tester.json");
        Directory.CreateDirectory(Path.GetDirectoryName(player));
        File.WriteAllText(player, "test character");
        foreach (var rel in new[] {"server.jar", @"data\eco\grandexchange.db", @"data\botdata\botnames.txt",
                                    @"data\configs\item_configs.json", @"worldprops\default.conf"})
        {
            string target = Path.Combine(folder, rel);
            Directory.CreateDirectory(Path.GetDirectoryName(target));
            File.Copy(Path.Combine(input,rel), target);
        }
        Register(FastForward.Game,folder);
        using (var database = new WorldDB(db))
        {
            database.Run("INSERT INTO player_offers (uid,player_uid,item_id,amount_total,amount_complete,offered_value,is_sale) VALUES(-17,-1,1511,777,3,211,1)");
        }
        app = new FastForward(root);
    }

    [STAThread] static int Main(string[] args)
    {
        try
        {
            string[] good = {"1h","6 hours","7","2 weeks 6 hours","3mo","1 year","1y2mo3w4d5h"," 555555h "};
            int[] hours = {1,6,168,342,2160,8760,10805,555555};
            for (int i=0;i<good.Length;i++) Check(FastForward.ParseHours(good[i])==hours[i], "duration " + good[i]);
            foreach (var bad in new[] {"","0","0d","-1","1.5h","1m","2h 0d","1 day!","12345678d","555556h","365y",new string('1',121)})
                Check(FastForward.ParseHours(bad)==0, "reject duration " + bad.Substring(0, Math.Min(10,bad.Length)));
            if(args.Length==0) { Console.WriteLine("Duration tests only. Supply a small closed " + FastForward.Game + " test world for integration."); return 0; }
            Setup(Path.GetFullPath(args[0]));
            Console.WriteLine("Disposable test files in " + root);
            string original = Digest(db), save = Digest(player), server = Digest(jar);
            Check(app.Worlds().Length==2, "two registered worlds");
            using (var window = new Window(app))
            {
                var picker = window.Controls.OfType<ComboBox>().Single();
                var review = window.Controls.OfType<Button>().Single(b=>b.Text=="Review change");
                var field = window.Controls.OfType<TextBox>().Single();
                Check(picker.SelectedIndex==-1 && !review.Enabled, "multiple worlds require a selection");
                picker.SelectedIndex=0;
                Check(!review.Enabled, "unavailable version disabled");
                picker.SelectedIndex=1;
                field.Text="0h";
                Check(!review.Enabled, "invalid duration disables review");
                field.Text="3d 6h";
                Check(review.Enabled, "valid duration enables review");
            }
            foreach (var old in new[] {"12.9","12.10","12.11"})
            {
                Register(old, folder);
                Refuse("wrong release " + old,"Game " + FastForward.Game,Day);
            }
            Register(FastForward.Game,root);
            Refuse("out of tree","local world",Day);
            Register(FastForward.Game,folder);
            using (File.Open(Path.Combine(data,"launcher.lock"),FileMode.OpenOrCreate,FileAccess.ReadWrite,FileShare.None))
                Refuse("open launcher","Close Living World",Day);
            using (File.OpenRead(db)) Refuse("busy economy","Close Living World",Day);
            using (File.OpenRead(jar)) Refuse("busy server","Close Living World",Day);
            foreach (var suffix in new[] {"-journal","-wal","-shm"})
            {
                File.WriteAllText(db+suffix,"pending");
                Refuse(suffix, "journal",Day);
                File.Delete(db+suffix);
            }
            File.Move(jar,jar+".good");
            File.WriteAllText(jar,"wrong");
            Refuse("unrecognized jar","official",Day);
            File.Delete(jar);
            File.Move(jar+".good",jar);
            File.Copy(db,db+".good");
            foreach (var table in new[] {"hybrid_profiles_v1","hybrid_base_v2"})
            {
                using (var database = new WorldDB(db)) database.Run("CREATE TABLE " + table + " (k TEXT,state TEXT)");
                Refuse("unmerged " + table,"Unmerged",Day);
                File.Copy(db+".good",db,true);
            }
            foreach (var mark in new[] {"LW-ROWS-1:","LW-ROWS-2:"})
            {
                using (var database = new WorldDB(db)) database.Save(mark + "3:{}");
                Refuse("interrupted save " + mark,"Interrupted",Day);
                File.Copy(db+".good",db,true);
            }
            using (var database = new WorldDB(db)) database.Run("INSERT INTO bot_offers(item_id,amount) VALUES(1000,-1)");
            Refuse("negative amounts","Invalid stock",Day);
            File.Copy(db+".good",db,true);
            using (var database = new WorldDB(db)) database.Run("INSERT INTO bot_offers(item_id,amount) VALUES(1000,1),(1000,2)");
            Refuse("duplicate offers","Duplicate",Day);
            File.Copy(db+".good",db,true);
            File.Delete(db+".good");
            var cancel = new CancellationTokenSource();
            try
            {
                Execute(app, 6, (p,t) => { if (p>=75) cancel.Cancel(); }, cancel.Token);
                throw new Exception("Cancel ignored");
            }
            catch (OperationCanceledException) { Check(Digest(db)==original, "mid-run cancellation"); }
            Refuse("concurrent save","changed",()=>Execute(app,6,(p,t)=>{if(p==90)File.AppendAllText(player,"new");},CancellationToken.None));
            File.WriteAllText(player,"test character");
            Check(Digest(db)==original && Digest(player)==save && Digest(jar)==server,"all refusals preserve original");
            Day();
            string first=app.Work, next=Digest(db);
            Check(next!=original && Digest(player)==save && Digest(jar)==server, "advance a single world");
            Check(Digest(Path.Combine(first,@"World\data\eco\grandexchange.db"))==original, "verified backup");
            Check(Digest(Path.Combine(first,"Undo-Fast-Forward.exe"))==Digest(typeof(FastForward).Assembly.Location),"undo is the same binary");
            string html = File.ReadAllText(Path.Combine(first,"Bot-Progress.html"));
            Check(html.Contains(@"\u003c/script\u003e")&&!html.Contains("__PROGRESS_DATA__"), "HTML data escaping");
            Check(File.ReadLines(Path.Combine(first,"All-Bots.csv")).First().Contains("Summoning XP gained"),"CSV through skill 24");
            using (var database = new WorldDB(db))
                Check(database.Get("SELECT amount_total||','||amount_complete||','||offered_value FROM player_offers WHERE uid=-17")=="777,3,211","open player order");
            var undo = new FastForward(root,first);
            File.AppendAllText(player,"later");
            Refuse("later player progress","changed",()=>Undo(undo));
            File.WriteAllText(player,"test character");
            string backup=Path.Combine(first,@"World\data\eco\grandexchange.db");
            File.AppendAllText(backup,"corrupt");
            Refuse("changed backup","backup has changed",()=>Undo(undo));
            File.Copy(Path.Combine(first,"Replaced.db"),backup,true);
            Check(Digest(db)==next, "failed undo preserves advanced save");
            Execute(app, 342, Quiet, CancellationToken.None);
            Check(Digest(db)!=next, "advance again with mixed duration");
            Refuse("stale undo","changed",()=>Undo(undo));
            Undo(new FastForward(root,app.Work));
            Check(Digest(db)==next, "reverse second advance");
            Undo(undo);
            Check(Digest(db)==original && Digest(player)==save, "byte-exact original");
            Console.WriteLine("PASS " + passed + " checks");
            return 0;
        }
        catch (Exception e) { Console.WriteLine(e); return 1; }
    }
}
