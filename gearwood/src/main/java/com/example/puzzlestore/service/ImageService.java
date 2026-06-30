package com.example.puzzlestore.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImageService {

    /**
     * Returns list of image paths for a product code.
     * Checks /uploads/product-images/PXXXx-01.jpg through -09.jpg
     */
    public List<String> getProductImages(String productCode) {
        List<String> images = new ArrayList<>();
        // We return paths for the template to try, the browser handles missing ones via onerror
        for (int i = 1; i <= 9; i++) {
            String candidate = String.format("/images/product-images/%s-%02d.jpg", productCode, i);
            images.add(candidate);
        }
        return images;
    }

    public String getPrimaryImage(String productCode) {
        return String.format("/images/product-images/%s-01.jpg", productCode);
    }
}
