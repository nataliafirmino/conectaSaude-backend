package com.conectasaude.conectaSaudePe.controller;

import com.conectasaude.conectaSaudePe.dto.HospitalDTO;
import com.conectasaude.conectaSaudePe.service.HospitalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hospital")
public class HospitalController {

    @Autowired
    private HospitalService service;

    @PostMapping
    public ResponseEntity<HospitalDTO> criar(@RequestBody @Valid HospitalDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarHospital(dto));
    }

    @GetMapping
    public ResponseEntity<List<HospitalDTO>> listar() {
        return ResponseEntity.ok(service.listarHospitais());
    }

    @PutMapping("/{id}")
    public ResponseEntity<HospitalDTO> atualizar(@PathVariable Long id, @RequestBody @Valid HospitalDTO dto) {
        return ResponseEntity.ok(service.atualizarHospital(id, dto));
    }

    @PatchMapping("/desativar/{id}")
    public ResponseEntity<HospitalDTO> desativar(@PathVariable Long id) {
        return ResponseEntity.ok(service.desativarHospital(id));
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<HospitalDTO>> listarAtivos() {
        return ResponseEntity.ok(service.listarHospitaisAtivos());
    }
}