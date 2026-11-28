package com.conectasaude.conectaSaudePe.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonPropertyOrder({
        "id",
        "nome",
        "email",
        "perfil",
        "autenticado"
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SessaoUsuarioDTO {

    private Long id;
    private Long idPaciente;
    private String nome;
    private String email;
    private String perfil;
    private boolean autenticado;
}