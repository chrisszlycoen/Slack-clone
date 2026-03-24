package com.slackclone.web.servlets;

import com.google.gson.Gson;
import com.slackclone.service.LocalDiskStorageImpl;
import com.slackclone.service.FileStorage;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/files/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,  // 2MB
    maxFileSize = 1024 * 1024 * 50,       // 50MB
    maxRequestSize = 1024 * 1024 * 55     // 55MB
)
public class FileUploadServlet extends HttpServlet {

    private final FileStorage fileStorage = new LocalDiskStorageImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        
        // Ensure authentication (In real app, we verify JWT here too)
        // Part of the file

        Part filePart = req.getPart("file");
        if (filePart == null) {
            sendError(resp, 400, "No file provided in 'file' parameter");
            return;
        }

        String fileName = getSubmittedFileName(filePart);
        if (fileName == null || fileName.isEmpty()) {
            sendError(resp, 400, "File name missing");
            return;
        }

        try { 
            String fileUrl = fileStorage.saveFile(fileName, filePart.getInputStream());
            
            // In a real app we'd save to the `files` table here.

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("fileUrl", fileUrl);
            result.put("fileName", fileName);

            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(result));
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
            sendError(resp, 500, "Error saving file");
        }
    }

    private String getSubmittedFileName(Part part) {
        for (String cd : part.getHeader("content-disposition").split(";")) {
            if (cd.trim().startsWith("filename")) {
                return cd.substring(cd.indexOf('=') + 1).trim().replace("\"", "");
            }
        }

        return null;
    }

    private void sendError(HttpServletResponse resp, int statusCode, String message) throws IOException {
        resp.setStatus(statusCode);
        Map<String, String> error = new HashMap<>();
        error.put("status", "error");
        error.put("message", message);
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(error));
        out.flush();
    }
}

