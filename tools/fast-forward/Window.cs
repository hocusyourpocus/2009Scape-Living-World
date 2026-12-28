using System;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Threading;
using System.Threading.Tasks;
using System.Windows.Forms;

public sealed class Window : Form
{
    static readonly Color Background = Color.FromArgb(18, 36, 33);
    static readonly Color Paper = Color.FromArgb(246, 244, 230);
    static readonly Color Gold = Color.FromArgb(247, 197, 104);
    static readonly Color Muted = Color.FromArgb(179, 202, 191);
    readonly ComboBox worlds = new ComboBox();
    readonly TextBox duration = new TextBox();
    readonly ProgressBar bar = new ProgressBar();
    readonly Label preview, status;
    readonly Button start, cancel, report;
    readonly FastForward tool;
    CancellationTokenSource running;
    bool done;

    [STAThread]
    static void Main()
    {
        Application.EnableVisualStyles();
        Application.SetCompatibleTextRenderingDefault(false);
        try
        {
            string exe = Application.ExecutablePath;
            bool undo = string.Equals(Path.GetFileName(exe), "Undo-Fast-Forward.exe", StringComparison.OrdinalIgnoreCase);
            var tool = new FastForward(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile),
                undo ? Path.GetDirectoryName(exe) : null);
            Application.Run(new Window(tool));
        }
        catch (Exception e) { MessageBox.Show(e.Message, "Living World Fast-Forward", MessageBoxButtons.OK, MessageBoxIcon.Warning); }
    }

    Label Caption(string text, int y, int height, float size, Color color, bool bold = false)
    {
        var label = new Label { Text = text, UseMnemonic = false, ForeColor = color,
            Font = new Font("Segoe UI", size, bold ? FontStyle.Bold : FontStyle.Regular) };
        label.SetBounds(30, y, 590, height);
        Controls.Add(label);
        return label;
    }

    Button ActionButton(string text, int x, int width, bool primary, EventHandler onClick)
    {
        var b = new Button { Text = text, FlatStyle = FlatStyle.Flat, Cursor = Cursors.Hand,
            ForeColor = primary ? Background : Paper, BackColor = primary ? Gold : Color.FromArgb(41, 65, 59),
            Font = new Font("Segoe UI", 10, FontStyle.Bold) };
        b.FlatAppearance.BorderSize = 0;
        b.SetBounds(x, 422, width, 42);
        b.Click += onClick;
        Controls.Add(b);
        return b;
    }

    public Window(FastForward service)
    {
        tool = service;
        bool undo = tool.IsUndo;
        SuspendLayout();
        AutoScaleDimensions = new SizeF(96,96);
        AutoScaleMode = AutoScaleMode.Dpi;
        ClientSize = new Size(650, 490);
        Font = new Font("Segoe UI", 11);
        BackColor = Background;
        ForeColor = Paper;
        Text = "Living World  |  " + (undo ? "Undo fast-forward" : "Fast-forward");
        Icon = Icon.ExtractAssociatedIcon(typeof(Window).Assembly.Location);
        StartPosition = FormStartPosition.CenterScreen;
        FormBorderStyle = FormBorderStyle.FixedSingle;
        MaximizeBox = false;
        Caption("LIVING WORLD     /     GAME " + FastForward.Game, 21, 23, 10, Gold, true);
        Caption(undo ? "Undo fast-forward" : "Fast-forward a world", 47, 45, 23, Paper, true);
        Caption(undo ? "Restore the original database only if this world is unchanged since the run."
                     : "Advance resident schedules, skills and trade. Player characters and orders stay intact.",
                     96, 42, 10.5f, Muted);
        Caption("Saved world", 143, 23, 10, Paper, true);
        worlds.AccessibleName = "Saved world";
        worlds.DropDownStyle = ComboBoxStyle.DropDownList;
        worlds.SetBounds(33, 168, 582, 32);
        Controls.Add(worlds);
        Caption(undo ? "Recovery check" : "Time to add", 213, 23, 10, Paper, true);
        duration.AccessibleName = "Time to add";
        duration.SetBounds(33, 240, 208, 30);
        duration.MaxLength = 120;
        duration.Visible = !undo;
        Controls.Add(duration);
        preview = Caption("", 242, 32, 11, Gold, true);
        if (undo) preview.Text = "Every saved file must match the last fast-forward.";
        else { preview.Left = 254; preview.Width = 360; }
        Caption(undo ? "Close the launcher and server before restoring. You can find manual recovery instructions in Restore.txt."
                     : "Try 6h, 7 days, 2 weeks 6 hours, 3mo or 1 year. A number alone means days.\nA month is 30 days. A year is 365 days.", 280, 48, 10, Muted);
        bar.SetBounds(33, 339, 582, 8);
        bar.Style = ProgressBarStyle.Continuous;
        Controls.Add(bar);
        status = Caption("Close the game and launcher first. A full backup is made before saving.", 360, 59, 10, Paper);
        if (undo) status.Text = "Undo will stop if you have played or changed the world since this backup.";
        cancel = ActionButton("Close", 33, 104, false, (s,e) => {
            if (running == null) Close();
            else { running.Cancel(); cancel.Enabled = false; status.Text = "Stopping before saving..."; }
        });
        report = ActionButton("Open backup", 269, 151, false, (s,e) => Open(tool.Work));
        report.Visible = false;
        start = ActionButton(undo ? "Review undo" : "Review change", 430, 185, true, Begin);
        start.Enabled = false;
        duration.TextChanged += (s,e) => UpdatePreview();
        worlds.SelectedIndexChanged += (s,e) => UpdatePreview();
        FormClosing += (s,e) => { if (running != null) e.Cancel = true; };
        try
        {
            worlds.Items.AddRange(tool.Worlds());
            if (worlds.Items.Count == 1) worlds.SelectedIndex = 0;
            else status.Text = "Choose a world. Close the launcher and game before continuing.";
            worlds.Enabled = !undo;
            if (undo) start.Enabled = true;
            else { duration.Text = "1 day"; duration.SelectAll(); }
            ActiveControl = undo ? (Control)start : worlds.SelectedIndex < 0 ? (Control)worlds : duration;
        }
        catch (Exception error) { status.Text = error.Message; duration.Enabled = worlds.Enabled = start.Enabled = false; }
        ResumeLayout(true);
    }

    void Open(string path)
    {
        try { Process.Start(new ProcessStartInfo(path) { UseShellExecute = true }); }
        catch { MessageBox.Show(this, "Open this location manually.\n" + path, Text); }
    }

    void UpdatePreview()
    {
        if (tool.IsUndo || running != null || done) return;
        int hours = FastForward.ParseHours(duration.Text);
        preview.Text = hours > 0 ? FastForward.Duration(hours) : "Enter a positive whole duration";
        var w = worlds.SelectedItem as World;
        start.Enabled = hours > 0 && w != null && w.releaseVersion == FastForward.Game;
        if (w != null) status.Text = w.releaseVersion == FastForward.Game
            ? "Close the game and launcher first. A full backup is made before saving."
            : "Update this world to Game " + FastForward.Game + " in the launcher first.";
    }

    async void Begin(object sender, EventArgs e)
    {
        if (done) { Open(Path.Combine(tool.Work, "Bot-Progress.html")); return; }
        var choice = (World)worlds.SelectedItem;
        int hours = FastForward.ParseHours(duration.Text);
        string question = tool.IsUndo ? "Restore the database from before this fast-forward?"
            : "Advance by " + FastForward.Duration(hours) + "?\n\nThis estimates play sessions. Long runs can take several minutes and increase the size of your save.";
        var message = choice.name + "  /  " + Path.GetFileName(choice.path) + "\n\n" + question;
        if (MessageBox.Show(this, message, Text, MessageBoxButtons.YesNo, MessageBoxIcon.Question,
            MessageBoxDefaultButton.Button2) != DialogResult.Yes) return;

        running = new CancellationTokenSource();
        start.Enabled = worlds.Enabled = duration.Enabled = false;
        cancel.Text = "Cancel";
        report.Visible = false;
        try
        {
            await Task.Run(() => tool.Execute(choice, hours, (percent,text) =>
                Invoke(new Action(() => {
                    bar.Value = percent;
                    if (percent >= 96) cancel.Enabled = false;
                    if (!running.IsCancellationRequested || percent >= 96) status.Text = text;
                })), running.Token));
            done = true;
            if (!tool.IsUndo) { start.Text = "View report"; start.Enabled = true; }
            else start.Visible = false;
        }
        catch (OperationCanceledException) { status.Text = "Cancelled. The original world is unchanged."; }
        catch (Exception error)
        {
            status.Text = "Stopped. " + error.Message;
            MessageBox.Show(this, error.Message, Text, MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
        finally
        {
            running.Dispose();
            running = null;
            cancel.Enabled = true;
            cancel.Text = "Close";
            report.Visible = done && !tool.IsUndo;
            if (!done)
            {
                bar.Value = 0;
                worlds.Enabled = duration.Enabled = !tool.IsUndo;
                start.Enabled = true;
            }
        }
    }
}
