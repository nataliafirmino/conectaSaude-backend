package com.conectasaude.conectaSaudePe.service;

import com.conectasaude.conectaSaudePe.dto.LoginDTO;
import com.conectasaude.conectaSaudePe.dto.SessaoUsuarioDTO;
import com.conectasaude.conectaSaudePe.entity.Usuario;
import com.conectasaude.conectaSaudePe.entity.Paciente;
import com.conectasaude.conectaSaudePe.repository.UsuarioRepository;
import com.conectasaude.conectaSaudePe.repository.PacienteRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    public static final String SESSAO_KEY = "USUARIO_SESSAO";

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public SessaoUsuarioDTO login(LoginDTO dto, HttpSession session) {
        Usuario usuario = buscarEValidarUsuario(dto);
        return criarSessao(usuario, session);
    }

    public SessaoUsuarioDTO loginAdmin(LoginDTO dto, HttpSession session) {
        Usuario usuario = buscarEValidarUsuario(dto);

        if (!"ROLE_ADMIN".equals(usuario.getPerfil())) {
            throw new RuntimeException("Acesso negado: usuário não possui perfil de administrador.");
        }

        return criarSessao(usuario, session);
    }

    private Usuario buscarEValidarUsuario(LoginDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("E-mail ou senha inválidos."));

        if (usuario.getSenha() == null || !usuario.getSenha().startsWith("$2")
                || !passwordEncoder.matches(dto.getSenha(), usuario.getSenha())) {
            throw new RuntimeException("E-mail ou senha inválidos.");
        }

        return usuario;
    }

    private SessaoUsuarioDTO criarSessao(Usuario usuario, HttpSession session) {

        Long idPaciente = null;

        if ("ROLE_PACIENTE".equals(usuario.getPerfil())) {
            Paciente paciente = pacienteRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Paciente não encontrado para este usuário."
                    ));

            idPaciente = paciente.getId();
        }

        SessaoUsuarioDTO sessaoDTO = new SessaoUsuarioDTO(
                usuario.getId(),
                idPaciente,
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                true
        );

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                sessaoDTO.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(sessaoDTO.getPerfil()))
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );

        session.setAttribute(SESSAO_KEY, sessaoDTO);

        return sessaoDTO;
    }

    public SessaoUsuarioDTO obterSessao(HttpSession session) {
        Object atributo = session.getAttribute(SESSAO_KEY);

        if (atributo instanceof SessaoUsuarioDTO sessaoDTO) {
            return sessaoDTO;
        }

        return new SessaoUsuarioDTO(null, null, null, null, null, false);
    }

    public void logout(HttpSession session) {
        SecurityContextHolder.clearContext();
        session.invalidate();
    }
}
