-- Contas de teste (@leidycleaner.local) tem senhas conhecidas (usuarios-teste.md).
-- Bloqueia o login delas sem apagar dados relacionados; reversivel por status_conta.
UPDATE usuarios
SET status_conta = 'BLOQUEADA'
WHERE email LIKE '%@leidycleaner.local'
  AND status_conta <> 'BLOQUEADA';
