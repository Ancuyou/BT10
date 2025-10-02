package org.example.bt10.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user/ajax")
public class UserController {
    @GetMapping("/home")
    public String showUserHome() {
        return "user/views/home"; // resources/templates/user/views/home.html
    }
}
