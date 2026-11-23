package com.conectasaude.conectaSaudePe.repository;
import com.conectasaude.conectaSaudePe.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {
    List<Medico> findByHospitais_Id(Long idHospital);
}