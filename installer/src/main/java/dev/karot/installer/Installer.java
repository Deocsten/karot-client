package dev.karot.installer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Installs Karot Client:
 *  1. Forge 1.8.9 (as the mod loader) under the version id "Karot-1.8.9"
 *  2. KarotClient.jar (+ your OptiFine jar, if you give one) into a dedicated game folder
 *  3. A "Karot Client" profile in the official launcher with tuned JVM flags
 *
 * Nothing owned by Mojang or OptiFine is bundled: Forge is downloaded from its official Maven,
 * Minecraft itself is downloaded by the launcher, OptiFine is supplied by the user.
 */
public final class Installer {
    static final String MC_VERSION = "1.8.9";
    static final String FORGE_VERSION = "1.8.9-11.15.1.2318-1.8.9";
    static final String FORGE_INSTALLER_URL = "https://maven.minecraftforge.net/net/minecraftforge/forge/"
            + FORGE_VERSION + "/forge-" + FORGE_VERSION + "-installer.jar";
    static final String VERSION_ID = "Karot-1.8.9";
    static final String PROFILE_KEY = "karot-client";
    static final String OPTIFINE_PAGE = "https://optifine.net/downloads";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Installer() {}

    public static void main(String[] args) throws Exception {
        boolean cli = false;
        Path dir = defaultMinecraftDir();
        Path optifine = null;
        for (int i = 0; i < args.length; i++) {
            if ("--cli".equals(args[i])) cli = true;
            else if ("--dir".equals(args[i]) && i + 1 < args.length) dir = Paths.get(args[++i]);
            else if ("--optifine".equals(args[i]) && i + 1 < args.length) optifine = Paths.get(args[++i]);
        }
        if (cli || java.awt.GraphicsEnvironment.isHeadless()) {
            install(dir, optifine, new Consumer<String>() {
                @Override public void accept(String s) { System.out.println(s); }
            });
        } else {
            final Path d = dir;
            SwingUtilities.invokeLater(new Runnable() {
                @Override public void run() { new Gui(d).setVisible(true); }
            });
        }
    }

    // ------------------------------------------------------------------ install logic

