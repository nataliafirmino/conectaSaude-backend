package com.conectasaude.conectaSaudePe.service;

import com.conectasaude.conectaSaudePe.dto.ConsultaDTO;
import com.conectasaude.conectaSaudePe.entity.Consulta;
import com.conectasaude.conectaSaudePe.entity.Hospital;
import com.conectasaude.conectaSaudePe.entity.Medico;
import com.conectasaude.conectaSaudePe.entity.Paciente;
import com.conectasaude.conectaSaudePe.enums.StatusConsulta;
import com.conectasaude.conectaSaudePe.repository.ConsultaRepository;
import com.conectasaude.conectaSaudePe.repository.HospitalRepository;
import com.conectasaude.conectaSaudePe.repository.MedicoRepository;
import com.conectasaude.conectaSaudePe.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    public ConsultaDTO agendarConsulta(ConsultaDTO dto) {
        Paciente paciente = pacienteRepository.findById(dto.getIdPaciente())
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado com o ID: " + dto.getIdPaciente()));

        Hospital hospital = hospitalRepository.findById(dto.getIdHospital())
                .orElseThrow(() -> new RuntimeException("Hospital não encontrado com o ID: " + dto.getIdHospital()));

        Medico medico = medicoRepository.findById(dto.getIdMedico())
                .orElseThrow(() -> new RuntimeException("Médico não encontrado com o ID: " + dto.getIdMedico()));

        if (!Boolean.TRUE.equals(hospital.getAtivo())) {
            throw new RuntimeException("Não é possível agendar consulta: o hospital está inativo.");
        }

        if (!Boolean.TRUE.equals(medico.getAtivo())) {
            throw new RuntimeException("Não é possível agendar consulta: o(a) médico(a) está inativo(a).");
        }

        boolean atendeNoHospital = medico.getHospitais() != null &&
                medico.getHospitais().stream().anyMatch(h -> h.getId().equals(hospital.getId()));

        if (!atendeNoHospital) {
            throw new RuntimeException("Não é possível agendar consulta: o(a) médico(a) não atende neste hospital.");
        }

        Consulta consulta = new Consulta();
        consulta.setTipo(dto.getTipo());
        consulta.setDataAgendamento(dto.getDataAgendamento());
        consulta.setHoraAgendamento(dto.getHoraAgendamento());
        consulta.setStatus(StatusConsulta.AGENDADA);
        consulta.setPaciente(paciente);
        consulta.setHospital(hospital);
        consulta.setMedico(medico);

        Consulta consultaSalva = consultaRepository.save(consulta);
        return ConsultaToDto(consultaSalva);
    }

    public List<ConsultaDTO> listarConsultas() {
        return consultaRepository.listarTodasComRelacionamentos().stream()
                .map(this::ConsultaToDto)
                .toList();
    }

    public List<ConsultaDTO> listarPorPaciente(Long idPaciente) {
        if (!pacienteRepository.existsById(idPaciente)) {
            throw new RuntimeException("Paciente não encontrado com o ID: " + idPaciente);
        }

        return consultaRepository.findByPacienteId(idPaciente).stream()
                .map(this::ConsultaToDto)
                .toList();
    }

    public ConsultaDTO cancelar(Long idConsulta) {
        Consulta consulta = consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada com o ID: " + idConsulta));

        consulta.setStatus(StatusConsulta.CANCELADA);
        Consulta consultaAtualizada = consultaRepository.save(consulta);
        return ConsultaToDto(consultaAtualizada);
    }

    public ConsultaDTO atualizarStatus(Long idConsulta, StatusConsulta novoStatus) {
        Consulta consulta = consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new RuntimeException(
                        "Consulta não encontrada com o ID: " + idConsulta
                ));

        if (novoStatus == null) {
            throw new RuntimeException("O novo status da consulta é obrigatório.");
        }

        if (consulta.getStatus() == StatusConsulta.CANCELADA) {
            throw new RuntimeException(
                    "Não é possível atualizar uma consulta cancelada."
            );
        }

        if (consulta.getStatus() == StatusConsulta.REALIZADA) {
            throw new RuntimeException(
                    "Não é possível atualizar uma consulta já realizada."
            );
        }

        if (novoStatus == StatusConsulta.AGENDADA) {
            throw new RuntimeException(
                    "Não é permitido retornar uma consulta para o status AGENDADA."
            );
        }

        consulta.setStatus(novoStatus);

        Consulta atualizada = consultaRepository.save(consulta);

        return ConsultaToDto(atualizada);
    }

    private boolean isExame(String tipo) {
        if (tipo == null) {
            return false;
        }
        return tipo.trim().toUpperCase().contains("EXAME");
    }

    private ConsultaDTO ConsultaToDto(Consulta consulta) {
        ConsultaDTO consultaDto = new ConsultaDTO();
        consultaDto.setId(consulta.getId());
        consultaDto.setTipo(consulta.getTipo());
        consultaDto.setDataAgendamento(consulta.getDataAgendamento());
        consultaDto.setHoraAgendamento(consulta.getHoraAgendamento());
        consultaDto.setStatus(consulta.getStatus());

        if (consulta.getPaciente() != null) {
            consultaDto.setIdPaciente(consulta.getPaciente().getId());
            consultaDto.setNomePaciente(
                    consulta.getPaciente().getUsuario() != null
                            ? consulta.getPaciente().getUsuario().getNome()
                            : null
            );
            consultaDto.setCidadePaciente(consulta.getPaciente().getCidadeOrigem());
        }

        if (consulta.getHospital() != null) {
            consultaDto.setIdHospital(consulta.getHospital().getId());
            consultaDto.setNomeHospital(consulta.getHospital().getNome());
        }

        boolean isExames = isExame(consulta.getTipo());

        if (consulta.getMedico() != null) {
            consultaDto.setIdMedico(consulta.getMedico().getId());
            if (isExames) {
                consultaDto.setNomeMedico("Equipe de Diagnóstico");
                consultaDto.setEspecialidadeMedico("Exame de imagem");
            } else {
                consultaDto.setNomeMedico(consulta.getMedico().getNome());
                consultaDto.setEspecialidadeMedico(consulta.getMedico().getEspecialidade());
            }
        } else if (isExames) {
            consultaDto.setNomeMedico("Equipe de Diagnóstico");
            consultaDto.setEspecialidadeMedico("Exame de imagem");
        }

        return consultaDto;
    }
}