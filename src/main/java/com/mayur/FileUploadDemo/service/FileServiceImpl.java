package com.mayur.FileUploadDemo.service;

import com.mayur.FileUploadDemo.repository.ImageRepository;
import com.mayur.FileUploadDemo.entity.Image;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;


@Service
public class FileServiceImpl implements FileService{

    @Autowired
    private ImageRepository imageRepository;

    @Override
    public String uploadImage(String path, MultipartFile file) {

        String originalName = file.getOriginalFilename();
        String randomId = UUID.randomUUID().toString();
        String fileName1 = randomId.concat(originalName.substring(originalName.lastIndexOf(".")));

        String filePath = path + File.separator + fileName1;

        File f = new File(path);
        if (!f.exists()) {
            f.mkdir();
        }

        try {
            Files.copy(file.getInputStream(), Paths.get(filePath));
        } catch (Exception e) {
            e.printStackTrace();
        }

        // save into DB
        Image image = new Image();
        image.setFileName(fileName1);
        image.setOriginalName(originalName);
        image.setFilePath(filePath);

        imageRepository.save(image);

        return fileName1;
    }

    @Override
    public InputStream getResource(String path, String fileName) throws IOException{

        String fullPath = path+File.separator+fileName; //File.separator means '/'

        InputStream is = new FileInputStream(fullPath);

        return is;
    }

    @Override
    public void deleteImage(Long id) {
        Image image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        try {
            File file = new File(image.getFilePath());
            if (file.exists()) {
                Files.delete(Paths.get(image.getFilePath()));
            }
        } catch (IOException e) {
            // Still attempt to remove DB record even if disk delete fails
            e.printStackTrace();
        }

        imageRepository.deleteById(id);
    }
}