    public static void install(Path mcDir, Path optifine, Consumer<String> log) throws Exception {
        Files.createDirectories(mcDir);
        Path gameDir = mcDir.resolve("karot-client");
        Path mods = gameDir.resolve("mods");
        Files.createDirectories(mods);

        if (!Files.exists(mcDir.resolve("versions").resolve(MC_VERSION).resolve(MC_VERSION + ".jar"))) {
            log.accept("NOTE: Minecraft " + MC_VERSION + " is not downloaded yet. Run 1.8.9 once in the official launcher "
                    + "(or just press Play on the Karot profile - the launcher will fetch it).");
        }

        // 1) Forge
        log.accept("Downloading Forge " + FORGE_VERSION + " ...");
        Path forgeInstaller = Files.createTempFile("karot-forge-installer", ".jar");
        try {
            download(FORGE_INSTALLER_URL, forgeInstaller);
            try (ZipFile zip = new ZipFile(forgeInstaller.toFile())) {
                JsonObject profile = readJson(zip, "install_profile.json");
                JsonObject install = profile.getAsJsonObject("install");
                JsonObject versionInfo = profile.getAsJsonObject("versionInfo");

                versionInfo.addProperty("id", VERSION_ID);
                Path vdir = mcDir.resolve("versions").resolve(VERSION_ID);
                Files.createDirectories(vdir);
                write(vdir.resolve(VERSION_ID + ".json"), GSON.toJson(versionInfo));
                log.accept("Wrote version " + VERSION_ID);

                Path lib = mcDir.resolve("libraries").resolve(mavenPath(install.get("path").getAsString()));
                Files.createDirectories(lib.getParent());
                ZipEntry universal = zip.getEntry(install.get("filePath").getAsString());
                if (universal == null) throw new IOException("Forge universal jar missing from installer");
                try (InputStream in = zip.getInputStream(universal)) {
                    Files.copy(in, lib, StandardCopyOption.REPLACE_EXISTING);
                }
                log.accept("Installed Forge library");
            }
        } finally {
            Files.deleteIfExists(forgeInstaller);
        }

        // 2) Karot jar + OptiFine
        deleteOld(mods, "KarotClient");
        try (InputStream in = Installer.class.getResourceAsStream("/karot-client.bin")) {
            if (in == null) throw new IOException("The client jar is not bundled in this installer build "
                    + "(build it with -PclientJar=path/to/KarotClient.jar)");
            Files.copy(in, mods.resolve("KarotClient.jar"), StandardCopyOption.REPLACE_EXISTING);
        }
        log.accept("Installed KarotClient.jar");

        if (optifine != null) {
            if (!Files.isRegularFile(optifine)) throw new IOException("OptiFine jar not found: " + optifine);
            Files.copy(optifine, mods.resolve(optifine.getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
            log.accept("Installed " + optifine.getFileName());
        } else if (!hasOptiFine(mods)) {
            log.accept("OptiFine not installed. Download OptiFine 1.8.9 HD U M5 from " + OPTIFINE_PAGE
                    + " and drop the .jar into " + mods + " (or re-run this installer with it).");
        }

        // 3) launcher profile
        Path lp = mcDir.resolve("launcher_profiles.json");
        JsonObject root;
        if (Files.exists(lp)) {
            Files.copy(lp, mcDir.resolve("launcher_profiles.json.karot.bak"), StandardCopyOption.REPLACE_EXISTING);
            root = new JsonParser().parse(read(lp)).getAsJsonObject();
        } else {
            root = new JsonObject();
        }
        JsonObject profiles = root.has("profiles") && root.get("profiles").isJsonObject()
                ? root.getAsJsonObject("profiles") : new JsonObject();
        root.add("profiles", profiles);

        JsonObject p = new JsonObject();
        String now = Instant.now().toString();
        p.addProperty("name", "Karot Client");
        p.addProperty("type", "custom");
        p.addProperty("created", now);
        p.addProperty("lastUsed", now);
        p.addProperty("icon", "Crafting_Table");
        p.addProperty("lastVersionId", VERSION_ID);
        p.addProperty("gameDir", gameDir.toAbsolutePath().toString());
        p.addProperty("javaArgs", javaArgs());
        profiles.add(PROFILE_KEY, p);
        write(lp, GSON.toJson(root));
        log.accept("Created launcher profile \"Karot Client\"");
        log.accept("DONE. Open the Minecraft Launcher and press Play on \"Karot Client\". Press Right Shift in game for the menu.");
    }

    static String javaArgs() {
        long totalMb = 8192;
        try {
            java.lang.management.OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
            if (os instanceof com.sun.management.OperatingSystemMXBean) {
                totalMb = ((com.sun.management.OperatingSystemMXBean) os).getTotalPhysicalMemorySize() / (1024L * 1024L);
            }
        } catch (Throwable ignored) {
            // keep default
        }
        long maxMb = Math.max(2048, Math.min(4096, totalMb / 3));
        return "-Xmx" + maxMb + "M -Xms512M"
                // GC tuned for low pause times (smoother frame pacing)
                + " -XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=50"
                + " -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M"
                + " -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4"
                + " -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90"
                + " -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem"
                + " -XX:MaxTenuringThreshold=1"
                // network: skip IPv6 timeouts, cache DNS for a minute
                + " -Djava.net.preferIPv4Stack=true -Dsun.net.inetaddr.ttl=60"
                + " -Dfml.ignoreInvalidMinecraftCertificates=true -Dfml.ignorePatchDiscrepancies=true";
    }

    // ------------------------------------------------------------------ helpers

    static Path defaultMinecraftDir() {
        String os = System.getProperty("os.name", "").toLowerCase();
        String home = System.getProperty("user.home");
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            return Paths.get(appData != null ? appData : home, ".minecraft");
        }
        if (os.contains("mac")) return Paths.get(home, "Library", "Application Support", "minecraft");
        return Paths.get(home, ".minecraft");
    }

    static String mavenPath(String coords) {
        String[] p = coords.split(":");
        return p[0].replace('.', '/') + "/" + p[1] + "/" + p[2] + "/" + p[1] + "-" + p[2] + ".jar";
    }

    static boolean hasOptiFine(Path mods) throws IOException {
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(mods, "[Oo]pti[Ff]ine*.jar")) {
            return ds.iterator().hasNext();
        }
    }

