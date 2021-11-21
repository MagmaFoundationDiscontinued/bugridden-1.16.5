package org.magmafoundation.magma;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;

import org.jetbrains.annotations.NotNull;
import org.magmafoundation.magma.installer.Installer;
import org.magmafoundation.magma.installer.LibraryDownloader;
import org.magmafoundation.magma.utils.JarLoader;

/**
 * MagmaStart
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 20/11/2021 - 01:15 pm
 */
public class MagmaStart {

	public static void main() throws Exception {
		System.out.println("Downloading Minecraft Server Jar");
		downloadNeededLibrary();
		LibraryDownloader.run();
		System.out.println("Starting Magma Installer...");
		Installer.start();
		new JarLoader().loadJar(Installer.extra);
//		System.out.println("Checking for updates...");
//		System.out.println("Downloading updates...");
//		System.out.println("Downloading complete!");
//		System.out.println("Extracting files...");
//		System.out.println("Extraction complete!");
//		System.out.println("Installing files...");
//		System.out.println("Installation complete!");
//		System.out.println("Starting Magma...");
//		System.out.println("Magma has been successfully installed!");
//		System.out.println("Magma is now running!");
	}

	// TODO: Shade theses libraries
	private static void downloadNeededLibrary() throws Exception {
		File jline = downloadFile("libraries/org/jline/jline/3.21.0/jline-3.21.0.jar", "https://repo1.maven.org/maven2/org/jline/jline/3.21.0/jline-3.21.0.jar");
		File progressBar = downloadFile("libraries/me/tongfei/progressbar/0.9.2/progressbar-0.9.2.jar", "https://repo1.maven.org/maven2/me/tongfei/progressbar/0.9.2/progressbar-0.9.2.jar");
		File gson = downloadFile("libraries/com/google/code/gson/gson/2.8.7/gson-2.8.7.jar", "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.8.7/gson-2.8.7.jar");

		if (jline.exists() && gson.exists() && progressBar.exists()) {
			if (gson.getName().endsWith(".jar")) {
				new JarLoader().loadJar(jline);
				new JarLoader().loadJar(progressBar);
				new JarLoader().loadJar(gson);
			}
		}

		File minecraftServerJar = downloadFile("libraries/minecraft_server.1.16.5.jar", "https://launcher.mojang.com/v1/objects/1b557e7b033b583cd9f66746b7a9ab1ec1673ced/server.jar");
	}

	@NotNull
	private static File downloadFile(String fileName, String downloadLink) throws IOException {
		File file = new File(fileName);
		if (!file.exists() && !file.isDirectory()) {
			file.getParentFile().mkdirs();
			file.createNewFile();
			try {
				URL website = new URL(downloadLink);
				ReadableByteChannel rbc = Channels.newChannel(website.openStream());
				FileOutputStream fos = new FileOutputStream(fileName);
				fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return file;
	}


}
