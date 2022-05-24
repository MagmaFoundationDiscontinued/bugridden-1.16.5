package org.magmafoundation.magma.downloads;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class FileDownloader {

    public static void downloadFile(String downloadLink, File fileName) {
        try {
            URL website = new URL( downloadLink );
            HttpURLConnection connection = (HttpURLConnection) website.openConnection();
            connection.setRequestMethod( "GET" );
            connection.addRequestProperty( "User-Agent", "Magma" );
            ReadableByteChannel rbc = Channels.newChannel( connection.getInputStream() );
            FileOutputStream fos = new FileOutputStream( fileName );
            fos.getChannel().transferFrom( rbc, 0, Long.MAX_VALUE );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static File downloadFile(String downloadLink, String fileName) throws IOException {
        File file = new File( fileName );
        if (!file.exists() && !file.isDirectory()) {
            file.getParentFile().mkdirs();
            file.createNewFile();
            try {
                URL website = new URL( downloadLink );
                HttpURLConnection connection = (HttpURLConnection) website.openConnection();
                connection.setRequestMethod( "GET" );
                connection.addRequestProperty( "User-Agent", "Magma" );
                ReadableByteChannel rbc = Channels.newChannel( connection.getInputStream() );
                FileOutputStream fos = new FileOutputStream( fileName );
                fos.getChannel().transferFrom( rbc, 0, Long.MAX_VALUE );

                FileWriter writer = new FileWriter( "./logs/installer.log", true );
                writer.write( String.format( "[%s] [DownloadServerFiles] %s \n", new SimpleDateFormat( "dd-MM-yyyy HH:mm:ss.SSSZ" ).format( new Date( ) ), "Downloading Jar: " + fileName ) );
                writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return file;
    }

}
