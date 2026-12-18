package br.com.leidycleaner.usuarios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.leidycleaner.auth.entity.RoleName;
import br.com.leidycleaner.auth.service.RoleService;
import br.com.leidycleaner.usuarios.entity.StatusConta;
import br.com.leidycleaner.usuarios.entity.TipoUsuario;
import br.com.leidycleaner.usuarios.entity.Usuario;
import br.com.leidycleaner.usuarios.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminGestaoUsuariosIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RoleService roleService;

    @Test
    void adminCriaOutroAdminERedefineSenhaDeUsuario() throws Exception {
        criarUsuario("gestao.admin@example.com", "SenhaAdmin1", TipoUsuario.ADMIN, RoleName.ROLE_ADMIN);
        Usuario cliente = criarUsuario("gestao.cliente@example.com", "SenhaAntiga1", TipoUsuario.CLIENTE, RoleName.ROLE_CLIENTE);
        String token = login("gestao.admin@example.com", "SenhaAdmin1");

        mockMvc.perform(post("/api/v1/usuarios/admins")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Novo Admin","email":"Novo.Admin@Example.com",
                                 "telefone":"+5511999999999","senha":"SenhaNova12"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("novo.admin@example.com"))
                .andExpect(jsonPath("$.data.tipoUsuario").value("ADMIN"));
        assertThat(login("novo.admin@example.com", "SenhaNova12")).isNotBlank();

        mockMvc.perform(patch("/api/v1/usuarios/" + cliente.getId() + "/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"SenhaRedefinida1\"}"))
                .andExpect(status().isNoContent());
        assertThat(login("gestao.cliente@example.com", "SenhaRedefinida1")).isNotBlank();
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/admin/auditoria")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.acao=='USUARIO_SENHA_REDEFINIDA' && @.alvoId==" + cliente.getId() + ")].atorEmail")
                        .value(org.hamcrest.Matchers.hasItem("gestao.admin@example.com")))
                .andExpect(jsonPath("$.data[?(@.acao=='ADMIN_CRIADO')].detalhe")
                        .value(org.hamcrest.Matchers.hasItem("email=novo.admin@example.com")));
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"gestao.cliente@example.com\",\"senha\":\"SenhaAntiga1\"}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void clienteNaoPodeCriarAdminNemRedefinirSenha() throws Exception {
        Usuario cliente = criarUsuario("gestao.cliente2@example.com", "SenhaCliente1", TipoUsuario.CLIENTE, RoleName.ROLE_CLIENTE);
        String token = login("gestao.cliente2@example.com", "SenhaCliente1");

        mockMvc.perform(post("/api/v1/usuarios/admins")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"X","email":"x.admin@example.com",
                                 "telefone":"+5511999999999","senha":"SenhaNova12"}
                                """))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/usuarios/" + cliente.getId() + "/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"SenhaRedefinida1\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNaoLeAuditoria() throws Exception {
        criarUsuario("gestao.cliente4@example.com", "SenhaCliente1", TipoUsuario.CLIENTE, RoleName.ROLE_CLIENTE);
        String token = login("gestao.cliente4@example.com", "SenhaCliente1");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/admin/auditoria")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioAlteraPropriaSenhaComSenhaAtualCorreta() throws Exception {
        criarUsuario("gestao.cliente5@example.com", "SenhaAntiga1", TipoUsuario.CLIENTE, RoleName.ROLE_CLIENTE);
        String token = login("gestao.cliente5@example.com", "SenhaAntiga1");

        mockMvc.perform(patch("/api/v1/usuarios/me/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"errada123\",\"novaSenha\":\"SenhaNova123\"}"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(patch("/api/v1/usuarios/me/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"SenhaAntiga1\",\"novaSenha\":\"SenhaNova123\"}"))
                .andExpect(status().isNoContent());
        assertThat(login("gestao.cliente5@example.com", "SenhaNova123")).isNotBlank();
    }

    @Test
    void redefinirSenhaRejeitaSenhaCurta() throws Exception {
        criarUsuario("gestao.admin3@example.com", "SenhaAdmin1", TipoUsuario.ADMIN, RoleName.ROLE_ADMIN);
        String token = login("gestao.admin3@example.com", "SenhaAdmin1");

        mockMvc.perform(patch("/api/v1/usuarios/1/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senha\":\"curta\"}"))
                .andExpect(status().isBadRequest());
    }

    private Usuario criarUsuario(String email, String senha, TipoUsuario tipo, RoleName role) {
        return usuarioRepository.findByEmail(email).orElseGet(() -> {
            Usuario usuario = new Usuario(
                    "Teste Gestao", email, "+5511900000000",
                    passwordEncoder.encode(senha), tipo, StatusConta.ATIVA);
            usuario.adicionarRole(roleService.buscarObrigatoria(role));
            return usuarioRepository.save(usuario);
        });
    }

    private String login(String email, String senha) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of("email", email, "senha", senha))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).at("/data/accessToken").asText();
    }
}
