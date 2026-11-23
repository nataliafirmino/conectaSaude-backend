package com.conectasaude.conectaSaudePe.service;

import com.conectasaude.conectaSaudePe.dto.AdminDTO;
import com.conectasaude.conectaSaudePe.entity.Admin;
import com.conectasaude.conectaSaudePe.entity.Usuario;
import com.conectasaude.conectaSaudePe.repository.AdminRepository;
import com.conectasaude.conectaSaudePe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminDTO salvarAdmin(AdminDTO dto) {
        if (usuarioRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("E-mail já cadastrado!");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setPerfil("ROLE_ADMIN");

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Admin admin = new Admin();
        admin.setUsuario(usuarioSalvo);

        Admin adminSalvo = adminRepository.save(admin);
        return adminToDto(adminSalvo);
    }

    public List<AdminDTO> listarAdmin() {
        return adminRepository.findAll().stream()
                .map(this::adminToDto)
                .toList();
    }

    private AdminDTO adminToDto(Admin admin) {
        AdminDTO adminDto = new AdminDTO();
        adminDto.setId(admin.getId());
        if (admin.getUsuario() != null) {
            adminDto.setNome(admin.getUsuario().getNome());
            adminDto.setEmail(admin.getUsuario().getEmail());
            adminDto.setPerfil(admin.getUsuario().getPerfil());
        }
        return adminDto;
    }
}