package com.conectasaude.conectaSaudePe.controller;

import com.conectasaude.conectaSaudePe.dto.ConsultaDTO;
import com.conectasaude.conectaSaudePe.enums.StatusConsulta;
import com.conectasaude.conectaSaudePe.service.ConsultaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/consulta")
public class ConsultaController {

    @Autowired
    private ConsultaService service;

    public record AtualizarStatusConsultaRequest(
            @NotNull(message = "O status é obrigatório.")
            StatusConsulta status
    ) {}

    @PostMapping
    public ResponseEntity<ConsultaDTO> agendar(@RequestBody @Valid ConsultaDTO dto) {
        ConsultaDTO consultaAgendada = service.agendarConsulta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(consultaAgendada);
    }

    @GetMapping
    public ResponseEntity<List<ConsultaDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarConsultas());
    }

    @GetMapping("/paciente/{idPaciente}")
    public ResponseEntity<List<ConsultaDTO>> listarPorPaciente(@PathVariable Long idPaciente) {
        return ResponseEntity.ok(service.listarPorPaciente(idPaciente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ConsultaDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelar(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ConsultaDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestBody @Valid AtualizarStatusConsultaRequest request
    ) {
        return ResponseEntity.ok(
                service.atualizarStatus(id, request.status())
        );
    }
}