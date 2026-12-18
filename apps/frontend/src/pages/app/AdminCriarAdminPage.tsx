import { useMutation } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import { FormAlert } from '../../components/ui/FormAlert';
import { criarAdmin } from '../../features/admin/usuarios/adminUsuariosApi';
import { useAuth } from '../../features/auth/useAuth';
import { ApiError, getApiErrorMessage } from '../../services/apiClient';

const inputClassName = 'min-h-11 rounded-lg border border-cyan-100 px-3 font-normal';

export function AdminCriarAdminPage() {
  const { token } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ nomeCompleto: '', email: '', telefone: '', senha: '' });

  const mutation = useMutation({
    mutationFn: () => {
      if (!token) {
        throw new Error('Sessão expirada. Entre novamente.');
      }

      return criarAdmin(token, form);
    },
  });

  function update(field: keyof typeof form, value: string) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    mutation.mutate();
  }

  return (
    <div className="grid gap-5">
      <section className="rounded-lg border border-cyan-100 bg-white p-5 shadow-sm md:p-7">
        <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
          <div>
            <p className="text-xs font-black uppercase tracking-[0.16em] text-cyan-700">Administração</p>
            <h1 className="mt-3 text-3xl font-black tracking-normal text-slate-900 md:text-4xl">Criar administrador</h1>
            <p className="mt-3 max-w-3xl text-base leading-7 text-slate-600">
              A nova conta terá acesso total ao painel. Informe a senha ao novo administrador por um canal seguro.
            </p>
          </div>
          <Link
            className="inline-flex min-h-11 items-center justify-center rounded-lg border border-cyan-100 px-5 text-sm font-black text-cyan-700 transition hover:bg-cyan-50"
            to="/app/admin/usuarios"
          >
            Voltar
          </Link>
        </div>
      </section>

      <form className="grid gap-3 rounded-lg border border-cyan-100 bg-white p-5 shadow-sm md:max-w-xl md:p-7" onSubmit={handleSubmit}>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="admin-nome">
          Nome completo
          <input id="admin-nome" className={inputClassName} required maxLength={160} value={form.nomeCompleto} onChange={(e) => update('nomeCompleto', e.target.value)} />
        </label>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="admin-email">
          E-mail
          <input id="admin-email" className={inputClassName} type="email" required maxLength={255} value={form.email} onChange={(e) => update('email', e.target.value)} />
        </label>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="admin-telefone">
          Telefone
          <input id="admin-telefone" className={inputClassName} required maxLength={30} value={form.telefone} onChange={(e) => update('telefone', e.target.value)} />
        </label>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="admin-senha">
          Senha (8 a 120 caracteres)
          <input id="admin-senha" className={inputClassName} type="password" autoComplete="new-password" required minLength={8} maxLength={120} value={form.senha} onChange={(e) => update('senha', e.target.value)} />
        </label>
        <button
          className="inline-flex min-h-11 items-center justify-center rounded-lg bg-cyan-700 px-5 text-sm font-black text-white transition hover:bg-cyan-800 disabled:opacity-60"
          type="submit"
          disabled={mutation.isPending || mutation.isSuccess}
        >
          {mutation.isPending ? 'Criando...' : 'Criar administrador'}
        </button>

        {mutation.isSuccess && (
          <>
            <FormAlert tone="success" message="Administrador criado." />
            <button
              className="inline-flex min-h-11 items-center justify-center rounded-lg border border-cyan-100 px-5 text-sm font-black text-cyan-700 hover:bg-cyan-50"
              type="button"
              onClick={() => navigate('/app/admin/usuarios')}
            >
              Ir para usuários
            </button>
          </>
        )}
        {mutation.isError && (
          <FormAlert
            tone="error"
            title="Não foi possível criar o administrador"
            message={getApiErrorMessage(mutation.error)}
            details={mutation.error instanceof ApiError ? mutation.error.errors : []}
          />
        )}
      </form>
    </div>
  );
}
