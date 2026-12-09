package com.conectasaude.conectaSaudePe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@JsonPropertyOrder({
        "id",
        "nome",
        "cpf",
        "dataNascimento",
        "email",
        "telefone",
        "cidadeOrigem"
})
public class PacienteDTO {
    private Long id;

    @NotBlank(message = "O nome é obrigatório.")
    private String nome;

    private String cpf;

    private LocalDate dataNascimento;

    private String telefone;

    private String cidadeOrigem;

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "E-mail inválido.")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;
}
