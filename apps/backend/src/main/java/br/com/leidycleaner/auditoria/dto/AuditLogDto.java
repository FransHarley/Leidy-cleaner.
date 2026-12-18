package br.com.leidycleaner.auditoria.dto;

import java.time.OffsetDateTime;

import br.com.leidycleaner.auditoria.entity.AuditLog;

public record AuditLogDto(
        Long id,
        Long atorUsuarioId,
        String atorEmail,
        String acao,
        String alvoTipo,
        Long alvoId,
        String detalhe,
        OffsetDateTime criadoEm
) {
    public static AuditLogDto de(AuditLog log) {
        return new AuditLogDto(
                log.getId(),
                log.getAtorUsuarioId(),
                log.getAtorEmail(),
                log.getAcao(),
                log.getAlvoTipo(),
                log.getAlvoId(),
                log.getDetalhe(),
                log.getCriadoEm()
        );
    }
}
