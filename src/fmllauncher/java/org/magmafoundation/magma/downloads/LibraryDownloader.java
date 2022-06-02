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

package org.magmafoundation.magma.downloads;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.Reader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.StreamSupport;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import me.tongfei.progressbar.ProgressBar;
import me.tongfei.progressbar.ProgressBarBuilder;
import me.tongfei.progressbar.ProgressBarStyle;
import org.magmafoundation.magma.utils.JarLoader;
import org.magmafoundation.magma.utils.MD5Checksum;

import static org.magmafoundation.magma.installer.Installer.*;

/**
 * LibraryDownloader
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 20/11/2021 - 02:12 pm
 */
public class LibraryDownloader {
    public static void run() {
        System.out.println( "[Magma] Starting Library Downloader" );

        JsonArray libs = parseLibraryJson( new InputStreamReader( LibraryDownloader.class.getResourceAsStream( "/magma_libs.json" ) ) );

        try (ProgressBar progressBar = new ProgressBarBuilder()
                .setInitialMax( libs.size() )
                .setUpdateIntervalMillis( 1000 )
                .setTaskName( "Downloading Libraries" )
                .setStyle( ProgressBarStyle.ASCII )
                .showSpeed( )
                .setSpeedUnit( ChronoUnit.SECONDS )
                .build()) {

            StreamSupport.stream(libs.spliterator(), true).parallel().forEach(jsonElement -> {
                String name = jsonElement.getAsJsonObject().get( "name" ).getAsString();
                String repo = jsonElement.getAsJsonObject().get( "repo" ).getAsString();
                String md5 = jsonElement.getAsJsonObject().get( "md5" ).getAsString();
                String ext = null;

                boolean md5_skip = false;
                if (jsonElement.getAsJsonObject().get( "md5_skip" ) != null) {
                    md5_skip = jsonElement.getAsJsonObject().get( "md5_skip" ).getAsBoolean();
                }

                if (jsonElement.getAsJsonObject().get( "ext" ) != null) {
                    ext = jsonElement.getAsJsonObject().get( "ext" ).getAsString();
                }

                Libary libary = craftLibary( name, repo, md5, ext, md5_skip );
                try {
                    File file = downloadFile( libary );
                    JarLoader.loadJar( file );
                    synchronized (progressBar){
                        progressBar.step();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

            });
        }
    }

    private static JsonArray parseLibraryJson(Reader reader) {
        Gson gson = new GsonBuilder().create();

        JsonElement librarys = gson.fromJson( reader, JsonElement.class );
        String verison = librarys.getAsJsonObject().get( "version" ).getAsString();
        System.out.println( "[Magma] Library Version: " + verison );
        JsonArray libs = librarys.getAsJsonObject().get( "libraries" ).getAsJsonArray();
        return libs;
    }

    private static Libary craftLibary(String fullName, String repo, String md5, String extension, boolean md5_skip) {
        String groupId = fullName.split( ":" )[0];
        groupId = groupId.replaceAll( "\\.", "/" ); // Replaces all '.' with '/'
        String artifactId = fullName.split( ":" )[1];
        String version = fullName.split( ":" )[2];

        String ext = extension == null ? "jar" : extension;
        try {
            String time = fullName.split( ":" )[3]; // Support for Timed versions
            if (time != null) {
                String jarName = artifactId + "-" + version.replace( "SNAPSHOT", "" ) + time + "." + ext;
                String folderName = groupId + "/" + artifactId + "/" + version;
                String url = repo + "/" + folderName + "/" + jarName;
                Libary libary = new Libary( jarName, folderName, url, md5, md5_skip );
                return libary;
            }
        } catch (Exception e) {
        }

        String jarName = artifactId + "-" + version + "." + ext;
        String folderName = groupId + "/" + artifactId + "/" + version;
        String url = repo + "/" + folderName + "/" + jarName;

        Libary libary = new Libary( jarName, folderName, url, md5, md5_skip );
        return libary;
    }

    private static class Libary {

        private final String jarName;
        private final String folderName;
        private final String url;
        private final String md5sum;
        private final boolean md5_skip;

        public Libary(String jarName, String folderName, String url, String md5sum, boolean md5_skip) {
            this.jarName = jarName;
            this.folderName = folderName;
            this.url = url;
            this.md5sum = md5sum;
            this.md5_skip = md5_skip;
        }

        @Override
        public String toString() {
            return "Libary{" +
                    "jarName='" + jarName + '\'' +
                    ", folderName='" + folderName + '\'' +
                    ", url='" + url + '\'' +
                    ", md5sum='" + md5sum + '\'' +
                    ", md5_skip=" + md5_skip +
                    '}';
        }
    }

    private static File downloadFile(Libary libary) throws Exception {
        String folderName = "./libraries/" + libary.folderName + "/";
        String fullPath = folderName + libary.jarName;

        if (new File( fullPath ).exists()) {
            if (libary.md5_skip) {
                return new File( fullPath );
            }
            if (MD5Checksum.getMD5Checksum( fullPath ).equals( libary.md5sum )) {
                return new File( fullPath );
            } else {
                new File( folderName ).mkdirs();

                FileWriter writer = new FileWriter( "./logs/installer.log", true );
                writer.write( String.format( "[%s] [LibraryDownloader] %s \n", new SimpleDateFormat( "dd-MM-yyyy HH:mm:ss.SSSZ" ).format( new Date( ) ),  "MD5 is Different Re Downloading Jar: " + fullPath ) );
                writer.close();
                //System.out.println( "[Magma] MD5 is Different Re Downloading Jar: " + fullPath );

                File file = new File( fullPath );
                FileDownloader.downloadFile( libary.url, file );
                return file;
            }
        } else {
            new File( folderName ).mkdirs();

            FileWriter writer = new FileWriter( "./logs/installer.log", true );
            writer.write( String.format( "[%s] [LibraryDownloader] %s \n", new SimpleDateFormat( "dd-MM-yyyy HH:mm:ss.SSSZ" ).format( new Date( ) ), "Downloading Jar: " + fullPath ) );
            writer.close();
            //System.out.println( "[Magma] Downloading Jar: " + fullPath );

            File file = new File( fullPath );
            FileDownloader.downloadFile( libary.url, file );
            return file;
        }
    }


}
