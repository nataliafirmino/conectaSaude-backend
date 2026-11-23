package com.conectasaude.conectaSaudePe.controller;

import com.conectasaude.conectaSaudePe.dto.AdminDTO;
import com.conectasaude.conectaSaudePe.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService service;

    @PostMapping
    public ResponseEntity<AdminDTO> criar(@RequestBody @Valid AdminDTO dto) {
        AdminDTO novoAdmin = service.salvarAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoAdmin);
    }

    @GetMapping
    public ResponseEntity<List<AdminDTO>> listar() {
        return ResponseEntity.ok(service.listarAdmin());
    }
}