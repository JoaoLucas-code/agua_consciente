package com.aguaconsciente.controller;

import com.aguaconsciente.entity.*;
import com.aguaconsciente.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final DicaService dicaService;
    private final ConteudoEducativoService conteudoService;
    private final ComunidadeService comunidadeService;

    private User getAdmin(Authentication auth) {
        return userService.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Admin não encontrado"));
    }

    // ===== DASHBOARD =====
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalAtivos", userService.countAtivos());
        model.addAttribute("totalBanidos", userService.countBanidos());
        model.addAttribute("totalDicas", dicaService.countTotal());
        model.addAttribute("totalConteudos", conteudoService.countTotal());
        model.addAttribute("totalMensagens", comunidadeService.countTotal());
        model.addAttribute("mensagensDenunciadas", comunidadeService.countDenunciadas());
        model.addAttribute("ultimosMensagens", comunidadeService.findLatest5Messages());
        return "admin/dashboard";
    }

    // ===== USUÁRIOS =====
    @GetMapping("/usuarios")
    public String usuarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String busca,
            Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        var usersPage = (busca != null && !busca.isBlank())
                ? userService.search(busca, page, 15)
                : userService.findAll(page, 15);
        model.addAttribute("usuarios", usersPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", usersPage.getTotalPages());
        model.addAttribute("totalElements", usersPage.getTotalElements());
        model.addAttribute("busca", busca);
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/ativar")
    public String ativarUsuario(@PathVariable Long id, RedirectAttributes ra) {
        User user = userService.findById(id).orElseThrow();
        user.setAtivo(true);
        userService.save(user);
        ra.addFlashAttribute("success", "Usuário ativado com sucesso.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/desativar")
    public String desativarUsuario(@PathVariable Long id, RedirectAttributes ra) {
        User user = userService.findById(id).orElseThrow();
        user.setAtivo(false);
        userService.save(user);
        ra.addFlashAttribute("success", "Usuário desativado.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/banir")
    public String banirUsuario(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Violação dos termos de uso") String motivo,
            RedirectAttributes ra) {
        userService.banirUsuario(id, motivo);
        ra.addFlashAttribute("success", "Usuário banido com sucesso.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/desbanir")
    public String desbanirUsuario(@PathVariable Long id, RedirectAttributes ra) {
        userService.desbanirUsuario(id);
        ra.addFlashAttribute("success", "Usuário desbanido com sucesso.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/tornar-admin")
    public String tornarAdmin(@PathVariable Long id, RedirectAttributes ra) {
        User user = userService.findById(id).orElseThrow();
        user.setRole(User.Role.ADMIN);
        userService.save(user);
        ra.addFlashAttribute("success", "Usuário promovido a administrador.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/remover-admin")
    public String removerAdmin(@PathVariable Long id, RedirectAttributes ra) {
        User user = userService.findById(id).orElseThrow();
        user.setRole(User.Role.USER);
        userService.save(user);
        ra.addFlashAttribute("success", "Permissão de admin removida.");
        return "redirect:/admin/usuarios";
    }

    // ===== DICAS =====
    @GetMapping("/dicas")
    public String dicas(
            @RequestParam(defaultValue = "0") int page,
            Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        var page_ = dicaService.findAllAdmin(page, 10);
        model.addAttribute("dicas", page_.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", page_.getTotalPages());
        model.addAttribute("totalElements", page_.getTotalElements());
        return "admin/dicas";
    }

    @GetMapping("/dicas/nova")
    public String novaDicaForm(Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        model.addAttribute("dica", new Dica());
        model.addAttribute("categorias", Dica.Categoria.values());
        model.addAttribute("icones", Dica.IconeFontAwesome.values());
        model.addAttribute("cores", Dica.CorBadge.values());
        return "admin/dica-form";
    }

    @PostMapping("/dicas")
    public String criarDica(
            @RequestParam String titulo,
            @RequestParam String descricao,
            @RequestParam String conteudo,
            @RequestParam(required = false) String imagem,
            @RequestParam(required = false, defaultValue = "SISTEMAS_IRRIGACAO") String categoria,
            @RequestParam(required = false, defaultValue = "LIGHTBULB") String icone,
            @RequestParam(required = false, defaultValue = "PRIMARY") String corBadge,
            RedirectAttributes ra) {

        try {
            Dica dica = new Dica();
            dica.setTitulo(titulo);
            dica.setDescricao(descricao);
            dica.setConteudo(conteudo);
            dica.setImagem(imagem);
            
            // Conversão segura dos enums
            try {
                dica.setCategoria(Dica.Categoria.valueOf(categoria));
            } catch (IllegalArgumentException e) {
                dica.setCategoria(Dica.Categoria.SISTEMAS_IRRIGACAO);
            }
            
            try {
                dica.setIcone(Dica.IconeFontAwesome.valueOf(icone));
            } catch (IllegalArgumentException e) {
                dica.setIcone(Dica.IconeFontAwesome.LIGHTBULB);
            }
            
            try {
                dica.setCorBadge(Dica.CorBadge.valueOf(corBadge));
            } catch (IllegalArgumentException e) {
                dica.setCorBadge(Dica.CorBadge.PRIMARY);
            }
            
            dicaService.save(dica);
            ra.addFlashAttribute("success", "Dica criada com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erro ao criar dica: " + e.getMessage());
        }
        
        return "redirect:/admin/dicas";
    }

    @GetMapping("/dicas/{id}/editar")
    public String editarDicaForm(@PathVariable Long id, Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        model.addAttribute("dica", dicaService.findById(id).orElseThrow());
        model.addAttribute("categorias", Dica.Categoria.values());
        model.addAttribute("icones", Dica.IconeFontAwesome.values());
        model.addAttribute("cores", Dica.CorBadge.values());
        return "admin/dica-form";
    }

    @PostMapping("/dicas/{id}")
    public String atualizarDica(
            @PathVariable Long id,
            @RequestParam String titulo,
            @RequestParam String descricao,
            @RequestParam String conteudo,
            @RequestParam(required = false) String imagem,
            @RequestParam(required = false, defaultValue = "SISTEMAS_IRRIGACAO") String categoria,
            @RequestParam(required = false, defaultValue = "LIGHTBULB") String icone,
            @RequestParam(required = false, defaultValue = "PRIMARY") String corBadge,
            RedirectAttributes ra) {

        try {
            Dica dica = dicaService.findById(id).orElseThrow();
            dica.setTitulo(titulo);
            dica.setDescricao(descricao);
            dica.setConteudo(conteudo);
            if (imagem != null && !imagem.isBlank()) dica.setImagem(imagem);
            
            // Conversão segura dos enums
            try {
                dica.setCategoria(Dica.Categoria.valueOf(categoria));
            } catch (IllegalArgumentException e) {
                dica.setCategoria(Dica.Categoria.SISTEMAS_IRRIGACAO);
            }
            
            try {
                dica.setIcone(Dica.IconeFontAwesome.valueOf(icone));
            } catch (IllegalArgumentException e) {
                dica.setIcone(Dica.IconeFontAwesome.LIGHTBULB);
            }
            
            try {
                dica.setCorBadge(Dica.CorBadge.valueOf(corBadge));
            } catch (IllegalArgumentException e) {
                dica.setCorBadge(Dica.CorBadge.PRIMARY);
            }
            
            dicaService.save(dica);
            ra.addFlashAttribute("success", "Dica atualizada com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erro ao atualizar dica: " + e.getMessage());
        }
        
        return "redirect:/admin/dicas";
    }

    @PostMapping("/dicas/{id}/deletar")
    public String deletarDica(@PathVariable Long id, RedirectAttributes ra) {
        dicaService.deleteById(id);
        ra.addFlashAttribute("success", "Dica removida com sucesso.");
        return "redirect:/admin/dicas";
    }

    @PostMapping("/dicas/{id}/toggle")
    public String toggleDica(@PathVariable Long id, RedirectAttributes ra) {
        dicaService.toggleAtiva(id);
        ra.addFlashAttribute("success", "Status da dica atualizado.");
        return "redirect:/admin/dicas";
    }

    // ===== CONTEÚDOS =====
    @GetMapping("/conteudos")
    public String conteudos(
            @RequestParam(defaultValue = "0") int page,
            Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        var cp = conteudoService.findAllAdmin(page, 10);
        model.addAttribute("conteudos", cp.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", cp.getTotalPages());
        model.addAttribute("totalElements", cp.getTotalElements());
        return "admin/conteudos";
    }

    @GetMapping("/conteudos/novo")
    public String novoConteudoForm(Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        model.addAttribute("conteudo", new ConteudoEducativo());
        model.addAttribute("niveis", ConteudoEducativo.Nivel.values());
        return "admin/conteudo-form";
    }

    @PostMapping("/conteudos")
    public String criarConteudo(
            @RequestParam String titulo,
            @RequestParam String descricao,
            @RequestParam String conteudo,
            @RequestParam(required = false) String videoUrl,
            @RequestParam(required = false, defaultValue = "BASICO") String nivel,
            @RequestParam(required = false, defaultValue = "5") Integer tempoLeitura,
            RedirectAttributes ra) {

        try {
            ConteudoEducativo ce = new ConteudoEducativo();
            ce.setTitulo(titulo);
            ce.setDescricao(descricao);
            ce.setConteudo(conteudo);
            ce.setVideoUrl(videoUrl);
            ce.setNivel(ConteudoEducativo.Nivel.valueOf(nivel));
            ce.setTempoLeitura(tempoLeitura);
            conteudoService.save(ce);

            ra.addFlashAttribute("success", "Conteúdo criado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erro ao criar conteúdo: " + e.getMessage());
        }
        
        return "redirect:/admin/conteudos";
    }

    @GetMapping("/conteudos/{id}/editar")
    public String editarConteudoForm(@PathVariable Long id, Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        model.addAttribute("conteudo", conteudoService.findById(id).orElseThrow());
        model.addAttribute("niveis", ConteudoEducativo.Nivel.values());
        return "admin/conteudo-form";
    }

    @PostMapping("/conteudos/{id}")
    public String atualizarConteudo(
            @PathVariable Long id,
            @RequestParam String titulo,
            @RequestParam String descricao,
            @RequestParam String conteudo,
            @RequestParam(required = false) String videoUrl,
            @RequestParam(required = false, defaultValue = "BASICO") String nivel,
            @RequestParam(required = false, defaultValue = "5") Integer tempoLeitura,
            RedirectAttributes ra) {

        try {
            ConteudoEducativo ce = conteudoService.findById(id).orElseThrow();
            ce.setTitulo(titulo);
            ce.setDescricao(descricao);
            ce.setConteudo(conteudo);
            ce.setVideoUrl(videoUrl);
            ce.setNivel(ConteudoEducativo.Nivel.valueOf(nivel));
            ce.setTempoLeitura(tempoLeitura);
            conteudoService.save(ce);

            ra.addFlashAttribute("success", "Conteúdo atualizado!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erro ao atualizar conteúdo: " + e.getMessage());
        }
        
        return "redirect:/admin/conteudos";
    }

    @PostMapping("/conteudos/{id}/deletar")
    public String deletarConteudo(@PathVariable Long id, RedirectAttributes ra) {
        conteudoService.deleteById(id);
        ra.addFlashAttribute("success", "Conteúdo removido.");
        return "redirect:/admin/conteudos";
    }

    // ===== COMUNIDADE =====
    @GetMapping("/comunidade")
    public String comunidade(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String filtro,
            Authentication auth, Model model) {
        model.addAttribute("admin", getAdmin(auth));
        var mp = "denunciadas".equals(filtro)
                ? comunidadeService.findDenunciadas(page, 20)
                : comunidadeService.findAll(page, 20);
        model.addAttribute("mensagens", mp.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", mp.getTotalPages());
        model.addAttribute("totalElements", mp.getTotalElements());
        model.addAttribute("filtro", filtro);
        model.addAttribute("totalDenunciadas", comunidadeService.countDenunciadas());
        return "admin/comunidade";
    }

    @PostMapping("/comunidade/{id}/remover")
    public String removerMensagem(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Conteúdo inadequado") String motivo,
            RedirectAttributes ra) {
        comunidadeService.removerMensagem(id, motivo);
        ra.addFlashAttribute("success", "Mensagem removida.");
        return "redirect:/admin/comunidade";
    }

    @PostMapping("/comunidade/{id}/deletar")
    public String deletarMensagem(@PathVariable Long id, RedirectAttributes ra) {
        comunidadeService.deleteById(id);
        ra.addFlashAttribute("success", "Mensagem excluída permanentemente.");
        return "redirect:/admin/comunidade";
    }
}