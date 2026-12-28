using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Linq;
using System.Reflection;
using System.Security.Cryptography;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Web.Script.Serialization;

public sealed class World
{
    public string id { get; set; }
    public string name { get; set; }
    public string releaseVersion { get; set; }
    public string path { get; set; }
    public override string ToString() { return name + "   /   " + (releaseVersion ?? "Unknown version"); }
}

public sealed class RunRecord
{
    public string id, path, before, after;
    public int elapsedHours;
}

public sealed class FastForward
{
    const string Jar = "server.jar", Db = @"data\eco\grandexchange.db";
    // The game release and server file this build supports. Change both together.
    public const string Game = "12.12";
    const string Expected = "8526214D20B9ECECE27A2661F41284EDBABC3C63C62D087157FCEAA0947D4871";
    const string CloseGame = "Close Living World and its launcher. Wait for the server to finish saving, then retry.";
    const string Changed = "World files changed. Stopped to protect later progress.";
    const string Retry = "Start this world in " + Game + " and exit normally before trying again.";
    private readonly string data, archive, undo;
    private readonly JavaScriptSerializer json = new JavaScriptSerializer { MaxJsonLength = 16777216 };
    private static readonly StringComparer Same = StringComparer.OrdinalIgnoreCase;
    private static readonly UTF8Encoding Utf8 = new UTF8Encoding(false, true);
    private class Launcher { public World[] worlds { get; set; } }
    public string Work { get; private set; }
    public bool IsUndo { get { return undo != null; } }

    public FastForward(string profile, string restoreFolder = null)
    {
        data = Path.Combine(profile, @"AppData\Local\LivingWorldLauncher\data");
        archive = Path.Combine(profile, "Living World Backups");
        if (restoreFolder != null)
        {
            undo = Path.GetFullPath(restoreFolder).TrimEnd('\\');
            Require(Same.Equals(Path.GetDirectoryName(undo), archive), "Run Undo from its original backup folder.");
            Ordinary(archive);
            Ordinary(undo);
        }
    }

    static void Require(bool test, string message)
    {
        if (!test) throw new InvalidOperationException(message);
    }

    public static int ParseHours(string text)
    {
        string s = (text ?? "").Trim().ToLowerInvariant();
        if (s.Length == 0 || s.Length > 120) return 0;
        if (Regex.IsMatch(s, @"^[0-9]+$")) s += "d";
        long hours = 0;
        while (s.Length != 0)
        {
            var m = Regex.Match(s, @"^([0-9]{1,6})\s*(hours?|hrs?|h|days?|d|weeks?|wks?|w|months?|mos?|years?|yrs?|y)\s*");
            if (!m.Success) return 0;
            long n = int.Parse(m.Groups[1].Value, CultureInfo.InvariantCulture);
            if (n == 0) return 0;
            char unit = m.Groups[2].Value[0];
            hours += n * (unit == 'h' ? 1 : unit == 'd' ? 24 : unit == 'w' ? 168 : unit == 'm' ? 720 : 8760);
            if (hours > 555555) return 0;
            s = s.Substring(m.Length);
        }
        return (int)hours;
    }

    public static string Duration(int hours)
    {
        int d = hours / 24, h = hours % 24;
        return ((d > 0 ? d + (d == 1 ? " day " : " days ") : "") +
                (h > 0 ? h + (h == 1 ? " hour" : " hours") : "")).Trim();
    }

    static void Ordinary(string path)
    {
        Require((File.GetAttributes(path) & FileAttributes.ReparsePoint) == 0,
            "A link or cloud placeholder was found. Only local files are supported.\n" + path);
    }

    T Read<T>(string file)
    {
        Ordinary(file);
        return json.Deserialize<T>(File.ReadAllText(file, Utf8));
    }

    RunRecord UndoInfo() { return Read<RunRecord>(Path.Combine(undo, "Run.json")); }

    public World[] Worlds()
    {
        string config = Path.Combine(data, "launcher.json");
        Require(File.Exists(config), "Launcher data was not found. Create a local world, play once and exit normally.");
        Ordinary(Path.GetDirectoryName(data));
        Ordinary(data);
        var all = (Read<Launcher>(config).worlds ?? new World[0])
            .Where(w => w != null && !string.IsNullOrEmpty(w.path) && !string.IsNullOrEmpty(w.id)).ToArray();
        if (IsUndo)
        {
            var record = UndoInfo();
            all = all.Where(w => Same.Equals(w.id, record.id) && Same.Equals(w.path, record.path)).ToArray();
            Require(all.Length == 1, "The original world is no longer registered here.");
        }
        Require(all.Length > 0, "No local worlds found. Play once and exit normally.");
        return all;
    }

