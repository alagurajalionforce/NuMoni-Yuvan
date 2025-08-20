package com.nuMoni.services;

import com.nuMoni.model.UserImage;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Optional;

@Service
public class FileStorageService {

    Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    public ResponseEntity<?> storeDocuments(MultipartFile multiPartFile,  String username)
            throws IOException {

        String folderName = "/uploads/"+username;
        String fileName = System.currentTimeMillis() + "_" + multiPartFile.getOriginalFilename();
        System.out.println(fileName);

        String result = uploadTemplateFile(multiPartFile, folderName);

        if (result != null && !result.equalsIgnoreCase("")) {
            return  ResponseEntity.ok(result);
        } else {
            return (ResponseEntity<?>) ResponseEntity.internalServerError();
        }
    }




    public String uploadTemplateFile(MultipartFile templateFile, String path) {
        FileOutputStream fileOutputStream = null;
        String resultFilePath = null;
        try {

            System.out.println("== path == ");
            System.out.println("path == " + path);
            System.out.println("== path == ");
            File filePath = new File(path);
            if (!filePath.exists()) {
                filePath.mkdirs();
            }

            String fileName = templateFile.getOriginalFilename();
            System.out.println("fileName == " + fileName);
            resultFilePath = String.join("/", path, fileName);
            System.out.println("resultFilePath == " + resultFilePath);
            File uploadFile = new File(resultFilePath);

            uploadFile.setWritable(true);
            uploadFile.setReadable(true);
            uploadFile.setExecutable(true);
            fileOutputStream = new FileOutputStream(uploadFile);
            fileOutputStream.write(templateFile.getBytes());
        } catch (Exception e) {
            logger.error("Exception while uploading etl file", e);
            throw new RuntimeException(e);
        } finally {
            if (fileOutputStream != null) {
                try {
                    fileOutputStream.close();
                } catch (IOException e) {
                    logger.error("Exception while uploading etl file", e);
                    throw new RuntimeException(e);
                }
            }
        }
        return resultFilePath;
    }





    public ResponseEntity<?> storeDealsDocuments(MultipartFile multiPartFile,  String username)
            throws IOException {

        String folderName = "/uploads/deals/"+username;
        String fileName = System.currentTimeMillis() + "_" + multiPartFile.getOriginalFilename();
        System.out.println(fileName);

        String result = uploadTemplateFile(multiPartFile, folderName);

        if (result != null && !result.equalsIgnoreCase("")) {
            return  ResponseEntity.ok(result);
        } else {
            return (ResponseEntity<?>) ResponseEntity.internalServerError();
        }
    }

    public ResponseEntity<?> storeProfileImage(MultipartFile multiPartFile,  String username)
            throws IOException {

        String folderName = "/uploads/Profile/"+username;
        String fileName = System.currentTimeMillis() + "_" + multiPartFile.getOriginalFilename();
        System.out.println(fileName);

        String result = uploadTemplateFile(multiPartFile, folderName);

        if (result != null && !result.equalsIgnoreCase("")) {
            return  ResponseEntity.ok(result);
        } else {
            return (ResponseEntity<?>) ResponseEntity.internalServerError();
        }
    }



    public File downloadFile(String fileName, HttpServletResponse response) throws IOException {
        String path = fileName;
        System.out.println("path == " + path);
        File findFile = new File(path);
        if (findFile.exists()) {
            return findFile;
        } else {
            return null;
        }
    }
}
