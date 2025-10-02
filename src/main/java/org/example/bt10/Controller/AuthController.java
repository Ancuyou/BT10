package org.example.bt10.Controller;
import jakarta.servlet.http.HttpSession;
import org.example.bt10.Entities.User;
import org.example.bt10.Service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.example.bt10.Exception.AuthException;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private IUserService userService;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("user", new User());
        return "login"; // login.html
    }

    @PostMapping("/login")
    @ResponseBody
    public Map<String, String> processLogin(@ModelAttribute("user") User formUser,
                                            HttpSession session) {

        User dbUser = userService.findByUsername(formUser.getUsername());

        if (dbUser == null) {
            throw new AuthException("Tài khoản không tồn tại");
        }
        if (!dbUser.getPassword().equals(formUser.getPassword())) {
            throw new AuthException("Sai mật khẩu");
        }

        session.setAttribute("loggedUser", dbUser);

        Map<String, String> result = new HashMap<>();
        if ("ADMIN".equals(dbUser.getRole())) {
            result.put("redirectUrl", "/admin/ajax/home");
        } else {
            result.put("redirectUrl", "/user/ajax/home");
        }
        return result;
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }
}



