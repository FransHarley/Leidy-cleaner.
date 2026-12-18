import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';

import { FormAlert } from '../../components/ui/FormAlert';
import { StateBox } from '../../components/ui/PageState';
import { listarAuditoria } from '../../features/admin/auditoria/adminAuditoriaApi';
import { useAuth } from '../../features/auth/useAuth';
import { getApiErrorMessage } from '../../services/apiClient';

export function AdminAuditoriaPage() {
  const { token } = useAuth();

  const query = useQuery({
    queryKey: ['admin', 'auditoria'],
    queryFn: () => listarAuditoria(token as string),
    enabled: Boolean(token),
    retry: false,
  });

  return (
    <div className="grid gap-5">
      <section className="rounded-lg border border-cyan-100 bg-white p-5 shadow-sm md:p-7">
        <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
          <div>
            <p className="text-xs font-black uppercase tracking-[0.16em] text-cyan-700">Administração</p>
            <h1 className="mt-3 text-3xl font-black tracking-normal text-slate-900 md:text-4xl">Auditoria</h1>
            <p className="mt-3 max-w-3xl text-base leading-7 text-slate-600">
              Últimas ações administrativas: senhas redefinidas, contas criadas ou bloqueadas, preços e análises de documentos.
            </p>
          </div>
          <Link
            className="inline-flex min-h-11 items-center justify-center rounded-lg border border-cyan-100 px-5 text-sm font-black text-cyan-700 transition hover:bg-cyan-50"
            to="/app/admin"
          >
            Voltar
          </Link>
        </div>
      </section>

      {query.isLoading && <StateBox tone="loading" title="Carregando auditoria" description="Buscando os registros." />}
      {query.isError && (
        <FormAlert tone="error" title="Não foi possível carregar a auditoria" message={getApiErrorMessage(query.error)} />
      )}
      {query.data && query.data.length === 0 && (
        <FormAlert tone="info" message="Nenhuma ação registrada ainda." />
      )}
      {query.data && query.data.length > 0 && (
        <div className="overflow-x-auto rounded-lg border border-cyan-100 bg-white shadow-sm">
          <table className="min-w-full text-left text-sm">
            <thead className="bg-cyan-50 text-xs font-black uppercase tracking-wide text-slate-600">
              <tr>
                <th className="px-4 py-3">Quando</th>
                <th className="px-4 py-3">Quem</th>
                <th className="px-4 py-3">Ação</th>
                <th className="px-4 py-3">Alvo</th>
                <th className="px-4 py-3">Detalhe</th>
              </tr>
            </thead>
            <tbody>
              {query.data.map((log) => (
                <tr key={log.id} className="border-t border-slate-100">
                  <td className="whitespace-nowrap px-4 py-3">{new Date(log.criadoEm).toLocaleString('pt-BR')}</td>
                  <td className="px-4 py-3">{log.atorEmail ?? '-'}</td>
                  <td className="px-4 py-3 font-bold">{log.acao}</td>
                  <td className="px-4 py-3">{log.alvoTipo ? `${log.alvoTipo} #${log.alvoId ?? ''}` : '-'}</td>
                  <td className="px-4 py-3">{log.detalhe ?? '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
