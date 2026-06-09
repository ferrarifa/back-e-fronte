package com.bidding.system.frontend.controller;

import com.bidding.system.frontend.model.EditalDTO;
import com.bidding.system.frontend.service.AuthRestClientService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class EditalController {

    @Autowired
    private AuthRestClientService restService;

    @GetMapping("/editais")
    public String listar(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        // 1. Pega o token da sessão do usuário logado
        String token = (String) session.getAttribute("token");
        
        // 2. Se não tiver token, manda de volta pro login
        if (token == null) {
            redirectAttributes.addFlashAttribute("erroServidor", "Faça login para acessar os editais.");
            return "redirect:/login";
        }

        try {
            // 3. Usa o método que já existe no seu AuthRestClientService para buscar no back-end
            List<EditalDTO> lista = restService.listarEditais(token);
            
            // 4. Envia a lista de editais para a tela HTML
            model.addAttribute("editais", lista);
            
            return "editais"; // O Spring vai procurar o arquivo templates/editais.html
            
        } catch (Exception e) {
            // Se der erro de conexão, abre a tela de editais mesmo assim, mas com uma mensagem de erro
            model.addAttribute("erro", "Não foi possível carregar os editais do servidor.");
            return "editais";
        }
    }
    
    // ---------------- TELA 5: CRIAR EDITAL ----------------

    // Rota para abrir a tela HTML de criar edital
    @GetMapping("/editais/novo")
    public String telaCriarEdital(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String token = (String) session.getAttribute("token");
        if (token == null) return "redirect:/login";

        model.addAttribute("edital", new EditalDTO());
        return "novo-edital"; // Vai chamar a Tela 5
    }

    // Rota que recebe os dados do formulário e salva
    @PostMapping("/editais/novo")
    public String salvarEdital(
            @ModelAttribute EditalDTO edital,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        String token = (String) session.getAttribute("token");
        try {
            restService.criarEdital(edital, token);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Edital publicado com sucesso!");
            return "redirect:/editais"; // Volta para a tela 4 (lista)
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erroServidor", "Erro ao criar edital. Você tem permissão de COMPRADOR?");
            return "redirect:/editais/novo";
        }
    }
    
    // ---------------- TELA 6: DAR LANCE ----------------

    @GetMapping("/lances/novo")
    public String telaDarLance(
            @org.springframework.web.bind.annotation.RequestParam Long idEdital, 
            HttpSession session, 
            Model model) {
            
        String token = (String) session.getAttribute("token");
        if (token == null) return "redirect:/login";

        // Passamos o ID do edital e um objeto de Lance vazio para a tela
        model.addAttribute("idEdital", idEdital);
        model.addAttribute("lance", new com.bidding.system.frontend.model.LanceDTO());
        
        return "novo-lance"; // Chama a Tela 6
    }

    @PostMapping("/lances/novo")
    public String salvarLance(
            @org.springframework.web.bind.annotation.RequestParam Long idEdital,
            @ModelAttribute com.bidding.system.frontend.model.LanceDTO lance,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        String token = (String) session.getAttribute("token");
        try {
            restService.cadastrarLance(idEdital, lance, token);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Lance enviado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erroServidor", "Erro ao enviar lance. Verifique se você é FORNECEDOR e se o edital está aberto.");
        }
        return "redirect:/editais"; // Volta para a lista
    }
}