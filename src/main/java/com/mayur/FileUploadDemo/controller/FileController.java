package com.mayur.FileUploadDemo.controller;

import com.mayur.FileUploadDemo.entity.Image;
import com.mayur.FileUploadDemo.repository.ImageRepository;
import com.mayur.FileUploadDemo.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Controller
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileService fileService;

    @Autowired
    private ImageRepository imageRepository;

    @Value("${project.image}")
    private String path;

    // -------------------
    // Thymeleaf gallery page
    // -------------------
    @GetMapping("/gallery")
    public String galleryPage(Model model) {
        List<Image> images = imageRepository.findAll();
        model.addAttribute("images", images);
        return "gallery"; // Thymeleaf template: gallery.html
    }

    // -------------------
    // Upload image (REST)
    // -------------------
    // Updated to support multiple uploads:
    // - Changed parameter from single MultipartFile to MultipartFile[]
    // - Loop through files and save each one
    @PostMapping("/upload")
    public String fileUpload(@RequestParam("image") MultipartFile[] images) {
        try {
            if (images != null) {
                for (MultipartFile image : images) {
                    if (image != null && !image.isEmpty()) {
                        String fileName = fileService.uploadImage(path, image);
                        System.out.println("fileName => " + fileName);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/file/gallery?error=true";
        }

        return "redirect:/file/gallery";
    }

    // -------------------
    // Serve image from disk by ID
    // -------------------
    @GetMapping(value = "/view/{id}")
    public void viewImage(@PathVariable Long id, HttpServletResponse response) throws IOException {
        Image image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        String extension = image.getFileName()
                .substring(image.getFileName().lastIndexOf(".") + 1)
                .toLowerCase();

        switch (extension) {
            case "png":
                response.setContentType(MediaType.IMAGE_PNG_VALUE);
                break;
            case "gif":
                response.setContentType(MediaType.IMAGE_GIF_VALUE);
                break;
            case "jpg":
            case "jpeg":
                response.setContentType(MediaType.IMAGE_JPEG_VALUE);
                break;
            default:
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        }

        try (InputStream is = new FileInputStream(image.getFilePath())) {
            StreamUtils.copy(is, response.getOutputStream());
        }
    }

    // -------------------
    // Fetch all images (REST)
    // -------------------
    @GetMapping("/all")
    @ResponseBody
    public ResponseEntity<List<Image>> getAllImages() {
        List<Image> images = imageRepository.findAll();
        return new ResponseEntity<>(images, HttpStatus.OK);
    }

    // Delete specific image by id (removes file + DB record), then redirect to gallery
    @PostMapping("/delete/{id}")
    public String deleteImage(@PathVariable Long id) {
        try {
            fileService.deleteImage(id);
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/file/gallery?deleteError=true";
        }
        return "redirect:/file/gallery?deleted=true";
    }
}
