package com.aguaconsciente.controller;

import com.aguaconsciente.entity.User;
import com.aguaconsciente.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/perfil-publico")
@RequiredArgsConstructor
public class PublicProfileController {

    private final UserService userService;

    /**
     * Exibe o perfil público de um usuário
     */
    @GetMapping("/{id}")
    public String viewPublicProfile(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Não exibe usuários banidos
        if (user.isBanido()) {
            throw new RuntimeException("Usuário banido");
        }

        model.addAttribute("perfilUser", user);
        model.addAttribute("iniciais", user.getInitials());
        model.addAttribute("nomeAbreviado", user.getNomeAbreviado());

        return "user/perfil-publico";
    }
}
