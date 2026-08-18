package com.example.demo.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.RegisterForm;
import com.example.demo.service.UserService;

/**
 * ログイン画面と新規登録画面を管理するController。
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * トップURLからログイン画面へ移動する。
     */
    @GetMapping("/")
    public String showRoot() {
        return "redirect:/webshop";
    }

    /**
     * Spring SecurityのログインURLから自作画面へ移動する。
     */
    @GetMapping("/login")
    public String showLoginRedirect() {
        return "redirect:/webshop";
    }

    /**
     * ログイン画面を表示する。
     */
    @GetMapping("/webshop")
    public String showLoginPage() {
        return "login";
    }

    /**
     * 新規登録画面を表示する。
     */
    @GetMapping("/webshop/register")
    public String showRegisterPage(Model model) {

        if (!model.containsAttribute("registerForm")) {
            model.addAttribute(
                    "registerForm",
                    new RegisterForm()
            );
        }

        return "register";
    }

    /**
     * 新規ユーザーを登録する。
     */
    @PostMapping("/webshop/register")
    public String registerUser(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.register(form);

        } catch (IllegalArgumentException exception) {

            bindingResult.rejectValue(
                    "userId",
                    "duplicate.userId",
                    exception.getMessage()
            );

            return "register";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "ユーザー登録が完了しました。ログインしてください。"
        );

        return "redirect:/webshop";
    }
}