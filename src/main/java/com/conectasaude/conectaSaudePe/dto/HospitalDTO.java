package com.conectasaude.conectaSaudePe.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonPropertyOrder({
        "id",
        "nome",
        "endereco",
        "telefone",
        "ativo"
})
public class HospitalDTO {

    private Long id;

    @NotBlank(message = "O nome do hospital é obrigatório.")
    private String nome;

    @NotBlank(message = "O endereço do hospital é obrigatório.")
    private String endereco;

    @NotBlank(message = "O telefone do hospital é obrigatório.")
    private String telefone;

    private Boolean ativo;
}