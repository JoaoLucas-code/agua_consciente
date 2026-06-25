package com.aguaconsciente.controller;

import com.aguaconsciente.entity.Irrigacao;
import com.aguaconsciente.entity.User;
import com.aguaconsciente.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final DicaService dicaService;
    private final ConteudoEducativoService conteudoService;
    private final ComunidadeService comunidadeService;
    private final IrrigacaoService irrigacaoService;

    private User getUser(Authentication auth) {
        return userService.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @GetMapping("/home")
    public String home(Authentication auth, Model model) {
        User user = getUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("dicas", dicaService.findTop3());
        model.addAttribute("conteudos", conteudoService.findTop3());
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalDicas", dicaService.countAll());
        model.addAttribute("ultimasMensagens", comunidadeService.findLatest5Messages());
        return "user/home";
    }

    @GetMapping("/calculadora")
    public String calculadora(Authentication auth, Model model) {
        model.addAttribute("user", getUser(auth));
        return "user/calculadora";
    }

    @PostMapping("/calculadora/calcular")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> calcularConsumoIrrigacao(
            @RequestParam Double areaMetrosQuadrados,
            @RequestParam String tipoCultivo,
            @RequestParam String sistemaIrrigacao,
            @RequestParam String climaRegiao,
            Authentication auth) {

        try {
            User user = getUser(auth);

            // Converter Strings para Enums
            Irrigacao.TipoCultivo cultivo = Irrigacao.TipoCultivo.valueOf(tipoCultivo);
            Irrigacao.SistemaIrrigacao sistema = Irrigacao.SistemaIrrigacao.valueOf(sistemaIrrigacao);
            Irrigacao.ClimaRegiao clima = Irrigacao.ClimaRegiao.valueOf(climaRegiao);

            // Criar irrigação
            Irrigacao irrigacao = irrigacaoService.criar(
                    user,
                    areaMetrosQuadrados,
                    cultivo,
                    sistema,
                    clima
            );

            // Comparação entre sistemas
            Map<String, Object> comparativeSistemas =
                    irrigacaoService.compararSistemas(
                            areaMetrosQuadrados,
                            cultivo,
                            clima
                    );

            // Resposta
            Map<String, Object> response = new HashMap<>();

            response.put("id", irrigacao.getId());
            response.put("areaMetrosQuadrados", irrigacao.getAreaMetrosQuadrados());
            response.put("cultivo", cultivo.descricao);
            response.put("sistema", sistema.descricao);
            response.put("eficiencia", sistema.eficiencia + "%");
            response.put("clima", clima.descricao);
            response.put("et0", clima.et0 + " mm/dia");
            response.put("consumoDiario",
                    Math.round(irrigacao.getConsumoDiario() * 10.0) / 10.0 + " L/dia");
            response.put("consumoSemanal",
                    Math.round(irrigacao.getConsumoSemanal() * 10.0) / 10.0 + " L/semana");
            response.put("consumoMensal",
                    Math.round(irrigacao.getConsumoMensal() * 10.0) / 10.0 + " L/mês");
            response.put("comparativoSistemas", comparativeSistemas);
            response.put("dataCriacao", irrigacao.getDataCriacao());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("erro", "Erro ao calcular: " + e.getMessage());

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/dicas")
    public String dicas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String busca,
            Authentication auth,
            Model model) {

        model.addAttribute("user", getUser(auth));

        var dicasPage = (busca != null && !busca.isBlank())
                ? dicaService.search(busca, page, 6)
                : dicaService.findAll(page, 6);

        model.addAttribute("dicas", dicasPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", dicasPage.getTotalPages());
        model.addAttribute("totalElements", dicasPage.getTotalElements());
        model.addAttribute("hasNext", dicasPage.hasNext());
        model.addAttribute("hasPrev", page > 0);
        model.addAttribute("busca", busca);

        return "user/dicas";
    }

    @GetMapping("/conteudo")
    public String conteudo(
            @RequestParam(defaultValue = "0") int page,
            Authentication auth,
            Model model) {

        model.addAttribute("user", getUser(auth));

        var cp = conteudoService.findAll(page, 6);

        model.addAttribute("conteudos", cp.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", cp.getTotalPages());
        model.addAttribute("hasNext", cp.hasNext());
        model.addAttribute("hasPrev", page > 0);

        return "user/conteudo";
    }

    @GetMapping("/comunidade")
    public String comunidade(Authentication auth, Model model) {
        model.addAttribute("user", getUser(auth));
        model.addAttribute("mensagens", comunidadeService.findLatest50Messages());
        return "user/comunidade";
    }

    @PostMapping("/comunidade/mensagem")
    public String enviarMensagem(
            @RequestParam String conteudo,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        User user = getUser(auth);

        if (conteudo == null || conteudo.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "A mensagem não pode estar vazia."
            );
            return "redirect:/comunidade";
        }

        if (conteudo.length() > 500) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Mensagem muito longa (máx. 500 caracteres)."
            );
            return "redirect:/comunidade";
        }

        comunidadeService.enviarMensagem(user, conteudo.trim());

        return "redirect:/comunidade";
    }

    @PostMapping("/comunidade/{id}/denunciar")
    public String denunciarMensagem(
            @PathVariable Long id,
            RedirectAttributes ra) {

        comunidadeService.denunciarMensagem(id);

        ra.addFlashAttribute(
                "success",
                "Mensagem denunciada. Nossa equipe irá analisá-la."
        );

        return "redirect:/comunidade";
    }

    @GetMapping("/perfil")
    public String perfil(Authentication auth, Model model) {
        model.addAttribute("user", getUser(auth));
        return "user/perfil";
    }

    @PostMapping("/perfil/atualizar")
    public String atualizarPerfil(
            @RequestParam String nome,
            @RequestParam(required = false) String bio,
            @RequestParam(defaultValue = "150.0") Double metaConsumoDiario,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        User user = getUser(auth);

        if (nome == null || nome.trim().length() < 3) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Nome deve ter pelo menos 3 caracteres."
            );
            return "redirect:/perfil";
        }

        user.setNome(nome.trim());
        user.setBio(bio);
        user.setMetaConsumoDiario(metaConsumoDiario);

        userService.save(user);

        redirectAttributes.addFlashAttribute(
                "success",
                "Perfil atualizado com sucesso!"
        );

        return "redirect:/perfil";
    }

    @PostMapping("/perfil/senha")
    public String alterarSenha(
            @RequestParam String senhaAtual,
            @RequestParam String novaSenha,
            @RequestParam String novaSenhaConfirm,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        User user = getUser(auth);

        if (!novaSenha.equals(novaSenhaConfirm)) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "As novas senhas não coincidem."
            );
            return "redirect:/perfil";
        }

        if (novaSenha.length() < 6) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "A nova senha deve ter pelo menos 6 caracteres."
            );
            return "redirect:/perfil";
        }

        try {
            userService.alterarSenha(user, novaSenha);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Senha alterada com sucesso!"
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erro ao alterar senha."
            );
        }

        return "redirect:/perfil";
    }
}