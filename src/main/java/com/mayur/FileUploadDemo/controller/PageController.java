package com.mayur.FileUploadDemo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

//This is not in use
@Controller
public class PageController {

//    @GetMapping("/gallery")
    public String galleryPage() {
        return "gallery"; // if using Thymeleaf templates
    }
}
