package org.magmafoundation.magma.LibraryDownloader.lib;

public final class ServerLibrary extends Library {

    private final String downloadURL;
    private final String jarName;

    public ServerLibrary(String downloadURL, String jarName, String md5) {
        super("", "", "", "", "", "jar", md5, false);
        this.downloadURL = downloadURL;
        this.jarName = jarName;
    }

    public String getURL() {
        return downloadURL;
    }

    public String getFileName() {
        return jarName + "." + ext;
    }
}
