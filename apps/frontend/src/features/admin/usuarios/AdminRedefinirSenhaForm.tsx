import { useMutation } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';

import { FormAlert } from '../../../components/ui/FormAlert';
import { ApiError, getApiErrorMessage } from '../../../services/apiClient';
import { useAuth } from '../../auth/useAuth';
import { redefinirSenhaUsuarioAdmin } from './adminUsuariosApi';

type AdminRedefinirSenhaFormProps = {
  usuarioId: number;
};

export function AdminRedefinirSenhaForm({ usuarioId }: AdminRedefinirSenhaFormProps) {
  const { token } = useAuth();
  const [senha, setSenha] = useState('');

  const mutation = useMutation({
    mutationFn: () => {
      if (!token) {
        throw new Error('Sessão expirada. Entre novamente.');
      }

      return redefinirSenhaUsuarioAdmin(token, usuarioId, senha);
    },
    onSuccess: () => setSenha(''),
  });

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    mutation.mutate();
  }

  return (
    <section className="rounded-lg border border-cyan-100 bg-white p-5 shadow-sm md:p-7">
      <h2 className="text-xl font-black text-slate-900">Redefinir senha</h2>
      <p className="mt-2 text-sm leading-6 text-slate-600">
        Defina uma nova senha para esta conta (8 a 120 caracteres). Informe a nova senha ao usuário por um canal seguro.
      </p>

      <form className="mt-4 grid gap-3 md:max-w-md" onSubmit={handleSubmit}>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="nova-senha">
          Nova senha
          <input
            id="nova-senha"
            className="min-h-11 rounded-lg border border-cyan-100 px-3 font-normal"
            type="password"
            autoComplete="new-password"
            minLength={8}
            maxLength={120}
            required
            value={senha}
            onChange={(event) => setSenha(event.target.value)}
          />
        </label>
        <button
          className="inline-flex min-h-11 items-center justify-center rounded-lg bg-cyan-700 px-5 text-sm font-black text-white transition hover:bg-cyan-800 disabled:opacity-60"
          type="submit"
          disabled={mutation.isPending || senha.length < 8}
        >
          {mutation.isPending ? 'Salvando...' : 'Redefinir senha'}
        </button>
      </form>

      {mutation.isSuccess && <div className="mt-4"><FormAlert tone="success" message="Senha redefinida." /></div>}
      {mutation.isError && (
        <div className="mt-4">
          <FormAlert
            tone="error"
            title="Não foi possível redefinir a senha"
            message={getApiErrorMessage(mutation.error)}
            details={mutation.error instanceof ApiError ? mutation.error.errors : []}
          />
        </div>
      )}
    </section>
  );
}
