package com.conectasaude.conectaSaudePe.controller;

import com.conectasaude.conectaSaudePe.dto.MedicoDTO;
import com.conectasaude.conectaSaudePe.service.MedicoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medico")
public class MedicoController {

    @Autowired
    private MedicoService service;

    @PostMapping
    public ResponseEntity<MedicoDTO> criar(@RequestBody @Valid MedicoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarMedico(dto));
    }

    @GetMapping
    public ResponseEntity<List<MedicoDTO>> listar() {
        return ResponseEntity.ok(service.listarMedicos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicoDTO> atualizar(@PathVariable Long id, @RequestBody @Valid MedicoDTO dto) {
        return ResponseEntity.ok(service.atualizarMedico(id, dto));
    }

    @PatchMapping("/desativar/{id}")
    public ResponseEntity<MedicoDTO> desativar(@PathVariable Long id) {
        return ResponseEntity.ok(service.desativarMedico(id));
    }

    @GetMapping("/hospital/{idHospital}")
    public ResponseEntity<List<MedicoDTO>> listarPorHospital(@PathVariable Long idHospital) {
        return ResponseEntity.ok(service.listarPorHospital(idHospital));
    }
}