package com.example.imagegallery.controller;

import com.example.imagegallery.model.Image;
import com.example.imagegallery.repository.ImageRepository;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Controller
public class ImageController {

    private final ImageRepository imageRepository;

    public ImageController(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    @Value("${upload.dir}")
    private String uploadDir;

    @GetMapping("/images")
    public String listImages(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Image> images = imageRepository.findByDescriptionContainingIgnoreCase(keyword, pageable);

        model.addAttribute("images", images);
        model.addAttribute("keyword", keyword);
        return "gallery"; // Thymeleaf šablon koji ćemo kreirati
    }

    @PostMapping("/images")
    public String uploadImage(@RequestParam("file") MultipartFile file,
                              @RequestParam("description") String description) throws IOException {

        if (file.isEmpty()) {
            return "redirect:/images?error";
        }

        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + "." + extension;
        String path = uploadDir + File.separator + filename;

        File dest = new File(path);
        file.transferTo(dest);

        Image image = new Image(filename, description, "/uploads/" + filename);
        imageRepository.save(image);

        return "redirect:/images";
    }

    @PostMapping("/images/delete/{id}")
    public String deleteImage(@PathVariable Long id) {
        Optional<Image> optionalImage = imageRepository.findById(id);

        optionalImage.ifPresent(image -> {
            File file = new File(uploadDir + File.separator + image.getFilename());
            if (file.exists()) {
                file.delete();
            }
            imageRepository.deleteById(id);
        });

        return "redirect:/images";
    }
}
