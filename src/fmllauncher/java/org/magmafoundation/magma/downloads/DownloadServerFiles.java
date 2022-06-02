package org.magmafoundation.magma.downloads;

import com.sun.jna.platform.win32.WinNT;
import org.magmafoundation.magma.utils.JarLoader;
import org.magmafoundation.magma.utils.MD5Checksum;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class DownloadServerFiles {

    /**
     * Downloads required Minecraft server jar from the Minecraft cdn.
     */
    public static void downloadMinecraftServer() throws IOException {

        new File( "./logs/installer.log" ).delete();
        new File( "./logs/installer.log" ).getParentFile().mkdirs();
        new File( "./logs/installer.log" ).createNewFile();

        String fileName = "libraries/minecraft_server.1.16.5.jar";
        String downloadLink = "https://launcher.mojang.com/v1/objects/1b557e7b033b583cd9f66746b7a9ab1ec1673ced/server.jar";
        String expectedMD5Hash = "c10b74188efc4ed6960db49c9ade50ce";

        File minecraftServerJar = new File( fileName );

        File[] librariesForServerJar = new File[]{
                FileDownloader.downloadFile( "https://repo1.maven.org/maven2/org/jline/jline/3.21.0/jline-3.21.0.jar", "libraries/org/jline/jline/3.21.0/jline-3.21.0.jar" ),
                FileDownloader.downloadFile( "https://repo1.maven.org/maven2/org/jline/jline/3.21.0/jline-3.21.0.jar", "libraries/org/jline/jline/3.21.0/jline-3.21.0.jar" ),
                FileDownloader.downloadFile( "https://repo1.maven.org/maven2/me/tongfei/progressbar/0.9.2/progressbar-0.9.2.jar", "libraries/me/tongfei/progressbar/0.9.2/progressbar-0.9.2.jar" ),
                FileDownloader.downloadFile( "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.8.7/gson-2.8.7.jar", "libraries/com/google/code/gson/gson/2.8.7/gson-2.8.7.jar" )
        };

        Arrays.stream( librariesForServerJar ).parallel().forEach( file -> {
            if (file.exists()) {
                if (file.getName().endsWith( ".jar" )) {
                    try {
                        JarLoader.loadJar( file );
                    } catch (Exception e) {
                        throw new RuntimeException( e );
                    }
                }
            }
        } );

        if(new File("./minecraft_server.1.16.5.jar").exists()){
            new File("./minecraft_server.1.16.5.jar").delete();
        }

        if (minecraftServerJar.exists()) {
            try {
                if (MD5Checksum.checkMD5( minecraftServerJar, expectedMD5Hash )) {
                    return;
                } else {
                    System.out.println( "[Magma] Minecraft server jar is outdated or corrupted, re downloading..." );
                    FileDownloader.downloadFile( downloadLink, minecraftServerJar );
                }
            } catch (Exception e) {
                throw new RuntimeException( e );
            }
        }

        if (!minecraftServerJar.exists()) {
            System.out.println( "[Magma] Minecraft server jar not found, downloading..." );
            FileDownloader.downloadFile( downloadLink, minecraftServerJar );
        }
    }
}
