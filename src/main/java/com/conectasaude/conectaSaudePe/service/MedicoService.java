package com.conectasaude.conectaSaudePe.service;

import com.conectasaude.conectaSaudePe.dto.MedicoDTO;
import com.conectasaude.conectaSaudePe.entity.Hospital;
import com.conectasaude.conectaSaudePe.entity.Medico;
import com.conectasaude.conectaSaudePe.enums.StatusConsulta;
import com.conectasaude.conectaSaudePe.repository.ConsultaRepository;
import com.conectasaude.conectaSaudePe.repository.HospitalRepository;
import com.conectasaude.conectaSaudePe.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MedicoService {

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private ConsultaRepository consultaRepository;

    public MedicoDTO salvarMedico(MedicoDTO dto) {
        List<Hospital> hospitais = buscarHospitais(dto);

        Medico medico = new Medico();
        medico.setNome(dto.getNome());
        medico.setCrm(dto.getCrm());
        medico.setEspecialidade(dto.getEspecialidade());
        medico.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        medico.setHospitais(hospitais);

        return medicoToDto(medicoRepository.save(medico));
    }

    public List<MedicoDTO> listarMedicos() {
        return medicoRepository.findAll().stream()
                .map(this::medicoToDto)
                .toList();
    }

    public MedicoDTO atualizarMedico(Long id, MedicoDTO dto) {
        Medico medico = medicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Médico não encontrado com o ID: " + id));

        List<Hospital> hospitais = buscarHospitais(dto);

        medico.setNome(dto.getNome());
        medico.setCrm(dto.getCrm());
        medico.setEspecialidade(dto.getEspecialidade());
        if (dto.getAtivo() != null) {
            medico.setAtivo(dto.getAtivo());
        }
        medico.setHospitais(hospitais);

        return medicoToDto(medicoRepository.save(medico));
    }

    public MedicoDTO desativarMedico(Long id) {
        Medico medico = medicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Médico não encontrado com o ID: " + id));

        boolean possuiConsultaNaoCancelada = consultaRepository.existsByMedico_IdAndStatusNot(
                id, StatusConsulta.CANCELADA
        );
        if (possuiConsultaNaoCancelada) {
            throw new RuntimeException("Não é possível desativar o(a) médico(a) pois existem consultas pendentes.");
        }

        medico.setAtivo(false);
        return medicoToDto(medicoRepository.save(medico));
    }

    private List<Hospital> buscarHospitais(MedicoDTO dto) {
        List<Long> idsHospitais = new ArrayList<>();
        if (dto.getHospitaisIds() != null && !dto.getHospitaisIds().isEmpty()) {
            idsHospitais.addAll(dto.getHospitaisIds());
        }
        if (dto.getIdHospital() != null && !idsHospitais.contains(dto.getIdHospital())) {
            idsHospitais.add(dto.getIdHospital());
        }

        List<Hospital> hospitais = new ArrayList<>();
        for (Long idHosp : idsHospitais) {
            Hospital hospital = hospitalRepository.findById(idHosp)
                    .orElseThrow(() -> new RuntimeException("Hospital não encontrado com o ID: " + idHosp));
            hospitais.add(hospital);
        }
        return hospitais;
    }

    public List<MedicoDTO> listarPorHospital(Long idHospital) {
        if (!hospitalRepository.existsById(idHospital)) {
            throw new RuntimeException("Hospital não encontrado com o ID: " + idHospital);
        }

        return medicoRepository.findByHospitais_Id(idHospital).stream()
                .filter(medico -> Boolean.TRUE.equals(medico.getAtivo()))
                .map(this::medicoToDto)
                .toList();
    }

    private MedicoDTO medicoToDto(Medico medico) {
        MedicoDTO medicoDto = new MedicoDTO();
        medicoDto.setId(medico.getId());
        medicoDto.setNome(medico.getNome());
        medicoDto.setCrm(medico.getCrm());
        medicoDto.setEspecialidade(medico.getEspecialidade());
        medicoDto.setAtivo(medico.getAtivo());

        if (medico.getHospitais() != null && !medico.getHospitais().isEmpty()) {
            List<Long> ids = medico.getHospitais().stream().map(Hospital::getId).toList();
            medicoDto.setHospitaisIds(ids);
            medicoDto.setIdHospital(ids.get(0));
        }
        return medicoDto;
    }
}