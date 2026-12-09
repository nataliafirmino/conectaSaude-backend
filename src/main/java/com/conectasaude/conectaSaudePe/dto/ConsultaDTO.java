package com.conectasaude.conectaSaudePe.dto;

import com.conectasaude.conectaSaudePe.enums.StatusConsulta;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@JsonPropertyOrder({
        "id",
        "tipo",
        "dataAgendamento",
        "horaAgendamento",
        "status",
        "idPaciente",
        "nomePaciente",
        "cidadePaciente",
        "idHospital",
        "nomeHospital",
        "idMedico",
        "nomeMedico",
        "especialidadeMedico"
})
public class ConsultaDTO {

    private Long id;

    @NotBlank(message = "O tipo do agendamento é obrigatório.")
    private String tipo;

    @NotNull(message = "A data do agendamento é obrigatória.")
    private LocalDate dataAgendamento;

    @NotNull(message = "O horário do agendamento é obrigatório.")
    private LocalTime horaAgendamento;

    private StatusConsulta status;

    @NotNull(message = "O ID do paciente é obrigatório.")
    private Long idPaciente;

    private String nomePaciente;

    private String cidadePaciente;

    @NotNull(message = "O ID do hospital é obrigatório.")
    private Long idHospital;

    private String nomeHospital;

    @NotNull(message = "O ID do médico é obrigatório.")
    private Long idMedico;

    private String nomeMedico;
    private String especialidadeMedico;
}