    static FileStream Lock(string file, bool create = false)
    {
        if (!create || File.Exists(file)) Ordinary(file);
        try { return File.Open(file, create ? FileMode.OpenOrCreate : FileMode.Open,
                               create ? FileAccess.ReadWrite : FileAccess.Read, FileShare.None); }
        catch (IOException e) { throw new IOException(CloseGame, e); }
    }

    static string Hash(Stream file)
    {
        file.Position = 0;
        using (var sha = SHA256.Create())
        {
            var hash = BitConverter.ToString(sha.ComputeHash(file)).Replace("-", "");
            file.Position = 0;
            return hash;
        }
    }

    static string Hash(string file)
    {
        Ordinary(file);
        using (var s = File.OpenRead(file)) return Hash(s);
    }

    static IEnumerable<string> Walk(string path, string dest = null)
    {
        Ordinary(path);
        if (dest != null) Directory.CreateDirectory(dest);
        foreach (var p in Directory.EnumerateFileSystemEntries(path))
        {
            Ordinary(p);
            if (Directory.Exists(p))
            {
                string sub = dest == null ? null : Path.Combine(dest, Path.GetFileName(p));
                foreach (var entry in Walk(p, sub)) yield return entry;
            }
            else yield return p;
        }
    }

    static void CheckClosed(string db)
    {
        foreach (var ext in new[] { "-journal", "-wal", "-shm" })
            Require(!File.Exists(db + ext), "A database journal is present. " + Retry);
    }

    // Copy and hash the same open stream. Re-read the copy independently.
    static string SnapshotFile(string path, string dest, FileStream held)
    {
        using (var other = held == null ? File.OpenRead(path) : null)
        {
            var input = held ?? other;
            input.Position = 0;
            using (var output = File.Open(dest, FileMode.CreateNew, FileAccess.Write, FileShare.None))
            {
                input.CopyTo(output);
                output.Flush(true);
            }
            string hash = Hash(input);
            Require(Hash(dest) == hash, "Backup verification failed for " + Path.GetFileName(path));
            return hash;
        }
    }

