package com.conectasaude.conectaSaudePe.controller;

import com.conectasaude.conectaSaudePe.dto.LoginDTO;
import com.conectasaude.conectaSaudePe.dto.SessaoUsuarioDTO;
import com.conectasaude.conectaSaudePe.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/auth")
    public ResponseEntity<SessaoUsuarioDTO> loginPaciente(@RequestBody @Valid LoginDTO dto, HttpSession session) {
        return ResponseEntity.status(HttpStatus.OK).body(authService.login(dto, session));
    }

    @PostMapping("/admin/auth")
    public ResponseEntity<SessaoUsuarioDTO> loginAdmin(@RequestBody @Valid LoginDTO dto, HttpSession session) {
        return ResponseEntity.status(HttpStatus.OK).body(authService.loginAdmin(dto, session));
    }

    @GetMapping("/auth/sessao")
    public ResponseEntity<SessaoUsuarioDTO> sessao(HttpSession session) {
        return ResponseEntity.ok(authService.obterSessao(session));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        authService.logout(session);
        return ResponseEntity.noContent().build();
    }
}