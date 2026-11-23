package com.conectasaude.conectaSaudePe.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonPropertyOrder({
        "id",
        "nome",
        "crm",
        "especialidade",
        "ativo",
        "idHospital",
        "hospitaisIds"
})
public class MedicoDTO {

    private Long id;

    @NotBlank(message = "O nome do médico é obrigatório.")
    private String nome;

    @NotBlank(message = "O CRM é obrigatório.")
    private String crm;

    @NotBlank(message = "A especialidade é obrigatória.")
    private String especialidade;

    private Boolean ativo;

    @NotNull(message = "O ID do hospital é obrigatório.")
    private Long idHospital;

    private List<Long> hospitaisIds;
}