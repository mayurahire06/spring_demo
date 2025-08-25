package com.mayur.FileUploadDemo.controller;

import com.mayur.FileUploadDemo.entity.Image;
import com.mayur.FileUploadDemo.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

// NOT IN USE this controller
@Controller
public class GalleryController {

    @Autowired
    private ImageRepository imageRepository;

//    @GetMapping("/gallery")
    public String galleryPage(Model model) {
        // Fetch all images from DB
        List<Image> images = imageRepository.findAll();
        // Add to model
        model.addAttribute("images", images);
        return "gallery"; // Thymeleaf template name (gallery.html)
    }
}
