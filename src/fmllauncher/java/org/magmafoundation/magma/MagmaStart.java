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
import java.lang.reflect.Array;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import jline.internal.Log;
import org.apache.logging.log4j.LogManager;
import org.magmafoundation.magma.betterui.BetterUI;
import org.magmafoundation.magma.downloads.DownloadServerFiles;
import org.magmafoundation.magma.installer.Installer;
import org.magmafoundation.magma.downloads.LibraryDownloader;
import org.magmafoundation.magma.libs.Dependencies;
import org.magmafoundation.magma.updater.MagmaUpdater;
import org.magmafoundation.magma.utils.JarLoader;
import org.yaml.snakeyaml.Yaml;

import static org.magmafoundation.magma.installer.Installer.universalJar;
import static org.magmafoundation.magma.MagmaConstants.*;

/**
 * MagmaStart
 *
 * @author Hexeption admin@hexeption.co.uk / Malcolm
 * @since 24/05/2022 - 7:21 pm
 */
public class MagmaStart {

    public static void main(String[] args) throws Exception {
        BetterUI.printTitle(NAME, BRAND, System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")", VERSION, BUKKIT_VERSION, FORGE_VERSION);

        if (!BetterUI.checkEula(Paths.get("eula.txt")))
            System.exit(0);

        Dependencies.start();
        Installer.start();
        JarLoader.loadJar(Installer.extra);

        //The server can be run with Java 16+
        if(Float.parseFloat(System.getProperty("java.class.version")) >= 60.0) {
            Class.forName("org.magmafoundation.magma.util.MagmaModuleManager", false, URLClassLoader.newInstance(new java.net.URL[]{universalJar.toURI().toURL()})).getDeclaredConstructor().newInstance();
        }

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

    public static String[] remove(String[] array, String element) {
        if (array.length > 0) {
            int index = -1;
            for (int i = 0; i < array.length; i++) {
                if (array[i].equals(element)) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                String[] copy = (String[]) Array.newInstance(array.getClass()
                        .getComponentType(), array.length - 1);
                if (copy.length > 0) {
                    System.arraycopy(array, 0, copy, 0, index);
                    System.arraycopy(array, index + 1, copy, index, copy.length - index);
                }
                return copy;
            }
        }
        return array;
    }
}