    public void Execute(World choice, int hours, Action<int,string> progress, CancellationToken cancel)
    {
        Require(IsUndo || (hours >= 1 && hours <= 555555), "Use a positive duration in whole hours.");
        progress(1, "Checking the launcher and selected world...");
        Ordinary(data);
        using (var launcher = Lock(Path.Combine(data, "launcher.lock"), true))
        {
            var selection = Worlds().Where(w => Same.Equals(w.id, choice.id) && Same.Equals(w.path, choice.path)).ToArray();
            Require(selection.Length == 1 && selection[0].name == choice.name, "World selection changed. Reopen the tool.");
            var world = selection[0];
            Require(world.releaseVersion == Game, "This tool needs Game " + Game + ". Check the selected world in the launcher.");
            string root = Path.Combine(data, "worlds"), folder = Path.GetFullPath(world.path).TrimEnd('\\');
            Guid guid;
            Require(Same.Equals(Path.GetDirectoryName(folder), root) && Guid.TryParseExact(Path.GetFileName(folder), "D", out guid),
                "Select a local world in the launcher worlds folder.");
            Ordinary(root);
            Ordinary(folder);
            Ordinary(Path.Combine(folder, "data"));
            Ordinary(Path.Combine(folder, @"data\eco"));
            var db = Path.Combine(folder, Db);
            Require(File.Exists(db), Retry);
            CheckClosed(db);
            using (var server = Lock(Path.Combine(folder, Jar)))
            using (var database = Lock(db))
            {
                Require(Hash(server) == Expected, "This server does not match the official " + Game + " release. Check for updates.");
                Directory.CreateDirectory(archive);
                Ordinary(archive);
                var drive = new DriveInfo(Path.GetPathRoot(archive));
                Require(Same.Equals(drive.Name, Path.GetPathRoot(folder)), "The backup must be on the same drive as the world.");
                var work = Path.Combine(archive, DateTime.Now.ToString("yyyyMMdd-HHmmss", CultureInfo.InvariantCulture)
                    + "-" + Guid.NewGuid().ToString("N").Substring(0, 8));
                var snapshot = Path.Combine(IsUndo ? undo : work, "World");
                var stage = Path.Combine(work, "Staging.db");
                var backup = Path.Combine(snapshot, Db);
                var map = new Dictionary<string,string>(Same);
                string expected;
                Func<string,FileStream> handle = rel => Same.Equals(rel, Db) ? database : Same.Equals(rel, Jar) ? server : null;
                if (IsUndo)
                {
                    progress(12, "Checking the previous backup and the current save...");
                    var rec = UndoInfo();
                    Require(Same.Equals(rec.id, world.id) && Same.Equals(rec.path, world.path), Changed);
                    Ordinary(snapshot);
                    Ordinary(Path.Combine(snapshot, "data"));
                    Ordinary(Path.Combine(snapshot, @"data\eco"));
                    foreach (var kv in Read<Dictionary<string,string>>(Path.Combine(undo, "Hashes.json"))) map.Add(kv.Key, kv.Value);
                    Require(map[Db] == rec.before && Hash(backup) == rec.before, "The original backup has changed. Undo stopped.");
                    Require(Hash(database) == rec.after, Changed);
                    map[Db] = rec.after;
                    expected = rec.before;
                    Directory.CreateDirectory(work);
                    Work = work;
                    File.Copy(backup, stage);
                }
                else
                {
                    progress(4, "Checking disk space for a full backup...");
                    var bytes = Walk(folder).Sum(p => new FileInfo(p).Length);
                    long free = bytes + Math.Max(2147483648L, 3 * database.Length);
                    Require(drive.AvailableFreeSpace >= free, "Free at least " + Math.Ceiling(free / 1073741824d) + " GB for backup and simulation.");
                    cancel.ThrowIfCancellationRequested();
                    Require(!Directory.Exists(work), "Backup folder already exists. Try again.");
                    Directory.CreateDirectory(work);
                    Work = work;
                    progress(8, "Copying the world and verifying every file...");
                    foreach (var file in Walk(folder, snapshot))
                    {
                        cancel.ThrowIfCancellationRequested();
                        var rel = file.Substring(folder.Length + 1);
                        map.Add(rel, SnapshotFile(file, Path.Combine(snapshot, rel), handle(rel)));
                    }
                    File.WriteAllText(Path.Combine(work, "Hashes.json"), json.Serialize(map), Utf8);
                    File.WriteAllText(Path.Combine(work, "Restore.txt"),
                        "Original world folder\r\n" + folder + "\r\n\r\nBefore playing again, use Undo-Fast-Forward.exe in this folder. " +
                        "Undo stops if later saves are detected.\r\n\r\nFor manual recovery, close the game and launcher. " +
                        "Move the current world folder to a safe place. Copy this backup's World folder to the exact original path above, " +
                        "including its original folder name. Restoring a snapshot rolls back all later play.\r\n", Utf8);
                    File.Copy(backup, stage);
                    Require(Hash(stage) == map[Db], "The backup changed during staging.");
                    Projection.Run(work, server, world.name, hours, progress, cancel);
                    CheckClosed(stage);
                    expected = Hash(stage);
                    var record = new RunRecord { id = world.id, path = world.path, before = map[Db], after = expected, elapsedHours = hours };
                    File.WriteAllText(Path.Combine(work, "Run.json"), json.Serialize(record), Utf8);
                    File.Copy(typeof(FastForward).Assembly.Location, Path.Combine(work, "Undo-Fast-Forward.exe"));
                }
                progress(90, "Comparing the original files with the verified snapshot...");
                int checkedCount = 0;
                foreach (var path in Walk(folder))
                {
                    cancel.ThrowIfCancellationRequested();
                    var rel = path.Substring(folder.Length + 1);
                    var opened = handle(rel);
                    Require(map.ContainsKey(rel) && (opened == null ? Hash(path) : Hash(opened)) == map[rel], Changed);
                    checkedCount++;
                }
                Require(checkedCount == map.Count && Hash(backup) == (IsUndo ? expected : map[Db]), Changed);
                Require(Hash(stage) == expected && expected != map[Db], "The staged database changed or made no progress.");
                CheckClosed(db);
                CheckClosed(stage);
                progress(96, "Saving and checking the replacement database...");
                cancel.ThrowIfCancellationRequested();
                string saved = Path.Combine(work, "Replaced.db");
                database.Dispose();
                File.Replace(stage, db, saved);
                bool verified;
                try { verified = Hash(db) == expected && Hash(saved) == map[Db]; }
                catch (IOException) { verified = false; }
                catch (UnauthorizedAccessException) { verified = false; }
                if (!verified)
                {
                    File.Replace(saved, db, Path.Combine(work, "Rejected.db"));
                    throw new IOException("Final verification failed. The displaced database was put back.");
                }
                progress(100, IsUndo ? "Original database restored and verified." : "Save verified. You can reopen Living World.");
            }
        }
    }
}
