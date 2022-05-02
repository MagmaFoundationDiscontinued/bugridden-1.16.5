/*
 * Magma Server
 * Copyright (C) 2019-2022.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.magmafoundation.magma.installer;

import java.io.*;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.magmafoundation.magma.MagmaStart;
import org.magmafoundation.magma.utils.JarUtils;

/**
 * Installer
 *
 * inspired by Shawiiz_z Installer
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 20/11/2021 - 01:29 pm
 */
public class Installer {

    private static final PrintStream out = System.out;
    public static String forgeVersion = MagmaStart.class.getPackage().getImplementationVersion();
    public static String mcpVersion = "20210115.111550";
    public static String libPath = JarUtils.getJarDir() + "/libraries/";

    public static String forgeStart = libPath + "net/minecraftforge/forge/" + forgeVersion + "/forge-" + forgeVersion;
    public static File universalJar = new File(forgeStart + "-universal.jar");
    public static File serverJar = new File(forgeStart + "-server.jar");

    public static File lzma = new File(libPath + "magma/install/data/server.lzma");

    public static String otherStart = libPath + "net/minecraft/server/1.16.5-" + mcpVersion + "/server-1.16.5-" + mcpVersion;
    public static File extra = new File(otherStart + "-extra.jar");
    public static File slim = new File(otherStart + "-slim.jar");
    public static File srg = new File(otherStart + "-srg.jar");

    public static String mcpStart = libPath + "de/oceanlabs/mcp/mcp_config/1.16.5-" + mcpVersion + "/mcp_config-1.16.5-" + mcpVersion;
    public static File mcpZip = new File(mcpStart + ".zip");
    public static File mcpTxt = new File(mcpStart + "-mappings.txt");

    public static String installerTools = libPath + "net/minecraftforge/installertools/1.1.11/installertools-1.1.11-fatjar.jar";
    public static String jarSpliter = libPath + "net/minecraftforge/jarsplitter/1.1.2/jarsplitter-1.1.2-fatjar.jar";
    public static String specialSource = libPath + "net/md-5/SpecialSource/1.8.5/SpecialSource-1.8.5-shaded.jar";
    public static String binaryPatches = libPath + "net/minecraftforge/binarypatcher/1.0.12/binarypatcher-1.0.12-fatjar.jar";

    public static void start() throws Exception {
        extractFile("data/server.lzma", lzma);
        extractFile("data/forge-" + forgeVersion + "-universal.jar", universalJar);
        if (mcpZip.exists()) {
            if (!mcpTxt.exists()) {
                System.out.println("Extracting MCP");
                run(installerTools, Arrays.asList("--task", "MCP_DATA", "--input", mcpZip.getAbsolutePath(), "--output", mcpTxt.getAbsolutePath(), "--key", "mappings"), true);
            }
        } else {
            System.exit(0);
        }

        if (!slim.exists() || !extra.exists()) {
            System.out.println("Splitting Jars (This may take a while)");
            run(jarSpliter, Arrays.asList("--input", libPath + "minecraft_server.1.16.5.jar", "--slim", slim.getAbsolutePath(), "--extra", extra.getAbsolutePath(), "--srg", mcpTxt.getAbsolutePath()), true);
        }

        if (!srg.exists()) {
            System.out.println("Applying SRG");
            run(specialSource, Arrays.asList("--in-jar", slim.getAbsolutePath(), "--out-jar", srg.getAbsolutePath(), "--srg-in", mcpTxt.getAbsolutePath()), true);
        }

        if (!serverJar.exists()) {
            System.out.println("Patching Server");
            run(binaryPatches, Arrays.asList("--clean", srg.getAbsolutePath(), "--output", serverJar.getAbsolutePath(), "--apply", lzma.getAbsolutePath()), true);
        }
    }


    private static void run(String file, List<String> args, boolean showOutput) throws Exception {
        // Run a jar file with the given arguments
        List<String> command = new ArrayList<>();
        command.addAll(Arrays.asList("java", "-jar", file));
        command.addAll(args);
        Process process = new ProcessBuilder(command).start();

        if (showOutput) {
            // Read the output from the process
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        System.out.println(new ProcessBuilder(command).command());

        process.waitFor();
    }


    // Extract file from the currently running jar into a file
    private static void extractFile(String fileName, File file) throws IOException {
        InputStream inputstream = Installer.class.getClassLoader().getResourceAsStream(fileName);
        file.getParentFile().mkdirs();
        file.createNewFile();
        if (inputstream != null) {
            Files.copy(inputstream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } else {
            throw new FileNotFoundException("File " + fileName + " not found in jar");
        }
    }


}
