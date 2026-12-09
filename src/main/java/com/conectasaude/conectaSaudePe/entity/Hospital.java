package com.conectasaude.conectaSaudePe.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hospital")
@Getter
@Setter
@NoArgsConstructor
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hospital")
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String endereco;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(nullable = false)
    private Boolean ativo = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "hospital_especialidade",
            joinColumns = @JoinColumn(name = "id_hospital")
    )
    @Column(name = "especialidade", nullable = false, length = 100)
    private List<String> especialidades = new ArrayList<>();

    @ManyToMany(mappedBy = "hospitais")
    private List<Medico> medicos;

    @OneToMany(mappedBy = "hospital")
    private List<Consulta> consultas;
}