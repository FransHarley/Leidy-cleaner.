package br.com.leidycleaner.auditoria.entity;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ator_usuario_id")
    private Long atorUsuarioId;

    @Column(name = "ator_email")
    private String atorEmail;

    @Column(nullable = false, length = 80)
    private String acao;

    @Column(name = "alvo_tipo", length = 60)
    private String alvoTipo;

    @Column(name = "alvo_id")
    private Long alvoId;

    @Column(length = 500)
    private String detalhe;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm = OffsetDateTime.now(ZoneOffset.UTC);

    protected AuditLog() {
    }

    public AuditLog(Long atorUsuarioId, String atorEmail, String acao, String alvoTipo, Long alvoId, String detalhe) {
        this.atorUsuarioId = atorUsuarioId;
        this.atorEmail = atorEmail;
        this.acao = acao;
        this.alvoTipo = alvoTipo;
        this.alvoId = alvoId;
        this.detalhe = detalhe == null || detalhe.length() <= 500 ? detalhe : detalhe.substring(0, 500);
    }

    public Long getId() {
        return id;
    }

    public Long getAtorUsuarioId() {
        return atorUsuarioId;
    }

    public String getAtorEmail() {
        return atorEmail;
    }

    public String getAcao() {
        return acao;
    }

    public String getAlvoTipo() {
        return alvoTipo;
    }

    public Long getAlvoId() {
        return alvoId;
    }

    public String getDetalhe() {
        return detalhe;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
