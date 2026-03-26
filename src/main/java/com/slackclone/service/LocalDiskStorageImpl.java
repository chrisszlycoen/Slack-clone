package com.slackclone.service;

import java.io.File; 
import java.io.InputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class LocalDiskStorageImpl implements FileStorage {

    public static final String UPLOAD_DIR = "/tmp/slackclone_uploads/";

    public LocalDiskStorageImpl() {
        File directory = new File(UPLOAD_DIR); 

        if (!directory.exists()) {
            directory.mkdirs();
        } 
    } 

    @Override
    public String saveFile(String fileName, InputStream inputStream) throws IOException {
        String extension = ""; 
        int i = fileName.lastIndexOf('.');

        if (i > 0) {
            extension = fileName.substring(i);
        }

        String safeFileName = UUID.randomUUID().toString() + extension;
        Path targetPath = Paths.get(UPLOAD_DIR + safeFileName);

        Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);

        // Return the virtual URL path that our StaticFileServlet will map to
        return "/files/" + safeFileName;
    }
}

