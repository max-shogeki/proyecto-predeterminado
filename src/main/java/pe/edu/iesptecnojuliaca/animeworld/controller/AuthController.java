package pe.edu.iesptecnojuliaca.animeworld.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.CsrfDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.LoginRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.MensajeDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.PerfilRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.RegistroRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.SesionDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.UsuarioDto;
import pe.edu.iesptecnojuliaca.animeworld.exception.ReglaNegocioException;
import pe.edu.iesptecnojuliaca.animeworld.model.Usuario;
import pe.edu.iesptecnojuliaca.animeworld.service.UsuarioService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UsuarioService usuarioService;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/csrf")
    public CsrfDto csrf(CsrfToken csrfToken) {
        return new CsrfDto(csrfToken.getHeaderName(), csrfToken.getParameterName(), csrfToken.getToken());
    }

    @GetMapping("/me")
    public SesionDto me() {
        return usuarioService.dtoActual()
                .map(usuario -> new SesionDto(true, usuario))
                .orElseGet(SesionDto::anonima);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionDto registrar(@Valid @RequestBody RegistroRequest request,
                               HttpServletRequest httpRequest,
                               HttpServletResponse httpResponse) {
        Usuario usuario = usuarioService.registrar(request);
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(usuario.getUsername(), request.password()));
        guardarSesion(autenticacion, httpRequest, httpResponse);
        return new SesionDto(true, usuarioService.aDto(usuario));
    }

    @PostMapping("/login")
    public SesionDto iniciarSesion(@Valid @RequestBody LoginRequest request,
                                   HttpServletRequest httpRequest,
                                   HttpServletResponse httpResponse) {
        try {
            Authentication autenticacion = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.usernameOrEmail().trim(), request.password()));
            guardarSesion(autenticacion, httpRequest, httpResponse);
            UsuarioDto usuario = usuarioService.dtoActual()
                    .orElseThrow(() -> new IllegalStateException("No se pudo recuperar la sesión recién creada"));
            return new SesionDto(true, usuario);
        } catch (DisabledException ex) {
            throw new ReglaNegocioException("La cuenta está desactivada. Contacta al administrador.");
        }
    }

    @PostMapping("/logout")
    public MensajeDto cerrarSesion(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return new MensajeDto("Sesión cerrada correctamente");
    }

    @PutMapping("/perfil")
    public UsuarioDto actualizarPerfil(@Valid @RequestBody PerfilRequest request) {
        Long usuarioId = usuarioService.idActual()
                .orElseThrow(() -> new AccessDeniedException("Debes iniciar sesión"));
        return usuarioService.actualizarPerfil(usuarioId, request);
    }

    private void guardarSesion(Authentication autenticacion,
                               HttpServletRequest request,
                               HttpServletResponse response) {
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(contexto, request, response);
    }
}
