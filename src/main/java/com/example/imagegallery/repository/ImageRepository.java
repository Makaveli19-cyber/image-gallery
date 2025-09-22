package com.example.imagegallery.repository;

import com.example.imagegallery.model.Image;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {
    Page<Image> findByDescriptionContainingIgnoreCase(String keyword, Pageable pageable);
}
