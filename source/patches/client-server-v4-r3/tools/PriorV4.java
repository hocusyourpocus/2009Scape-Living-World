import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JLabel;

/** Select a clean binary base only. The original dataRoot remains the source of saves. */
final class PriorV4 {
    private PriorV4() {}

    private static final String V3 = "5ab31e770e65e22776ba5329398737a69e754d0fab5a220c30f1d9533d1930e7";
    private static final String PRIOR = "38a268a494de819aed108f92628593aecb37dad7a6aa04ac4ca81c35ad1423c6";
    // Exact released V4 server -> exact V3 server from which that build was made.
    // A local testing receipt alone cannot establish either binary's identity.
    private static final Map<String,String> ORIGINAL = Map.of(
        "5795f0fa92dedd32973acc1591083dc06608dad3fc2adf524c2ce9ad2f8470aa",
        "131dffb594314068875a9f80d2dc96dddeca55ca1ed9956ed6092cf4a2b2324e",
        "81f6a7c85a45db7e8415f132429210d4e208b6dd46c4e2ddbf277e512df9f519",
        "56ccd558fa69d5755fb6f12b032df4863c42b995bf997210dfae59a820baf358",
        "5c86a12b9dc5e496634966775af2a932aa6aef16bb1f2ba7bc2cd0a25a566c1e",
        "c7ede0082a5684cc5b0fc79a8d40d7e41f38f52b1178737657ada6eb7906d3c5"
    );

    private static final String R2 = "ec654d1bc89de9b57250b28fca1914d53bfc03e73dab268969a356d0a59fa188";
    private static final Map<String,String> R2_BASES = Map.of(
        "4c4dcc0eb52f8469d9a5faaebc0e87298e7635fc3c54577ee7deaedee3cb690e",
        "131dffb594314068875a9f80d2dc96dddeca55ca1ed9956ed6092cf4a2b2324e",
        "2fe0a97263e52a98c3c136d617968c87321ce128b49cd3a634315e07a91229d1",
        "c7ede0082a5684cc5b0fc79a8d40d7e41f38f52b1178737657ada6eb7906d3c5",
        "0aecea5db20b5b932d0ad089faf8efa40c892db7fb46288949a1af75980e776c",
        "743df229a339c429898a8b28f2303016bc24867f95e1e206847a44a700511f49",
        "aab1aabb0fb1e737e53e5bf81652c2af0f1e15aa5f926234f62301a321156402",
        "954324f8901112107336571f6f54c59fbdc62d09715f3c41d01b3b1c303911bc",
        "1806885e0d832c79191efdd6dd940426b5821a2bbb90a6222854ef5b9e8817de",
        "cf9dd52d4fc95be7fbfabc78cbaae9c0a195227cb1e91446ba39c0fe63862dd3",
        "6161a9c04cb218dd9b90c94e3282260aae81028f630bb804debd6a2c4fc70bd9",
        "03c0843db87df6bcfb71329118038140715c6721f450223f7c4480f6581f697b",
        "aa8dc005f631a49c6c7ef04e2effa1c7bf3ed7c4980fbcff41bdf8af6fb8a284",
        "5aaa344e88289f52cb3d7cdfd65464c96e3d5c408fbc7da7f307e1b825fc3ffc",
        "86b4671a27a8e2ed73fa4b6fb9d70672087bf51ed76f3c1dbf794bbe79667f44",
        "56ccd558fa69d5755fb6f12b032df4863c42b995bf997210dfae59a820baf358"
    );

    private static String hash(Path file) throws Exception {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) return "";
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] block = new byte[65536];
        try (InputStream in = Files.newInputStream(file)) {
            int read;
            while ((read = in.read(block)) != -1) sha.update(block, 0, read);
        }
        StringBuilder result = new StringBuilder(64);
        for (byte b : sha.digest()) result.append(String.format("%02x", b & 255));
        return result.toString();
    }

    private static Path choose(Path world) {
        Path start = world.toAbsolutePath().getParent();
        String local = System.getenv("LOCALAPPDATA");
        if (local != null) {
            Path worlds = Path.of(local, "LivingWorldLauncher", "data", "worlds");
            if (Files.isDirectory(worlds)) start = worlds;
        }
        JFileChooser picker = new JFileChooser(start == null ? null : start.toFile());
        picker.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        picker.setAcceptAllFileFilterUsed(false);
        picker.setDialogTitle("Select the original V3 game folder used for this V4 world");
        picker.setAccessory(new JLabel("<html>The new copy keeps your<br>selected V4 world's saves.<br><br>"
            + "Choose its matching V3<br>folder for client.jar<br>and server.jar only.</html>"));
        return picker.showDialog(null, "Use V3 binaries") == JFileChooser.APPROVE_OPTION
            ? picker.getSelectedFile().toPath() : null;
    }

    /** Non-upgrade inputs pass through unchanged. A cancelled chooser returns null. */
    static Path binaries(Path dataRoot, Path explicitBase, boolean gui) throws Exception {
        if (dataRoot == null) return null;
        Path client = dataRoot.resolve("client.jar");
        if (!Files.isRegularFile(client, LinkOption.NOFOLLOW_LINKS)) return dataRoot;
        String current = hash(client);
        if (!PRIOR.equals(current) && !R2.equals(current)) return dataRoot;
        String required = (R2.equals(current) ? R2_BASES : ORIGINAL).get(hash(dataRoot.resolve("server.jar")));
        if (required == null) throw new IOException("The selected V4 server does not match a supported prior build.");
        Path selected = explicitBase;
        if (selected == null) {
            if (!gui) throw new IOException("Specify the matching original V3 game folder for this V4 world.");
            selected = choose(dataRoot);
            if (selected == null) return null;
        }
        Path base = selected.toRealPath();
        if (!V3.equals(hash(base.resolve("client.jar"))) || !required.equals(hash(base.resolve("server.jar"))))
            throw new IOException("Choose the matching original V3 folder. Both original JARs are required. "
                + "Expected server SHA-256 begins with " + required.substring(0, 12) + ".");
        return base;
    }
}
