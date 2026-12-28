using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Reflection;
using System.Runtime.InteropServices;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Web.Script.Serialization;

[assembly: DefaultDllImportSearchPaths(DllImportSearchPath.System32)]
[assembly: AssemblyTitle("Living World Fast-Forward")]
[assembly: AssemblyProduct("Living World")]
[assembly: AssemblyVersion("12.12.0.0")]
[assembly: AssemblyFileVersion("12.12.0.0")]

internal static class Projection
{
    private static readonly CultureInfo Invariant = CultureInfo.InvariantCulture;

    private static string Text(Stream input)
    {
        using (var reader = new StreamReader(input, new UTF8Encoding(false, true)))
            return reader.ReadToEnd();
    }

    private static string Resource(string name)
    {
        return Text(typeof(Projection).Assembly.GetManifestResourceStream(name));
    }

    // The line ranges below apply only to the SHA-256 pinned 12.12 release.
    private static string Modules(Stream server)
    {
        using (var zip = new ZipArchive(server, ZipArchiveMode.Read, true))
        {
            Func<string,string> read = name => Text(zip.GetEntry("local/livingworld/" + name + ".js").Open());
            var lines = Regex.Split(read("Autonomy11"), @"\r?\n");
            int[][] ranges = {
                new[]{1567,3412},new[]{3510,3590},new[]{4160,4347},new[]{7618,7652},
                new[]{4593,4679},new[]{8317,8337},new[]{11518,11521},new[]{9723,9729}
            };
            var parts = ranges.Select(r => string.Join("\n", lines, r[0]-1, r[1]-r[0]+1));
            return "var market17=" + read("Market17") + ";\nvar income19=" + read("Income19") + ";\n" +
                string.Join("\n;\n", parts).Replace("return {presence:presence,",
                "return {windowFor:windowFor,presence:presence,") + "\n;\n";
        }
    }

    private static int Rate(string root)
    {
        var config = File.ReadAllText(Path.Combine(root, @"worldprops\default.conf"));
        if (!Regex.IsMatch(config, @"(?im)^\s*xp_rates\s*=\s*true\b")) return 1000;
        var match = Regex.Match(config, @"(?im)^\s*default_xp_rate\s*=\s*(\d+(?:\.\d+)?)\b");
        if (!match.Success) return 1000;
        return checked((int)Math.Round(1000 * double.Parse(match.Groups[1].Value, Invariant)));
    }

    public static void Run(string work, Stream server, string name, int hours,
                           Action<int,string> progress, CancellationToken cancel)
    {
        string stage = Path.Combine(work, "Staging.db"), copy = Path.Combine(work, "World");
        var json = new JavaScriptSerializer { MaxJsonLength = 16 * 1024 * 1024 };
        var players = Path.Combine(copy, @"data\players");
        var excluded = Directory.Exists(players)
            ? Directory.GetFiles(players, "*", SearchOption.AllDirectories).Select(Path.GetFileNameWithoutExtension).ToArray()
            : new string[0];
        var catalog = Path.Combine(copy, @"data\configs\item_configs.json");
        using (var engine = new ProgressEngine())
        {
            using (var db = new WorldDB(stage))
            {
                progress(22, "Reading resident profiles and exchange stock...");
                engine.Set("inputState", db.State());
                engine.Set("stockText", db.Stock());
                engine.Set("poolText", File.ReadAllText(Path.Combine(copy, @"data\botdata\botnames.txt")));
                engine.Set("exclusions", json.Serialize(excluded));
                engine.Set("uniqueWorld", "w" + Guid.NewGuid().ToString("N"));
                engine.Set("worldName", name);
                engine.Set("itemText", File.Exists(catalog) ? File.ReadAllText(catalog) : "[]");
                var settings = string.Format(Invariant, "var xpRate={0},elapsedHours={1};\n", Rate(copy), hours);
                engine.Run(settings + Modules(server) + Resource("Simulation.js"));
                engine.Run("inputState=poolText=stockText=itemText=null; 'go'");
                int days = Math.Max(1, (hours + 23) / 24);
                int chunk = Math.Min(10, Math.Max(1, days / 80));
                do
                {
                    cancel.ThrowIfCancellationRequested();
                    var status = engine.Run("step(" + chunk.ToString(Invariant) + ")");
                    int percent = int.Parse(engine.Run("Math.floor((S.seconds-start)*50/duration)"), Invariant);
                    progress(25 + percent, status);
                } while (engine.Run("S.seconds<stop") == "true");

                cancel.ThrowIfCancellationRequested();
                progress(77, "Checking XP, GP, worker balances and item counts...");
                var changes = json.Deserialize<int[][]>(engine.Run("complete()"));
                db.Run("BEGIN IMMEDIATE");
                db.Save(engine.Run("JSON.stringify(S)"));
                foreach (var row in changes) db.StockChange(row[0], row[1]);
                db.Run("COMMIT");
            }
            cancel.ThrowIfCancellationRequested();
            progress(83, "Reopening the projected save and verifying residents...");
            using (var saved = new WorldDB(stage))
            {
                engine.Set("checkText", saved.State());
                engine.Set("checkStock", saved.Stock());
                progress(87, engine.Run("validateSaved()"));
            }
            File.WriteAllText(Path.Combine(work, "Bot-Progress.html"),
                Resource("Report.html").Replace("__PROGRESS_DATA__", engine.Run("reportData()")), new UTF8Encoding(false));
            File.WriteAllText(Path.Combine(work, "All-Bots.csv"), engine.Run("csvData()"), new UTF8Encoding(true));
        }
    }
}
