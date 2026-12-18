CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    ator_usuario_id BIGINT,
    ator_email VARCHAR(255),
    acao VARCHAR(80) NOT NULL,
    alvo_tipo VARCHAR(60),
    alvo_id BIGINT,
    detalhe VARCHAR(500),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_logs_criado_em ON audit_logs (criado_em DESC);
CREATE INDEX idx_audit_logs_acao ON audit_logs (acao);
