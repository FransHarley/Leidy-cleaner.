import { apiRequest } from '../../../services/apiClient';

export type AuditLog = {
  id: number;
  atorUsuarioId: number | null;
  atorEmail: string | null;
  acao: string;
  alvoTipo: string | null;
  alvoId: number | null;
  detalhe: string | null;
  criadoEm: string;
};

export function listarAuditoria(token: string, limite = 100) {
  return apiRequest<AuditLog[]>(`/admin/auditoria?limite=${limite}`, { method: 'GET', token });
}
