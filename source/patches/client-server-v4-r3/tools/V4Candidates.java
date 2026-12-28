import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;

/** Exact entry-content identities of the verified integrated inputs.
 * ZIP entry order, compressor settings and modification timestamps are ignored.
 * No user-specific files, sockets or external controllers are consulted.
 */
public final class V4Candidates {
    private V4Candidates() {}
    private static final Set<String> KNOWN = Set.of(
        "PbjqSfpFsf9kMGaETEbVzChe8hZnyQ/oWUwHm09r7V4=", // control
        "93Y43JZXHFckYMIUgXERI+hyHH5Fu2C9i9rel+xEicU=", // first integrated disabled
        "57FUuBEJ7gyxxmUdNXhLFuPAr/2cixy98jg59gReBj8=", // first integrated enabled
        "iPIPw/rUy83TnTpaI+hBgx6MrZAWXMp8dnasEoV4yiE=", // revised integrated disabled
        "n2HVou5qjKw5Vfb6LhMCdzoUoJzlnoR8RZ2703M1JFM="  // revised integrated enabled
    );

    static boolean accepts(Path path) throws Exception {
        if (path == null || !Files.isRegularFile(path)) return false;
        try { return KNOWN.contains(fingerprint(path)); }
        catch (ZipException invalidArchive) { return false; }
    }

    static String fingerprint(Path path) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        try (ZipFile zip = new ZipFile(path.toFile());
             DataOutputStream canonical = new DataOutputStream(
                 new DigestOutputStream(OutputStream.nullOutputStream(), sha))) {
            if (zip.size() > 30000) throw new ZipException("Unexpected entry count");
            SortedMap<String,ZipEntry> entries = new TreeMap<>();
            long remaining = 384L << 20;
            Enumeration<? extends ZipEntry> files = zip.entries();
            while (files.hasMoreElements()) {
                ZipEntry entry = files.nextElement();
                if (entry.getSize() < 0 || entry.getSize() > remaining)
                    throw new ZipException("Unexpected entry size");
                remaining -= entry.getSize();
                if (entries.putIfAbsent(entry.getName(),entry) != null)
                    throw new ZipException("Duplicate entry");
            }
            canonical.writeInt(entries.size());
            byte[] data = new byte[32768];
            for (ZipEntry entry : entries.values()) {
                canonical.writeUTF(entry.getName());
                canonical.writeLong(entry.getSize());
                try (InputStream stream = zip.getInputStream(entry)) {
                    long left = entry.getSize();
                    int read;
                    while ((read = stream.read(data)) != -1) {
                        if ((left -= read) < 0) throw new ZipException("Oversize entry");
                        canonical.write(data,0,read);
                    }
                    if (left != 0) throw new ZipException("Incomplete entry");
                }
            }
        }
        return Base64.getEncoder().encodeToString(sha.digest());
    }
}
