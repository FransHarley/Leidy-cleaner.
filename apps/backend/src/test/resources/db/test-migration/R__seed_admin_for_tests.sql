INSERT INTO usuarios (
    nome_completo,
    email,
    telefone,
    senha_hash,
    tipo_usuario,
    status_conta,
    email_verificado,
    telefone_verificado
)
SELECT
    'Administrador de Teste',
    'admin@leidycleaner.local',
    '+5551000000000',
    '$2b$10$N6XS28O2BHTMjEj/aTWBSePU6ZEHT/QAPaLbpXVFylkEyeOjUAxVi',
    'ADMIN',
    'ATIVA',
    TRUE,
    TRUE
WHERE NOT EXISTS (
    SELECT 1
    FROM usuarios
    WHERE email = 'admin@leidycleaner.local'
);

INSERT INTO usuario_roles (usuario_id, role_id)
SELECT usuario.id, role.id
FROM usuarios usuario
JOIN roles role ON role.nome = 'ROLE_ADMIN'
WHERE usuario.email = 'admin@leidycleaner.local'
  AND NOT EXISTS (
      SELECT 1
      FROM usuario_roles usuario_role
      WHERE usuario_role.usuario_id = usuario.id
        AND usuario_role.role_id = role.id
  );
