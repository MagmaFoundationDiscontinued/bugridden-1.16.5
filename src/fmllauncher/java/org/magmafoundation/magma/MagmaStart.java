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

package org.magmafoundation.magma;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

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

		eulaAction();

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

	private static void eulaAction() throws IOException {
		File eula = new File("eula.txt");
		eula.createNewFile();

		StringBuilder builder = new StringBuilder();
		builder.append("#By changing the setting below to TRUE you are indicating your agreement to our EULA (https://account.mojang.com/documents/minecraft_eula).\n");
		builder.append(new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + "\n");
		builder.append("eula=false");

		OutputStream outputStream = new FileOutputStream(eula);
		outputStream.write(builder.toString().getBytes());
		outputStream.close();

		if (!Files.readAllLines(eula.toPath()).contains("eula=true")) {
			try {
				System.out.println("You need to agree to the EULA in order to run the server.");
				System.out.println("By Typing yes you are indicating your agreement to mojangs EULA (https://account.mojang.com/documents/minecraft_eula).");
				System.out.println("Would you like to accept the EULA? (Type `yes` or `no`):");
				boolean startServer = false;
				int wrongCounter = 0;
				while (!startServer) {
					BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
					String answer = input.readLine();
					switch (answer.toLowerCase()) {
					case "yes":
						new File("eula.txt").delete();
						new File("eula.txt").createNewFile();
						OutputStream os = new FileOutputStream(new File("eula.txt"));
						os.write("eula=true".getBytes(), 0, "eula=true".length());
						System.out.println("Accepted the EULA! starting Magma....");
						startServer = true;
						continue;
					case "no":
						System.out.println("EULA NOT ACCEPTED!\nStoping Server...");
						return;
					default:
						if (wrongCounter >= 2) {
							System.out.println("You need to agree to the EULA. Go to eula.txt and accept it.");
							return;
						}
						wrongCounter++;
						System.out.println("Invalid response! (" + wrongCounter + "/3) Input 'yes' or 'no'");
						System.out.println("Would you like to accept the EULA? (Type `yes` or `no`):");
						break;
					}
				}
			} catch (Exception exception) {
				exception.printStackTrace();
			}
		}
	}


}
