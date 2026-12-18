package br.com.leidycleaner.usuarios.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.leidycleaner.auditoria.service.AuditService;
import br.com.leidycleaner.auth.entity.RoleName;
import br.com.leidycleaner.auth.service.RoleService;
import br.com.leidycleaner.core.exception.BusinessException;
import br.com.leidycleaner.usuarios.dto.AdminUsuarioResponse;
import br.com.leidycleaner.usuarios.dto.AlterarPropriaSenhaRequest;
import br.com.leidycleaner.usuarios.dto.AlterarStatusUsuarioRequest;
import br.com.leidycleaner.usuarios.dto.CriarAdminRequest;
import br.com.leidycleaner.usuarios.dto.RedefinirSenhaUsuarioRequest;
import br.com.leidycleaner.usuarios.dto.UsuarioResumoDto;
import br.com.leidycleaner.usuarios.entity.StatusConta;
import br.com.leidycleaner.usuarios.entity.TipoUsuario;
import br.com.leidycleaner.usuarios.entity.Usuario;
import br.com.leidycleaner.usuarios.mapper.UsuarioMapper;
import br.com.leidycleaner.usuarios.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RoleService roleService,
            PasswordEncoder passwordEncoder,
            AuditService auditService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public boolean emailJaCadastrado(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioResumoDto> buscarResumoPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .map(UsuarioMapper::paraResumo);
    }

    @Transactional(readOnly = true)
    public List<AdminUsuarioResponse> listarAdmin(
            TipoUsuario tipoUsuario,
            StatusConta statusConta,
            String search
    ) {
        String searchTerm = normalizarBusca(search);

        return usuarioRepository.findAdminResponses(tipoUsuario, statusConta, searchTerm);
    }

    @Transactional(readOnly = true)
    public AdminUsuarioResponse buscarAdmin(Long usuarioId) {
        return usuarioRepository.findAdminResponseById(usuarioId)
                .orElseThrow(() -> new BusinessException("USUARIO_NOT_FOUND", "Usuario nao encontrado"));
    }

    @Transactional
    public UsuarioResumoDto alterarStatus(Long usuarioId, AlterarStatusUsuarioRequest request) {
        return usuarioRepository.findById(usuarioId)
                .map(usuario -> {
                    usuario.alterarStatusConta(request.statusConta());
                    auditService.registrar("USUARIO_STATUS_ALTERADO", "USUARIO", usuarioId, "novoStatus=" + request.statusConta());
                    return UsuarioMapper.paraResumo(usuario);
                })
                .orElseThrow(() -> new BusinessException("USUARIO_NOT_FOUND", "Usuario nao encontrado"));
    }

    @Transactional
    public void redefinirSenha(Long usuarioId, RedefinirSenhaUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new BusinessException("USUARIO_NOT_FOUND", "Usuario nao encontrado"));
        usuario.alterarSenhaHash(passwordEncoder.encode(request.senha()));
        auditService.registrar("USUARIO_SENHA_REDEFINIDA", "USUARIO", usuarioId, null);
    }

    @Transactional
    public void alterarPropriaSenha(Long usuarioId, AlterarPropriaSenhaRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new BusinessException("USUARIO_NOT_FOUND", "Usuario nao encontrado"));
        if (!passwordEncoder.matches(request.senhaAtual(), usuario.getSenhaHash())) {
            throw new BusinessException("INVALID_CURRENT_PASSWORD", "Senha atual incorreta");
        }
        usuario.alterarSenhaHash(passwordEncoder.encode(request.novaSenha()));
    }

    @Transactional
    public UsuarioResumoDto criarAdmin(CriarAdminRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException("EMAIL_ALREADY_EXISTS", "Email ja cadastrado");
        }

        Usuario admin = new Usuario(
                request.nomeCompleto().trim(),
                email,
                request.telefone().trim(),
                passwordEncoder.encode(request.senha()),
                TipoUsuario.ADMIN,
                StatusConta.ATIVA
        );
        admin.adicionarRole(roleService.buscarObrigatoria(RoleName.ROLE_ADMIN));
        Usuario salvo = usuarioRepository.save(admin);
        auditService.registrar("ADMIN_CRIADO", "USUARIO", salvo.getId(), "email=" + email);
        return UsuarioMapper.paraResumo(salvo);
    }

    private String normalizarBusca(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }

        return "%" + search.trim().toLowerCase() + "%";
    }
}
