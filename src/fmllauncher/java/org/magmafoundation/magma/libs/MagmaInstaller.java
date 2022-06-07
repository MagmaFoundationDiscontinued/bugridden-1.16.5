package org.magmafoundation.magma.libs;

import me.tongfei.progressbar.ProgressBar;
import me.tongfei.progressbar.ProgressBarBuilder;
import me.tongfei.progressbar.ProgressBarStyle;
import org.magmafoundation.magma.MagmaConstants;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

public class MagmaInstaller {

    private static final String
            forgeVersion = MagmaConstants.FORGE_VERSION_FULL,
            mcpVersion = "20210115.111550";

    private static final String libPath = MagmaConstants.INSTALLER_LIBRARIES_FOLDER + "/";

    private static final String forge = libPath + "net/minecraftforge/forge/";
    private static final String forgeBase = String.format("%s%s/forge-%s", forge, forgeVersion, forgeVersion);

    private static final File
            universalJar = new File(forgeBase + "-universal.jar"),
            serverJar = new File(forgeBase + "-server.jar");

    private static final File lzma = new File(libPath + "magma/install/data/server.lzma");

    private static final String otherStart = libPath + "net/minecraft/server/1.16.5-" + mcpVersion + "/server-1.16.5-" + mcpVersion;
    private static final File extra = new File(otherStart + "-extra.jar");

    private static final File slim = new File(otherStart + "-slim.jar");
    private static final File srg = new File(otherStart + "-srg.jar");

    private static final String mcpStart = libPath + "de/oceanlabs/mcp/mcp_config/1.16.5-" + mcpVersion + "/mcp_config-1.16.5-" + mcpVersion;
    private static final File mcpZip = new File(mcpStart + ".zip");
    private static final File mcpTxt = new File(mcpStart + "-mappings.txt");

    private static FileWriter fileWriter;

    private static final PrintStream out = System.out;
    private static final PrintStream log;

    static {
        try {
            log = new PrintStream(new FileOutputStream("logs/installer.log"));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static void install() throws Exception {
        ProgressBarBuilder builder = new ProgressBarBuilder()
                .setInitialMax(6)
                .setUpdateIntervalMillis(100)
                .setTaskName("Patching server...")
                .setStyle(ProgressBarStyle.ASCII);

        try (ProgressBar pb = builder.build()) {
            extractFromMagmaJar("data/server.lzma", lzma);
            pb.step();

            extractFromMagmaJar("data/forge-" + forgeVersion + "-universal.jar", universalJar);
            pb.step();

            if (mcpZip.exists()) {
                if (!mcpTxt.exists())
                    runInstallerTools();
            } else {
                System.err.println("MCP zip not found!");
                System.exit(-1);
            }
            pb.step();

            if (!slim.exists() || !extra.exists())
                runJarSplitter();
            pb.step();

            if (!srg.exists())
                runSpecialSource();
            pb.step();

            if (!serverJar.exists())
                runBinaryPatcher();
            pb.step();

        } catch (Exception e) {
            System.err.println("An error occurred while patching the server!");
            e.printStackTrace();
            System.exit(-1);
        }
        System.setOut(out);
        System.out.println("Patching complete! Starting server...");
        TimeUnit.SECONDS.sleep(1);
    }

    private static void runInstallerTools() throws IOException {
        System.setOut(log);
        System.out.println("Running installertools...");
        net.minecraftforge.installertools.ConsoleTool.main(new String[]{
                "--task", "MCP_DATA",
                "--input", mcpZip.getAbsolutePath(),
                "--output", mcpTxt.getAbsolutePath(),
                "--key", "mappings"
        });
        System.setOut(out);
    }

    private static void runJarSplitter() throws IOException {
        System.setOut(log);
        System.out.println("Running jarsplitter...");
        net.minecraftforge.jarsplitter.ConsoleTool.main(new String[]{
                "--input", libPath + "minecraft_server.1.16.5.jar",
                "--slim", slim.getAbsolutePath(),
                "--extra", extra.getAbsolutePath(),
                "--srg", mcpTxt.getAbsolutePath()
        });
        System.setOut(out);
    }

    private static void runSpecialSource() throws Exception {
        System.setOut(log);
        System.out.println("Running specialsource...");
        net.md_5.specialsource.SpecialSource.main(new String[]{
                "--in-jar", slim.getAbsolutePath(),
                "--out-jar", srg.getAbsolutePath(),
                "--srg-in", mcpTxt.getAbsolutePath()
        });
        System.setOut(out);
    }

    private static void runBinaryPatcher() throws IOException {
        System.setOut(log);
        System.out.println("Running binarypatcher...");
        net.minecraftforge.binarypatcher.ConsoleTool.main(new String[]{
                "--clean",
                srg.getAbsolutePath(),
                "--output",
                serverJar.getAbsolutePath(),
                "--apply",
                lzma.getAbsolutePath()
        });
        System.setOut(out);
    }

    private static void extractFromMagmaJar(String fileName, File destination) throws IOException {
        if (destination.exists())
            destination.delete();

        destination.getParentFile().mkdirs();
        destination.createNewFile();

        try (InputStream in = MagmaInstaller.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                System.err.println("Failed to find file: " + fileName + ", is the server corrupt?");
                System.exit(-1);
            }
            Files.copy(in, destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static File getExtras() {
        return extra;
    }
}
