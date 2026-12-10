ALTER TABLE pagamentos
    ADD CONSTRAINT uk_pagamentos_solicitacao UNIQUE (solicitacao_id);
