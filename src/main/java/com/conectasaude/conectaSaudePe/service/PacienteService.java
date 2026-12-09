package com.conectasaude.conectaSaudePe.service;

import com.conectasaude.conectaSaudePe.dto.PacienteDTO;
import com.conectasaude.conectaSaudePe.entity.Paciente;
import com.conectasaude.conectaSaudePe.entity.Usuario;
import com.conectasaude.conectaSaudePe.repository.PacienteRepository;
import com.conectasaude.conectaSaudePe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository repository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public PacienteDTO salvarPaciente(PacienteDTO dto) {
        if (usuarioRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("E-mail já cadastrado!");
        }

        if (dto.getCpf() == null || dto.getCpf().isBlank()) {
            throw new RuntimeException("O CPF é obrigatório.");
        }

        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            throw new RuntimeException("A senha é obrigatória.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setPerfil("ROLE_PACIENTE");

        Paciente paciente = new Paciente();
        paciente.setCpf(dto.getCpf());
        paciente.setDataNascimento(dto.getDataNascimento());
        paciente.setTelefone(dto.getTelefone());
        paciente.setCidadeOrigem(dto.getCidadeOrigem());
        paciente.setUsuario(usuario);

        Paciente pacienteSalvo = repository.save(paciente);
        return pacienteToDto(pacienteSalvo);
    }

    public List<PacienteDTO> listarPacientes() {
        return repository.findAll().stream()
                .map(this::pacienteToDto)
                .collect(Collectors.toList());
    }

    public PacienteDTO atualizarPaciente(Long id, PacienteDTO dto) {
        Paciente paciente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado com o ID: " + id));

        Usuario usuario = paciente.getUsuario();
        if (usuario == null) {
            throw new RuntimeException("Usuário vinculado ao paciente não encontrado.");
        }

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            String novoEmail = dto.getEmail().trim();
            usuarioRepository.findByEmail(novoEmail)
                    .filter(outro -> !outro.getId().equals(usuario.getId()))
                    .ifPresent(outro -> {
                        throw new RuntimeException("E-mail já cadastrado por outro usuário.");
                    });
            usuario.setEmail(novoEmail);
        }

        if (dto.getNome() != null && !dto.getNome().isBlank()) {
            usuario.setNome(dto.getNome().trim());
        }

        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        if (dto.getDataNascimento() != null) {
            paciente.setDataNascimento(dto.getDataNascimento());
        }
        if (dto.getTelefone() != null) {
            paciente.setTelefone(dto.getTelefone());
        }
        if (dto.getCidadeOrigem() != null) {
            paciente.setCidadeOrigem(dto.getCidadeOrigem());
        }

        Paciente pacienteAtualizado = repository.save(paciente);
        return pacienteToDto(pacienteAtualizado);
    }

    public PacienteDTO buscarPacientePorId(Long id) {
        Paciente paciente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado com o ID: " + id));
        return pacienteToDto(paciente);
    }

    public void deletarPaciente(Long id) {
        Paciente paciente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado com o ID: " + id));
        repository.delete(paciente);
    }

    private PacienteDTO pacienteToDto(Paciente paciente) {
        PacienteDTO pacienteDto = new PacienteDTO();
        pacienteDto.setId(paciente.getId());
        if (paciente.getUsuario() != null) {
            pacienteDto.setNome(paciente.getUsuario().getNome());
            pacienteDto.setEmail(paciente.getUsuario().getEmail());
        }
        pacienteDto.setCpf(paciente.getCpf());
        pacienteDto.setDataNascimento(paciente.getDataNascimento());
        pacienteDto.setTelefone(paciente.getTelefone());
        pacienteDto.setCidadeOrigem(paciente.getCidadeOrigem());
        return pacienteDto;
    }
}