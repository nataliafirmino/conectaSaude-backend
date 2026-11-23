package com.conectasaude.conectaSaudePe.repository;
import com.conectasaude.conectaSaudePe.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
}