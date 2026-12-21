package pe.edu.iesptecnojuliaca.animeworld.service;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.PerfilRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.RegistroRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.UsuarioAdminRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.UsuarioDto;
import pe.edu.iesptecnojuliaca.animeworld.exception.RecursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.animeworld.exception.ReglaNegocioException;
import pe.edu.iesptecnojuliaca.animeworld.model.Rol;
import pe.edu.iesptecnojuliaca.animeworld.model.Usuario;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrar(RegistroRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (usuarios.existsByUsernameIgnoreCase(username)) {
            throw new ReglaNegocioException("El nombre de usuario ya está registrado");
        }
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("El correo electrónico ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.USER);
        usuario.setActivo(true);
        usuario.setFechaRegistro(Instant.now());
        return usuarios.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorLogin(String login) {
        return usuarios.findByUsernameIgnoreCase(login.trim())
                .or(() -> usuarios.findByEmailIgnoreCase(login.trim()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public Usuario obtenerEntidad(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> actual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return usuarios.findByUsernameIgnoreCase(auth.getName())
                .or(() -> usuarios.findByEmailIgnoreCase(auth.getName()));
    }

    @Transactional(readOnly = true)
    public Optional<Long> idActual() {
        return actual().map(Usuario::getId);
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioDto> dtoActual() {
        return actual().map(this::aDto);
    }

    public UsuarioDto aDto(Usuario usuario) {
        return new UsuarioDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getRol().name(),
                usuario.isActivo(),
                usuario.getFechaRegistro(),
                usuario.getBio(),
                usuario.getAvatarUrl());
    }

    @Transactional
    public UsuarioDto actualizarPerfil(Long usuarioId, PerfilRequest request) {
        Usuario usuario = obtenerEntidad(usuarioId);
        usuario.setNombre(request.nombre().trim());
        usuario.setBio(limpiarOpcional(request.bio()));
        usuario.setAvatarUrl(limpiarOpcional(request.avatarUrl()));
        return aDto(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {
        return usuarios.findAllByOrderByFechaRegistroDesc().stream().map(this::aDto).toList();
    }

    @Transactional
    public UsuarioDto actualizarComoAdmin(Long usuarioId, UsuarioAdminRequest request, Long adminId) {
        if (usuarioId.equals(adminId)) {
            throw new ReglaNegocioException("No puedes cambiar tu propio rol ni desactivar tu cuenta de administrador");
        }
        Usuario usuario = obtenerEntidad(usuarioId);
        if (usuario.getRol() == Rol.ADMIN && (request.rol() != Rol.ADMIN || !request.activo())) {
            long otrosAdminsActivos = usuarios.findAll().stream()
                    .filter(u -> u.getRol() == Rol.ADMIN && u.isActivo() && !u.getId().equals(usuarioId))
                    .count();
            if (otrosAdminsActivos == 0) {
                throw new ReglaNegocioException("Debe existir al menos otro administrador activo");
            }
        }
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo());
        return aDto(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public long contar() {
        return usuarios.count();
    }

    private String limpiarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
