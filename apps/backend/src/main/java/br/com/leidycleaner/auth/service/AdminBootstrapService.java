package br.com.leidycleaner.auth.service;

import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.leidycleaner.auth.entity.RoleName;
import br.com.leidycleaner.usuarios.entity.StatusConta;
import br.com.leidycleaner.usuarios.entity.TipoUsuario;
import br.com.leidycleaner.usuarios.entity.Usuario;
import br.com.leidycleaner.usuarios.repository.UsuarioRepository;

@Component
public class AdminBootstrapService implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrapService.class);
    private static final int MINIMUM_PASSWORD_LENGTH = 16;

    private final UsuarioRepository usuarioRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final String bootstrapEmail;
    private final String bootstrapPassword;

    public AdminBootstrapService(
            UsuarioRepository usuarioRepository,
            RoleService roleService,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.bootstrap-email:}") String bootstrapEmail,
            @Value("${app.admin.bootstrap-password:}") String bootstrapPassword
    ) {
        this.usuarioRepository = usuarioRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapEmail = bootstrapEmail;
        this.bootstrapPassword = bootstrapPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        boolean hasEmail = bootstrapEmail != null && !bootstrapEmail.isBlank();
        boolean hasPassword = bootstrapPassword != null && !bootstrapPassword.isBlank();
        if (!hasEmail && !hasPassword) {
            return;
        }
        if (!hasEmail || !hasPassword) {
            throw new IllegalStateException("APP_ADMIN_EMAIL e APP_ADMIN_PASSWORD devem ser configuradas juntas");
        }
        if (bootstrapPassword.length() < MINIMUM_PASSWORD_LENGTH) {
            throw new IllegalStateException("APP_ADMIN_PASSWORD deve conter pelo menos 16 caracteres");
        }

        String email = bootstrapEmail.trim().toLowerCase(Locale.ROOT);
        Optional<Usuario> existing = usuarioRepository.findByEmail(email);
        if (existing.isPresent()) {
            if (existing.get().getTipoUsuario() != TipoUsuario.ADMIN) {
                throw new IllegalStateException("APP_ADMIN_EMAIL ja pertence a uma conta que nao e administradora");
            }
            return;
        }

        Usuario admin = new Usuario(
                "Administrador Bootstrap",
                email,
                "+5500000000000",
                passwordEncoder.encode(bootstrapPassword),
                TipoUsuario.ADMIN,
                StatusConta.ATIVA
        );
        admin.adicionarRole(roleService.buscarObrigatoria(RoleName.ROLE_ADMIN));
        usuarioRepository.save(admin);
        LOGGER.info("Conta administrativa inicial criada por configuracao de ambiente");
    }
}
