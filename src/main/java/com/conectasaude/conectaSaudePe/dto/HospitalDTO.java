package com.conectasaude.conectaSaudePe.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonPropertyOrder({
        "id",
        "nome",
        "endereco",
        "telefone",
        "email",
        "ativo",
        "especialidades"
})
public class HospitalDTO {

    private Long id;

    @NotBlank(message = "O nome do hospital é obrigatório.")
    private String nome;

    @NotBlank(message = "O endereço do hospital é obrigatório.")
    private String endereco;

    @NotBlank(message = "O telefone do hospital é obrigatório.")
    private String telefone;

    private String email;

    private Boolean ativo;

    private List<String> especialidades;
}