package dev.uncandango.heapleaks;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipInputStream;

/**
 * Bakes the file for --names, with the fields of Minecraft 1.20.1 on Forge. The names of Mojang can't be shipped with the
 * mod, so they are downloaded from Mojang, and the SRG names from Forge. Both only have the obfuscated names in common.
 */
public final class SrgNames {
    /** @param sha1 of the file, which never changes for a released version */
    private record Source(String sha1, List<String> urls) {}

    // Mojang name -> obfuscated name. The one of the client also has everything of the server
    private static final Source MOJANG = new Source("6c48521eed01fe2e8ecdadbd5ae348415f3c47da", List.of(
            "https://piston-data.mojang.com/v1/objects/6c48521eed01fe2e8ecdadbd5ae348415f3c47da/client.txt"));
    // Obfuscated name -> SRG name
    private static final String MCP_CONFIG = "/de/oceanlabs/mcp/mcp_config/1.20.1-20230612.114412/mcp_config-1.20.1-20230612.114412.zip";
    private static final Source SRG = new Source("c7d29380ddb38becad7c0819b5b325e43bca23f0", List.of(
            "https://maven.minecraftforge.net" + MCP_CONFIG,
            "https://maven.neoforged.net/releases" + MCP_CONFIG));

    private SrgNames() {}

    /** Writes the file only when everything worked, and returns how many fields it has */
    public static int bake(Path file) throws IOException {
        var lines = join(new String(download(MOJANG), StandardCharsets.UTF_8), unzip(download(SRG), "config/joined.tsrg"));
        if (lines.isEmpty()) throw new IOException("no names in the downloaded files");
        file = file.toAbsolutePath();
        Files.createDirectories(file.getParent());
        var temporary = Files.createTempFile(file.getParent(), "names", ".tmp");
        try {
            Files.write(temporary, lines);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
        return lines.size();
    }

    private static List<String> join(String mojang, String joined) throws IOException {
        // class/field, both obfuscated -> SRG name of the field
        Map<String, String> srgNames = new HashMap<>();
        try (var in = reader(joined)) {
            String owner = null;
            in.readLine(); // tsrg2 obf srg id
            for (String line; (line = in.readLine()) != null;) {
                if (line.startsWith("\t\t")) continue; // parameters
                var parts = line.strip().split(" ");
                if (!line.startsWith("\t")) owner = parts[0];
                else if (parts[1].startsWith("f_")) srgNames.put(owner + "/" + parts[0], parts[1]);
            }
        }
        var lines = new ArrayList<String>();
        try (var in = reader(mojang)) {
            String owner = null, obfuscatedOwner = null;
            for (String line; (line = in.readLine()) != null;) {
                int arrow = line.indexOf(" -> ");
                if (line.startsWith("#") || arrow < 0) continue;
                var name = line.substring(0, arrow);
                var obfuscated = line.substring(arrow + 4);
                if (!line.startsWith(" ")) {
                    owner = name;
                    obfuscatedOwner = obfuscated.substring(0, obfuscated.length() - 1).replace('.', '/'); // ends with :
                } else if (!name.endsWith(")")) {
                    var srg = srgNames.get(obfuscatedOwner + "/" + obfuscated);
                    // Enum constants and the like keep their name
                    if (srg != null) lines.add(owner + "@" + name.substring(name.lastIndexOf(' ') + 1) + "=" + owner + "@" + srg);
                }
            }
        }
        return lines;
    }

    private static BufferedReader reader(String text) {
        return new BufferedReader(new StringReader(text));
    }

    private static String unzip(byte[] zip, String name) throws IOException {
        try (var in = new ZipInputStream(new ByteArrayInputStream(zip))) {
            for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                if (entry.getName().equals(name)) return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        throw new IOException("Missing " + name);
    }

    private static byte[] download(Source source) throws IOException {
        IOException failure = null;
        for (var url : source.urls) {
            try {
                var connection = URI.create(url).toURL().openConnection();
                connection.setConnectTimeout(10_000);
                connection.setReadTimeout(30_000);
                byte[] bytes;
                try (var in = connection.getInputStream()) {
                    bytes = in.readAllBytes();
                }
                var sha1 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes));
                if (!sha1.equals(source.sha1)) throw new IOException("wrong checksum " + sha1);
                return bytes;
            } catch (IOException e) {
                var next = new IOException("Failed to download " + url + ": " + e, e);
                if (failure != null) next.addSuppressed(failure);
                failure = next;
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
        throw failure;
    }
}
