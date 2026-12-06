package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.RecuperacionClave;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.repository.RecuperacionClaveRepository;
import com.collecthub.collecthub.repository.UsuarioRepository;
import jakarta.mail.MessagingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

/**
 * HU-15: recuperar la contraseña mediante un enlace enviado al correo.
 *
 * Flujo: recordar() crea un token de un solo uso (vence en 60 minutos) y lo envía por
 * correo; restablecer() valida el token y guarda la contraseña nueva con BCrypt.
 *
 * @author gabri
 * 
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistroService {

    public static final long MINUTOS_VIGENCIA = 60;

    private final UsuarioRepository usuarioRepository;
    private final RecuperacionClaveRepository recuperacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;
    private final MessageSource messageSource;

    /**
     * Si el correo existe (en la tienda indicada, o como administrador de la plataforma
     * cuando identificador es null) crea el enlace y lo envía. Si no existe, no hace nada
     * y no avisa: así nadie puede averiguar qué correos están registrados.
     */
    @Transactional
    public void recordar(String identificador, String correo, String urlBase, Locale locale) {
        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        Optional<Usuario> encontrado = (identificador == null || identificador.isBlank())
                ? usuarioRepository.buscarAdminPlataforma(correoNormalizado)
                : usuarioRepository.buscarPorIdentificadorYCorreo(identificador, correoNormalizado);

        Usuario usuario = encontrado
                .filter(Usuario::isActivo)
                .filter(u -> u.getEmpresa() == null || u.getEmpresa().isActivo())
                .orElse(null);
        if (usuario == null) {
            return;
        }

        recuperacionRepository.invalidarPendientes(usuario.getIdUsuario());

        String token = generarToken();
        RecuperacionClave recuperacion = new RecuperacionClave();
        recuperacion.setUsuario(usuario);
        recuperacion.setToken(hash(token));
        recuperacion.setFechaExpira(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
        recuperacionRepository.save(recuperacion);

        enviarCorreo(usuario, urlBase + "/registro/restablecer/" + token, locale);
    }

    /** Devuelve el registro solo si el token existe, no se ha usado y no ha vencido. */
    @Transactional(readOnly = true)
    public Optional<RecuperacionClave> buscarVigente(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return recuperacionRepository.findByToken(hash(token.trim()))
                .filter(r -> !r.isUsado() && r.getFechaExpira().isAfter(LocalDateTime.now()));
    }

    /**
     * Guarda la contraseña nueva y deja el enlace sin efecto. Devuelve el usuario para que
     * el controlador lo mande al login de su tienda.
     *
     * @throws IllegalArgumentException("token") si el enlace no es válido o ya venció
     */
    @Transactional
    public Usuario restablecer(String token, String contrasena) {
        RecuperacionClave recuperacion = buscarVigente(token)
                .orElseThrow(() -> new IllegalArgumentException("token"));
        Usuario usuario = recuperacion.getUsuario();
        usuario.setPassword(passwordEncoder.encode(contrasena));
        usuarioRepository.save(usuario);
        recuperacionRepository.invalidarPendientes(usuario.getIdUsuario());
        return usuario;
    }

    private void enviarCorreo(Usuario usuario, String enlace, Locale locale) {
        String asunto = messageSource.getMessage("recuperar.correo.asunto", null, locale);
        String cuerpo = messageSource.getMessage("recuperar.correo.cuerpo",
                new Object[]{HtmlUtils.htmlEscape(usuario.getNombre()), enlace, MINUTOS_VIGENCIA}, locale);
        try {
            correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, cuerpo);
        } catch (MessagingException | MailException e) {
            // No se le dice al usuario (sería revelar que el correo existe); queda en el log
            log.error("No se pudo enviar el correo de recuperación a {}", usuario.getCorreo(), e);
        }
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
