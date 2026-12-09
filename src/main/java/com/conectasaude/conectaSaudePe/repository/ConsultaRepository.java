package com.conectasaude.conectaSaudePe.repository;

import com.conectasaude.conectaSaudePe.entity.Consulta;
import com.conectasaude.conectaSaudePe.enums.StatusConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByPacienteId(Long idPaciente);

    boolean existsByHospital_IdAndStatusNot(Long idHospital, StatusConsulta status);

    boolean existsByMedico_IdAndStatusNot(Long idMedico, StatusConsulta status);

    @Query("""
    SELECT c FROM Consulta c
    JOIN FETCH c.paciente p
    JOIN FETCH p.usuario
    JOIN FETCH c.hospital
    JOIN FETCH c.medico
""")
    List<Consulta> listarTodasComRelacionamentos();
}