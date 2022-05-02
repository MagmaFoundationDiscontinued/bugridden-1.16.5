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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import me.tongfei.progressbar.ProgressBar;
import me.tongfei.progressbar.ProgressBarBuilder;
import me.tongfei.progressbar.ProgressBarStyle;
import org.magmafoundation.magma.utils.JarLoader;
import org.magmafoundation.magma.utils.MD5Checksum;

/**
 * LibraryDownloader
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 20/11/2021 - 02:12 pm
 */
public class LibraryDownloader {

	public static void run() throws Exception {
		System.out.println("Starting Library Downloader");
		JsonArray libs = parseLibraryJson(new InputStreamReader(LibraryDownloader.class.getResourceAsStream("/magma_libs.json")));
		List<Libary> libaryList = new ArrayList<>();
		ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
		List<CompletableFuture<Void>> futures = new ArrayList<>();

		try (ProgressBar progressBar = new ProgressBarBuilder()
				.setInitialMax(libs.size())
				.setUpdateIntervalMillis(1000)
				.setTaskName("Downloading libraries")
				.setStyle(ProgressBarStyle.ASCII)
				.showSpeed()
				.build()) {
			libs.forEach(jsonElement -> futures.add(CompletableFuture.runAsync(() -> {
				String name = jsonElement.getAsJsonObject().get("name").getAsString();
				String repo = jsonElement.getAsJsonObject().get("repo").getAsString();
				String md5 = jsonElement.getAsJsonObject().get("md5").getAsString();
				String ext = null;

				if (jsonElement.getAsJsonObject().get("ext") != null) {
					ext = jsonElement.getAsJsonObject().get("ext").getAsString();
				}

				Libary libary = craftLibary(name, repo, md5, ext);
				libaryList.add(libary);
				try {
					libary.file = downloadFile(libary);
					synchronized (progressBar) {
						progressBar.step();
					}

				} catch (Exception e) {
					e.printStackTrace();
				}
			}, executor)));

			CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
					.exceptionally(throwable -> {
						throw new RuntimeException(throwable);
					})
					.get();
		}

		libaryList.forEach(libary -> {
			try {
				new JarLoader().loadJar(libary.getFile());
			} catch (Exception e) {
				e.printStackTrace();
			}
		});


	}

	private static JsonArray parseLibraryJson(Reader reader) {
		Gson gson = new GsonBuilder().create();

		JsonElement librarys = gson.fromJson(reader, JsonElement.class);
		String verison = librarys.getAsJsonObject().get("version").getAsString();
		System.out.println("Library Version: " + verison);
		JsonArray libs = librarys.getAsJsonObject().get("libraries").getAsJsonArray();
		return libs;
	}

	private static Libary craftLibary(String fullName, String repo, String md5, String extension) {
		String groupId = fullName.split(":")[0];
		groupId = groupId.replaceAll("\\.", "/"); // Replaces all '.' with '/'
		String artifactId = fullName.split(":")[1];
		String version = fullName.split(":")[2];
		String ext = extension == null ? "jar" : extension;
		try {
			String time = fullName.split(":")[3]; // Support for Timed versions
			if (time != null) {
				String jarName = artifactId + "-" + version.replace("SNAPSHOT", "") + time + "." + ext;
				String folderName = groupId + "/" + artifactId + "/" + version;
				String url = repo + "/" + folderName + "/" + jarName;
				Libary libary = new Libary(jarName, folderName, url, md5);
				return libary;
			}
		} catch (Exception e) {
		}

		String jarName = artifactId + "-" + version + "." + ext;
		String folderName = groupId + "/" + artifactId + "/" + version;
		String url = repo + "/" + folderName + "/" + jarName;

		Libary libary = new Libary(jarName, folderName, url, md5);
		return libary;
	}

	//TODO: Magma 1.17: Make this a record class
	private static class Libary {

		private final String jarName;
		private final String folderName;
		private final String url;
		private final String md5sum;
		private File file;

		public Libary(String jarName, String folderName, String url, String md5sum) {
			this.jarName = jarName;
			this.folderName = folderName;
			this.url = url;
			this.md5sum = md5sum;
		}

		public String getJarName() {
			return jarName;
		}

		public String getFolderName() {
			return folderName;
		}

		public String getUrl() {
			return url;
		}

		public String getMd5sum() {
			return md5sum;
		}

		public File getFile() {
			return file;
		}

		public void setFile(File file) {
			this.file = file;
		}

		@Override
		public String toString() {
			return "Libary{" +
					"folderName='" + folderName + '\'' +
					", jarName='" + jarName + '\'' +
					", url='" + url + '\'' +
					", md5sum='" + md5sum + '\'' +
					", file=" + file +
					'}';
		}
	}

	// Download Libary
	private static File downloadFile(Libary libary) throws IOException {
		String url = libary.getUrl();
		String jarName = libary.getJarName();
		String folderName = libary.getFolderName();
		String md5sum = libary.getMd5sum();
		String fullPath = "./libraries/" + folderName + "/" + jarName;

		File file = new File(fullPath);
		if (file.exists()) {
			if (MD5Checksum.checkMD5(file, md5sum)) {
				return file;
			} else {
				file.delete();
			}
		}
		file.getParentFile().mkdirs();

		URL website = new URL(url);
		ReadableByteChannel rbc = Channels.newChannel(website.openStream());
		FileOutputStream fos = new FileOutputStream(file);
		fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
		fos.close();

		if (!MD5Checksum.checkMD5(file, md5sum)) {
			file.delete();
			throw new RuntimeException("md5sum is wrong");
		}

		return file;
	}


}
