DELETE FROM usuario_roles
WHERE usuario_id IN (
    SELECT id
    FROM usuarios
    WHERE email = 'admin@leidycleaner.local'
      AND tipo_usuario = 'ADMIN'
      AND senha_hash = '$2b$10$N6XS28O2BHTMjEj/aTWBSePU6ZEHT/QAPaLbpXVFylkEyeOjUAxVi'
);

DELETE FROM usuarios
WHERE email = 'admin@leidycleaner.local'
  AND tipo_usuario = 'ADMIN'
  AND senha_hash = '$2b$10$N6XS28O2BHTMjEj/aTWBSePU6ZEHT/QAPaLbpXVFylkEyeOjUAxVi';
