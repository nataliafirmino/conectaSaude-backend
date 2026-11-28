package com.conectasaude.conectaSaudePe.repository;
import com.conectasaude.conectaSaudePe.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByCpf(String cpf);

    Optional<Paciente> findByUsuario_Email(String email);

    Optional<Paciente> findByUsuarioId(Long idUsuario);
}
