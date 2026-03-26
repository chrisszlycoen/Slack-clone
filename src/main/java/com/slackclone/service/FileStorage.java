package com.slackclone.service; 

import java.io.InputStream;

public interface FileStorage { 
    /**
     * Saves a file and returns its accessible URL path.
     * @param fileName The original filename.
     * @param inputStream The byte stream of the file. 

     * @return The URL or path to access the file.
     */
    String saveFile(String fileName, InputStream inputStream) throws Exception; 
}

