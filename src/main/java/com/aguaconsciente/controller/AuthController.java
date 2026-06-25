package com.aguaconsciente.controller;

import com.aguaconsciente.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Email ou senha inválidos. Verifique suas credenciais.");
        }
        if (logout != null) {
            model.addAttribute("success", "Você saiu com sucesso. Até logo!");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String passwordConfirm,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validações
        if (nome == null || nome.trim().length() < 3) {
            model.addAttribute("error", "Nome deve ter pelo menos 3 caracteres.");
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "auth/register";
        }

        if (!password.equals(passwordConfirm)) {
            model.addAttribute("error", "As senhas não coincidem.");
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "auth/register";
        }

        if (password.length() < 6) {
            model.addAttribute("error", "A senha deve ter pelo menos 6 caracteres.");
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "auth/register";
        }

        if (userService.existsByEmail(email)) {
            model.addAttribute("error", "Este email já está cadastrado. Tente fazer login.");
            model.addAttribute("nome", nome);
            return "auth/register";
        }

        try {
            userService.createUser(nome.trim(), email.trim().toLowerCase(), password);
            redirectAttributes.addFlashAttribute("success", "Conta criada com sucesso! Faça login para continuar.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", "Erro ao criar conta. Tente novamente.");
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "auth/register";
        }
    }
}
