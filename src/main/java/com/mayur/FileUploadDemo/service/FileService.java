package com.mayur.FileUploadDemo.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public interface FileService {

    String uploadImage(String path, MultipartFile file);
    InputStream getResource(String path, String fileName) throws IOException;
    
    // Delete image file from disk and remove its DB record
    void deleteImage(Long id);
}
