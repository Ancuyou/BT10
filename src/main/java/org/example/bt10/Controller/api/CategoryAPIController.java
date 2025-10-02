package org.example.bt10.Controller.api;


import jakarta.validation.Valid;
import org.example.bt10.Entities.Category;
import org.example.bt10.Exception.FieldValidationException;
import org.example.bt10.Models.CategoryRequest;
import org.example.bt10.Models.FieldErrorDTO;
import org.example.bt10.Models.Response;
import org.example.bt10.Service.ICategoryService;
import org.example.bt10.Service.IStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/category")
public class CategoryAPIController {

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IStorageService storageService;

    @GetMapping
    public ResponseEntity<?> getAllCategory() {
        return ResponseEntity.ok(new Response(true, "Thành công", categoryService.findAll()));
    }

    @PostMapping("/addCategory")
    public ResponseEntity<?> addCategory(@Valid @ModelAttribute CategoryRequest request) {
        // 1) check duplicate name
        Optional<Category> opt = categoryService.findByCategoryName(request.getCategoryName());
        if (opt.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category đã tồn tại trong hệ thống", null));
        }

        // 2) validate file (icon)
        validateIcon(request.getIcon());

        // 3) save
        Category category = new Category();
        if (request.getIcon() != null && !request.getIcon().isEmpty()) {
            UUID uuid = UUID.randomUUID();
            String fileName = storageService.getSorageFilename(request.getIcon(), uuid.toString());
            storageService.store(request.getIcon(), fileName);
            category.setIcon(fileName);
        }
        category.setCategoryName(request.getCategoryName());
        categoryService.save(category);

        return ResponseEntity.ok(new Response(true, "Thêm Thành công", category));
    }

    @PostMapping("/updateCategory")
    public ResponseEntity<?> updateCategory(@Valid @ModelAttribute CategoryRequest request) {
        if (request.getCategoryId() == null) {
            return ResponseEntity.badRequest().body(new Response(false, "categoryId không hợp lệ", null));
        }
        Optional<Category> opt = categoryService.findById(request.getCategoryId());
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Response(false, "Không tìm thấy Category", null));
        }

        // file validation
        validateIcon(request.getIcon());

        Category cat = opt.get();
        if (request.getIcon() != null && !request.getIcon().isEmpty()) {
            UUID uuid = UUID.randomUUID();
            String fileName = storageService.getSorageFilename(request.getIcon(), uuid.toString());
            storageService.store(request.getIcon(), fileName);
            cat.setIcon(fileName);
        }
        cat.setCategoryName(request.getCategoryName());
        categoryService.save(cat);

        return ResponseEntity.ok(new Response(true, "Cập nhật Thành công", cat));
    }

    @DeleteMapping("/deleteCategory")
    public ResponseEntity<?> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> opt = categoryService.findById(categoryId);
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body(new Response(false, "Không tìm thấy Category", null));
        }
        categoryService.delete(opt.get());
        return ResponseEntity.ok(new Response(true, "Xóa Thành công", opt.get()));
    }

    // --- helper to validate icon file: image type + size limit (2MB) ---
    private void validateIcon(org.springframework.web.multipart.MultipartFile icon) {
        if (icon == null || icon.isEmpty()) {
            throw new FieldValidationException(
                    List.of(new FieldErrorDTO("icon", "Bắt buộc phải chọn ảnh"))
            );
        }

        List<FieldErrorDTO> errors = new ArrayList<>();

        String contentType = icon.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            errors.add(new FieldErrorDTO("icon", "File phải là hình ảnh (png/jpg/...)"));
        }

        long maxBytes = 2L * 1024L * 1024L; // 2 MB
        if (icon.getSize() > maxBytes) {
            errors.add(new FieldErrorDTO("icon", "Kích thước ảnh không quá 2MB"));
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }
    }
}
