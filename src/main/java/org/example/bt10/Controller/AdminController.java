package org.example.bt10.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("admin/ajax")
public class AdminController {
    @GetMapping("/category")
    public String showCategoryPage() {
        return "admin/views/category";
    }
    @GetMapping("/product")
    public String showProductPage() {return "admin/views/product";}
    @GetMapping("/home")
    public String showAdminHome() {
        return "admin/views/home"; // resources/templates/admin/views/home.html
    }
}
