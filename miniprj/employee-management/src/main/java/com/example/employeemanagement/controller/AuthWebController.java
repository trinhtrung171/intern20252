package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.RegisterRequest;
import com.example.employeemanagement.exception.UsernameAlreadyExistsException;
import com.example.employeemanagement.service.AppUserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Module 9: Giao diện web đăng nhập / đăng ký tài khoản.
 * - GET  /login    : trang đăng nhập (form login xử lý bởi Spring Security)
 * - GET  /register : form đăng ký tài khoản mới
 * - POST /register : tạo tài khoản (vai trò USER) rồi chuyển về trang đăng nhập
 */
@Controller
public class AuthWebController {

    private final AppUserService appUserService;

    public AuthWebController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Tên đăng nhập hoặc mật khẩu không đúng");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Bạn đã đăng xuất thành công");
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerForm", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterRequest form,
                           BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            appUserService.register(form);
        } catch (UsernameAlreadyExistsException e) {
            model.addAttribute("registerError", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }
}