package com.bidding.system.frontend.controller;

import com.bidding.system.frontend.model.UserDTO;
import com.bidding.system.frontend.model.UserRequestDTO;
import com.bidding.system.frontend.service.AuthRestClientService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    
    @Autowired
    private AuthRestClientService restService;
    
    @GetMapping("/")
    public String home(HttpSession session) {
        Object token = session.getAttribute("token");
        
        // Se não tiver logado, vai pro login
        if(token == null) {
            return "redirect:/login";
        }
        
        // SEGREDO AQUI: Muda de "index" para redirecionar para a sua Tela 4!
        return "redirect:/editais"; 
    }
    
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("credenciais", new UserRequestDTO());
        return "login";
    }
    
    @PostMapping("/logar")
    public String logar(@ModelAttribute UserRequestDTO credenciais, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            String token = restService.logar(credenciais);
            session.setAttribute("token", token);
            return "redirect:/";
        } catch (HttpStatusCodeException ex) {
            // Se o login falhar (ex: erro 401 ou 403 no back-end), mostramos uma mensagem genérica
            redirectAttributes.addFlashAttribute("erroServidor", "E-mail ou senha inválidos.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erroServidor", "Erro ao conectar com o servidor.");
            return "redirect:/login";
        }
    }
    
    @GetMapping("/registrar")
    public String registrar(Model model) {
        model.addAttribute("user", new UserDTO());
        return "registrar";
    }
    
    @PostMapping("/registrar")
    public String mandarRegistro(@ModelAttribute UserDTO user, RedirectAttributes redirectAttributes) {
        try {
            restService.registrar(user);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Cadastro realizado com sucesso! Faça o login.");
            return "redirect:/login";
        } catch (HttpStatusCodeException ex) {
            // Se o cadastro falhar, mostramos um erro amigável
            redirectAttributes.addFlashAttribute("erroServidor", "Erro ao cadastrar. Verifique os dados ou se o email já existe.");
            return "redirect:/registrar";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erroServidor", "Erro interno no servidor.");
            return "redirect:/registrar";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}