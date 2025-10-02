package org.example.bt10.Models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {
    // null khi create, set khi edit
    private Long categoryId;
    @NotBlank(message = "Tên category không được để trống")
    @Size(min = 3, max = 50, message = "Tên category phải từ 3 đến 50 ký tự")
    private String categoryName;
    // file optional -> validate riêng
    private MultipartFile icon;
}
