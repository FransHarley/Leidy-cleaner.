package br.com.leidycleaner.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.leidycleaner.auth.entity.Role;
import br.com.leidycleaner.auth.entity.RoleName;
import br.com.leidycleaner.auth.service.AdminBootstrapService;
import br.com.leidycleaner.auth.service.RoleService;
import br.com.leidycleaner.usuarios.entity.StatusConta;
import br.com.leidycleaner.usuarios.entity.TipoUsuario;
import br.com.leidycleaner.usuarios.entity.Usuario;
import br.com.leidycleaner.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void naoCriaAdministradorSemConfiguracaoDeAmbiente() {
        AdminBootstrapService service = service("", "");

        service.run(null);

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void rejeitaConfiguracaoParcialDeAdministrador() {
        AdminBootstrapService service = service("admin@example.com", "");

        assertThatThrownBy(() -> service.run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("devem ser configuradas juntas");
    }

    @Test
    void criaAdministradorAtivoComSenhaCodificada() {
        String password = "uma-senha-segura-para-bootstrap";
        Role adminRole = new Role(RoleName.ROLE_ADMIN);
        when(usuarioRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(roleService.buscarObrigatoria(RoleName.ROLE_ADMIN)).thenReturn(adminRole);
        when(passwordEncoder.encode(password)).thenReturn("bcrypt-hash");

        AdminBootstrapService service = service(" Admin@Example.com ", password);
        service.run(null);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario created = captor.getValue();
        assertThat(created.getEmail()).isEqualTo("admin@example.com");
        assertThat(created.getSenhaHash()).isEqualTo("bcrypt-hash");
        assertThat(created.getTipoUsuario()).isEqualTo(TipoUsuario.ADMIN);
        assertThat(created.getStatusConta()).isEqualTo(StatusConta.ATIVA);
        assertThat(created.getRoles()).contains(adminRole);
    }

    @Test
    void naoAlteraAdministradorJaExistente() {
        Usuario existingAdmin = new Usuario(
                "Admin existente",
                "admin@example.com",
                "+5500000000000",
                "existing-hash",
                TipoUsuario.ADMIN,
                StatusConta.ATIVA
        );
        when(usuarioRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(existingAdmin));

        service("admin@example.com", "uma-senha-segura-para-bootstrap").run(null);

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(any());
    }

    private AdminBootstrapService service(String email, String password) {
        return new AdminBootstrapService(
                usuarioRepository,
                roleService,
                passwordEncoder,
                email,
                password
        );
    }
}
