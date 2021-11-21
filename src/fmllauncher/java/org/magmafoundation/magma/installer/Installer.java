package org.magmafoundation.magma.installer;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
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

	public static void start() throws Exception {
		extractFile("data/server.lzma", lzma);
		extractFile("data/forge-" + forgeVersion + "-universal.jar", universalJar);
		if (mcpZip.exists()) {
			if (!mcpTxt.exists()) {
				System.out.println("Extracting MCP");
				stopConsole();
				run("net.minecraftforge.installertools.ConsoleTool", new ArrayList<>(Arrays.asList("--task", "MCP_DATA", "--input", mcpZip.getAbsolutePath(), "--output", mcpTxt.getAbsolutePath(), "--key", "mappings")), stringToUrl(new ArrayList<>(Arrays.asList(libPath + "net/minecraftforge/installertools/1.1.11/installertools-1.1.11.jar", libPath + "net/md-5/SpecialSource/1.8.5/SpecialSource-1.8.5.jar", libPath + "net/sf/jopt-simple/jopt-simple/5.0.4/jopt-simple-5.0.4.jar", libPath + "com/google/code/gson/gson/2.8.0/gson-2.8.0.jar", libPath + "de/siegmar/fastcsv/1.0.2/fastcsv-1.0.2.jar", libPath + "org/ow2/asm/asm-commons/6.1.1/asm-commons-6.1.1.jar", libPath + "com/google/guava/guava/20.0/guava-20.0.jar", libPath + "net/sf/opencsv/opencsv/2.3/opencsv-2.3.jar", libPath + "org/ow2/asm/asm-analysis/6.1.1/asm-analysis-6.1.1.jar", libPath + "org/ow2/asm/asm-tree/6.1.1/asm-tree-6.1.1.jar", libPath + "org/ow2/asm/asm/6.1.1/asm-6.1.1.jar"))));
				System.setOut(out);
			}
		} else {
			System.exit(0);
		}

		if (!slim.exists() || !extra.exists()) {
			System.out.println("Splitting Jars");
			stopConsole();
			run("net.minecraftforge.jarsplitter.ConsoleTool", new ArrayList<>(Arrays.asList("--input", libPath + "minecraft_server.1.16.5.jar", "--slim", slim.getAbsolutePath(), "--extra", extra.getAbsolutePath(), "--srg", mcpTxt.getAbsolutePath())), stringToUrl(new ArrayList<>(Arrays.asList(libPath + "net/minecraftforge/jarsplitter/1.1.2/jarsplitter-1.1.2.jar", libPath + "net/sf/jopt-simple/jopt-simple/5.0.4/jopt-simple-5.0.4.jar"))));
			System.setOut(out);
		}

		if (!srg.exists()) {
			System.out.println("Applying SRG");
			run("net.md_5.specialsource.SpecialSource", new ArrayList<>(Arrays.asList("--in-jar", slim.getAbsolutePath(), "--out-jar", srg.getAbsolutePath(), "--srg-in", mcpTxt.getAbsolutePath())), stringToUrl(new ArrayList<>(Arrays.asList(libPath + "net/md-5/SpecialSource/1.8.5/SpecialSource-1.8.5.jar", libPath + "org/ow2/asm/asm-commons/6.1.1/asm-commons-6.1.1.jar", libPath + "net/sf/jopt-simple/jopt-simple/5.0.4/jopt-simple-5.0.4.jar", libPath + "com/google/guava/guava/20.0/guava-20.0.jar", libPath + "net/sf/opencsv/opencsv/2.3/opencsv-2.3.jar", libPath + "org/ow2/asm/asm-analysis/6.1.1/asm-analysis-6.1.1.jar", libPath + "org/ow2/asm/asm-tree/6.1.1/asm-tree-6.1.1.jar", libPath + "org/ow2/asm/asm/6.1.1/asm-6.1.1.jar"))));
		}

		if (!serverJar.exists()) {
			System.out.println("Patching Server");
			stopConsole();
			run("net.minecraftforge.binarypatcher.ConsoleTool", new ArrayList<>(Arrays.asList("--clean", srg.getAbsolutePath(), "--output", serverJar.getAbsolutePath(), "--apply", lzma.getAbsolutePath())), stringToUrl(new ArrayList<>(Arrays.asList(libPath + "net/minecraftforge/binarypatcher/1.0.12/binarypatcher-1.0.12.jar", libPath + "commons-io/commons-io/2.4/commons-io-2.4.jar", libPath + "com/google/guava/guava/25.1-jre/guava-25.1-jre.jar", libPath + "net/sf/jopt-simple/jopt-simple/5.0.4/jopt-simple-5.0.4.jar", libPath + "com/github/jponge/lzma-java/1.3/lzma-java-1.3.jar", libPath + "com/nothome/javaxdelta/2.0.1/javaxdelta-2.0.1.jar", libPath + "com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2.jar", libPath + "org/checkerframework/checker-qual/2.0.0/checker-qual-2.0.0.jar", libPath + "com/google/errorprone/error_prone_annotations/2.1.3/error_prone_annotations-2.1.3.jar", libPath + "com/google/j2objc/j2objc-annotations/1.1/j2objc-annotations-1.1.jar", libPath + "org/codehaus/mojo/animal-sniffer-annotations/1.14/animal-sniffer-annotations-1.14.jar", libPath + "trove/trove/1.0.2/trove-1.0.2.jar"))));
			System.setOut(out);
		}
	}

	private static void stopConsole() throws IOException {
		File out = new File(libPath + "magma/install/installLog.txt");
		if (!out.exists()) {
			out.getParentFile().mkdirs();
			out.createNewFile();
		}
		System.setOut(new PrintStream(new BufferedOutputStream(new FileOutputStream(out))));
	}

	private static void run(String mainClass, List<String> args, List<URL> classPath) throws Exception {
		Class.forName(mainClass, true, new URLClassLoader(classPath.toArray(new URL[classPath.size()]), getParentClassloader())).getDeclaredMethod("main", String[].class).invoke(null, (Object) args.toArray(new String[args.size()]));
	}

	private static ClassLoader getParentClassloader() {
		try {
			return (ClassLoader) ClassLoader.class.getDeclaredMethod("getPlatformClassLoader").invoke(null);
		} catch (Exception e) {
			return null;
		}
	}

	private static List<URL> stringToUrl(List<String> strings) throws Exception {
		List<URL> urls = new ArrayList<>();
		for (String s : strings) {
			urls.add(new File(s).toURI().toURL());
		}
		return urls;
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
