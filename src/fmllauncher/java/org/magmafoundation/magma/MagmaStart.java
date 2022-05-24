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

import java.io.*;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import jline.internal.Log;
import org.apache.logging.log4j.LogManager;
import org.magmafoundation.magma.downloads.DownloadServerFiles;
import org.magmafoundation.magma.installer.Installer;
import org.magmafoundation.magma.downloads.LibraryDownloader;
import org.magmafoundation.magma.updater.MagmaUpdater;
import org.magmafoundation.magma.utils.JarLoader;
import org.yaml.snakeyaml.Yaml;

import static org.magmafoundation.magma.installer.Installer.universalJar;

/**
 * MagmaStart
 *
 * @author Hexeption admin@hexeption.co.uk / Malcolm
 * @since 24/05/2022 - 7:21 pm
 */
public class MagmaStart {

    public static void main(String[] args) throws Exception {

        System.out.printf( "[Magma] Current Java Version: %s%n", System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
        System.out.printf( "[Magma] Current Magma Version: %s%n", MagmaStart.class.getPackage().getImplementationVersion() );

        DownloadServerFiles.downloadMinecraftServer();
        LibraryDownloader.run();
        Installer.start();
        JarLoader.loadJar( Installer.extra );

        //The server can be run with Java 16+
        if(Float.parseFloat(System.getProperty("java.class.version")) >= 60.0) {
            Class.forName("org.magmafoundation.magma.util.MagmaModuleManager", false, URLClassLoader.newInstance(new java.net.URL[]{universalJar.toURI().toURL()})).getDeclaredConstructor().newInstance();
        }
        eulaAction();

        if (Files.exists( Paths.get( "./magma.yml" ) )) {
            InputStream inputStream = Files.newInputStream( new File( "./magma.yml" ).toPath() );
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load( inputStream );
            Map<String, Object> forge = (Map<String, Object>) data.get( "magma" );
            MagmaUpdater updater = new MagmaUpdater();
            if (Arrays.stream( args ).noneMatch( s -> s.equalsIgnoreCase( "-dau" ) )) {
                System.out.println( "Checking for new version..." );
                if (updater.versionChecker() && (boolean) forge.get( "auto-update" )) {
                    updater.downloadJar();
                }
            }
        }

    }

    private static void eulaAction() throws IOException {
        File eula = new File( "eula.txt" );
        if (!eula.exists()) {
            eula.createNewFile();

            StringBuilder builder = new StringBuilder();
            builder.append( "#By changing the setting below to TRUE you are indicating your agreement to our EULA (https://account.mojang.com/documents/minecraft_eula).\n" );
            builder.append( new SimpleDateFormat( "yyyy-MM-dd" ).format( new Date() ) + "\n" );
            builder.append( "eula=false" );

            OutputStream outputStream = new FileOutputStream( eula );
            outputStream.write( builder.toString().getBytes() );
            outputStream.close();
        }

        if (!Files.readAllLines( eula.toPath() ).contains( "eula=true" )) {
            try {
                System.out.println( "You need to agree to the EULA in order to run the server." );
                System.out.println( "By Typing yes you are indicating your agreement to mojangs EULA (https://account.mojang.com/documents/minecraft_eula)." );
                System.out.println( "Would you like to accept the EULA? (Type `yes` or `no`):" );
                boolean startServer = false;
                int wrongCounter = 0;
                while (!startServer) {
                    BufferedReader input = new BufferedReader( new InputStreamReader( System.in ) );
                    String answer = input.readLine();
                    switch (answer.toLowerCase()) {
                        case "yes":
                            new File( "eula.txt" ).delete();
                            new File( "eula.txt" ).createNewFile();
                            OutputStream os = new FileOutputStream( new File( "eula.txt" ) );
                            os.write( "eula=true".getBytes(), 0, "eula=true".length() );
                            System.out.println( "Accepted the EULA! starting Magma...." );
                            startServer = true;
                            continue;
                        case "no":
                            System.out.println( "EULA NOT ACCEPTED!\nStoping Server..." );
                            return;
                        default:
                            if (wrongCounter >= 2) {
                                System.out.println( "You need to agree to the EULA. Go to eula.txt and accept it." );
                                return;
                            }
                            wrongCounter++;
                            System.out.println( "Invalid response! (" + wrongCounter + "/3) Input 'yes' or 'no'" );
                            System.out.println( "Would you like to accept the EULA? (Type `yes` or `no`):" );
                            break;
                    }
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }


}
