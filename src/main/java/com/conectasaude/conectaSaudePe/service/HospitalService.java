package com.conectasaude.conectaSaudePe.service;

import com.conectasaude.conectaSaudePe.dto.HospitalDTO;
import com.conectasaude.conectaSaudePe.entity.Hospital;
import com.conectasaude.conectaSaudePe.enums.StatusConsulta;
import com.conectasaude.conectaSaudePe.repository.ConsultaRepository;
import com.conectasaude.conectaSaudePe.repository.HospitalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HospitalService {

    @Autowired
    private HospitalRepository repository;

    @Autowired
    private ConsultaRepository consultaRepository;

    public HospitalDTO salvarHospital(HospitalDTO dto) {
        Hospital hospital = new Hospital();
        hospital.setNome(dto.getNome().trim());
        hospital.setEndereco(dto.getEndereco().trim());
        hospital.setTelefone(dto.getTelefone().trim());
        hospital.setEmail(
                dto.getEmail() != null && !dto.getEmail().isBlank()
                        ? dto.getEmail().trim()
                        : null
        );
        hospital.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        hospital.setEspecialidades(
                dto.getEspecialidades() != null ? new ArrayList<>(dto.getEspecialidades()) : new ArrayList<>()
        );

        return hospitalToDto(repository.save(hospital));
    }

    public List<HospitalDTO> listarHospitais() {
        return repository.findAll().stream()
                .map(this::hospitalToDto)
                .toList();
    }

    public HospitalDTO atualizarHospital(Long id, HospitalDTO dto) {
        Hospital hospital = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospital não encontrado com o ID: " + id));

        hospital.setNome(dto.getNome().trim());
        hospital.setEndereco(dto.getEndereco().trim());
        hospital.setTelefone(dto.getTelefone().trim());
        if (dto.getEmail() != null) {
            hospital.setEmail(
                    dto.getEmail().isBlank() ? null : dto.getEmail().trim()
            );
        }
        if (dto.getAtivo() != null) {
            hospital.setAtivo(dto.getAtivo());
        }
        if (dto.getEspecialidades() != null) {
            hospital.setEspecialidades(new ArrayList<>(dto.getEspecialidades()));
        }

        return hospitalToDto(repository.save(hospital));
    }

    public HospitalDTO desativarHospital(Long id) {
        Hospital hospital = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospital não encontrado com o ID: " + id));

        boolean possuiConsultaNaoCancelada = consultaRepository.existsByHospital_IdAndStatusNot(
                id, StatusConsulta.CANCELADA
        );
        if (possuiConsultaNaoCancelada) {
            throw new RuntimeException("Não é possível desativar o hospital pois existem consultas pendentes.");
        }

        hospital.setAtivo(false);
        return hospitalToDto(repository.save(hospital));
    }

    public List<HospitalDTO> listarHospitaisAtivos() {
        return repository.findAll().stream()
                .filter(hospital -> Boolean.TRUE.equals(hospital.getAtivo()))
                .map(this::hospitalToDto)
                .toList();
    }

    private HospitalDTO hospitalToDto(Hospital hospital) {
        HospitalDTO hospitalDto = new HospitalDTO();
        hospitalDto.setId(hospital.getId());
        hospitalDto.setNome(hospital.getNome());
        hospitalDto.setEndereco(hospital.getEndereco());
        hospitalDto.setTelefone(hospital.getTelefone());
        hospitalDto.setEmail(hospital.getEmail());
        hospitalDto.setAtivo(hospital.getAtivo());
        hospitalDto.setEspecialidades(
                hospital.getEspecialidades() != null ? new ArrayList<>(hospital.getEspecialidades()) : new ArrayList<>()
        );
        return hospitalDto;
    }
}