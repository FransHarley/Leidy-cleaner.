package br.com.leidycleaner.auditoria.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.leidycleaner.auditoria.dto.AuditLogDto;
import br.com.leidycleaner.auditoria.entity.AuditLog;
import br.com.leidycleaner.auditoria.repository.AuditLogRepository;
import br.com.leidycleaner.auth.security.UsuarioPrincipal;

@Service
public class AuditService {

    private static final int MAX_RESULTADOS = 200;

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /** Records an admin action in the caller's transaction. Never pass secrets in detalhe. */
    @Transactional
    public void registrar(String acao, String alvoTipo, Long alvoId, String detalhe) {
        Long atorId = null;
        String atorEmail = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UsuarioPrincipal principal) {
            atorId = principal.getId();
            atorEmail = principal.getUsuario().getEmail();
        }
        auditLogRepository.save(new AuditLog(atorId, atorEmail, acao, alvoTipo, alvoId, detalhe));
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> listarRecentes(int limite) {
        int tamanho = Math.max(1, Math.min(limite, MAX_RESULTADOS));
        return auditLogRepository.findAllByOrderByCriadoEmDescIdDesc(PageRequest.of(0, tamanho))
                .stream()
                .map(AuditLogDto::de)
                .toList();
    }
}
