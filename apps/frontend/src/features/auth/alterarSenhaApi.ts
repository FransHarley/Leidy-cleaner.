import { apiRequest } from '../../services/apiClient';

export function alterarPropriaSenha(token: string, senhaAtual: string, novaSenha: string) {
  return apiRequest<null>('/usuarios/me/senha', {
    method: 'PATCH',
    token,
    body: JSON.stringify({ senhaAtual, novaSenha }),
  });
}