    static void deleteOld(Path dir, String prefix) throws IOException {
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, prefix + "*.jar")) {
            for (Path p : ds) Files.deleteIfExists(p);
        }
    }

    static JsonObject readJson(ZipFile zip, String name) throws IOException {
        ZipEntry e = zip.getEntry(name);
        if (e == null) throw new IOException(name + " not found in Forge installer");
        try (InputStream in = zip.getInputStream(e)) {
            byte[] data = readAll(in);
            return new JsonParser().parse(new String(data, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    static byte[] readAll(InputStream in) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        return out.toByteArray();
    }

    static String read(Path p) throws IOException {
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    static void write(Path p, String s) throws IOException {
        Files.write(p, s.getBytes(StandardCharsets.UTF_8));
    }

    static void download(String url, Path target) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "KarotInstaller/1.0");
        if (c.getResponseCode() / 100 != 2) throw new IOException("HTTP " + c.getResponseCode() + " for " + url);
        try (InputStream in = c.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ------------------------------------------------------------------ GUI

    private static final class Gui extends JFrame {
        private final JTextField dirField = new JTextField(40);
        private final JTextField optifineField = new JTextField(40);
        private final JTextArea log = new JTextArea(10, 60);
        private final JButton installButton = new JButton("Install Karot Client");

        Gui(Path defaultDir) {
            super("Karot Client Installer");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            dirField.setText(defaultDir.toString());
            log.setEditable(false);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(4, 4, 4, 4);
            g.fill = GridBagConstraints.HORIZONTAL;

            g.gridx = 0; g.gridy = 0; form.add(new JLabel(".minecraft folder"), g);
            g.gridx = 1; g.weightx = 1; form.add(dirField, g);
            g.gridx = 2; g.weightx = 0; form.add(browse(dirField, true), g);

            g.gridx = 0; g.gridy = 1; form.add(new JLabel("OptiFine jar (optional)"), g);
            g.gridx = 1; g.weightx = 1; form.add(optifineField, g);
            g.gridx = 2; g.weightx = 0; form.add(browse(optifineField, false), g);

            JButton page = new JButton("Get OptiFine (opens optifine.net)");
            page.addActionListener(e -> {
                try { Desktop.getDesktop().browse(URI.create(OPTIFINE_PAGE)); }
                catch (Exception ex) { append("Open " + OPTIFINE_PAGE + " in your browser."); }
            });
            g.gridx = 1; g.gridy = 2; form.add(page, g);

            installButton.addActionListener(e -> runInstall());
            g.gridx = 1; g.gridy = 3; form.add(installButton, g);

            add(form, BorderLayout.NORTH);
            JScrollPane sp = new JScrollPane(log);
            sp.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
            add(sp, BorderLayout.CENTER);
            pack();
            setLocationRelativeTo(null);
        }

        private JButton browse(final JTextField field, final boolean dirs) {
            JButton b = new JButton("Browse...");
            b.addActionListener(e -> {
                JFileChooser fc = new JFileChooser(field.getText().isEmpty() ? null : new File(field.getText()));
                fc.setFileSelectionMode(dirs ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
                if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) field.setText(fc.getSelectedFile().getAbsolutePath());
            });
            return b;
        }

        private void append(final String s) {
            SwingUtilities.invokeLater(() -> {
                log.append(s + "\n");
                log.setCaretPosition(log.getDocument().getLength());
            });
        }

        private void runInstall() {
            installButton.setEnabled(false);
            final Path dir = Paths.get(dirField.getText().trim());
            final String of = optifineField.getText().trim();
            final Path optifine = of.isEmpty() ? null : Paths.get(of);
            new Thread(() -> {
                try {
                    Installer.install(dir, optifine, this::append);
                } catch (Exception ex) {
                    append("ERROR: " + ex);
                } finally {
                    SwingUtilities.invokeLater(() -> installButton.setEnabled(true));
                }
            }, "Karot-Installer").start();
        }
    }
}
