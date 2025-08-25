package com.mayur.FileUploadDemo.repository;

import com.mayur.FileUploadDemo.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {
}
