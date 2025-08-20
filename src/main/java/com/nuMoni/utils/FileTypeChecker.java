package com.nuMoni.utils;

import org.apache.tika.Tika;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


public class FileTypeChecker {

    private static final String[] ALLOWED_IMAGE_TYPES = {
            "image/png",
            "image/jpeg",
            "image/gif",
            "image/bmp",
            "image/webp"
    };

    public boolean isImageFile(MultipartFile file) {
        Tika tika = new Tika();
        String fileType = "unknown";

        try {
            fileType = tika.detect(file.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }

        for (String allowedType : ALLOWED_IMAGE_TYPES) {
            if (allowedType.equals(fileType)) {
                return true;
            }
        }

        return false;
    }
}
