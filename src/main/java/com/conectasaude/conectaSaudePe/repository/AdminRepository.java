package com.conectasaude.conectaSaudePe.repository;

import com.conectasaude.conectaSaudePe.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByUsuario_Email(String email);
}