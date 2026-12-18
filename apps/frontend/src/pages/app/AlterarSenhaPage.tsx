import { useMutation } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';

import { FormAlert } from '../../components/ui/FormAlert';
import { alterarPropriaSenha } from '../../features/auth/alterarSenhaApi';
import { useAuth } from '../../features/auth/useAuth';
import { ApiError, getApiErrorMessage } from '../../services/apiClient';

const inputClassName = 'min-h-11 rounded-lg border border-cyan-100 px-3 font-normal';

export function AlterarSenhaPage() {
  const { token } = useAuth();
  const [senhaAtual, setSenhaAtual] = useState('');
  const [novaSenha, setNovaSenha] = useState('');
  const [confirmacao, setConfirmacao] = useState('');
  const confirmacaoDiferente = confirmacao.length > 0 && confirmacao !== novaSenha;

  const mutation = useMutation({
    mutationFn: () => {
      if (!token) {
        throw new Error('Sessão expirada. Entre novamente.');
      }

      return alterarPropriaSenha(token, senhaAtual, novaSenha);
    },
    onSuccess: () => {
      setSenhaAtual('');
      setNovaSenha('');
      setConfirmacao('');
    },
  });

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!confirmacaoDiferente) {
      mutation.mutate();
    }
  }

  return (
    <div className="grid gap-5">
      <section className="rounded-lg border border-cyan-100 bg-white p-5 shadow-sm md:p-7">
        <h1 className="text-3xl font-black tracking-normal text-slate-900 md:text-4xl">Alterar senha</h1>
        <p className="mt-3 max-w-3xl text-base leading-7 text-slate-600">
          Informe sua senha atual e escolha uma nova senha com 8 a 120 caracteres.
        </p>
      </section>

      <form className="grid gap-3 rounded-lg border border-cyan-100 bg-white p-5 shadow-sm md:max-w-xl md:p-7" onSubmit={handleSubmit}>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="senha-atual">
          Senha atual
          <input id="senha-atual" className={inputClassName} type="password" autoComplete="current-password" required value={senhaAtual} onChange={(e) => setSenhaAtual(e.target.value)} />
        </label>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="nova-senha-propria">
          Nova senha
          <input id="nova-senha-propria" className={inputClassName} type="password" autoComplete="new-password" required minLength={8} maxLength={120} value={novaSenha} onChange={(e) => setNovaSenha(e.target.value)} />
        </label>
        <label className="grid gap-1 text-sm font-black text-slate-700" htmlFor="confirmar-senha">
          Confirmar nova senha
          <input id="confirmar-senha" className={inputClassName} type="password" autoComplete="new-password" required value={confirmacao} onChange={(e) => setConfirmacao(e.target.value)} />
        </label>
        {confirmacaoDiferente && <FormAlert tone="error" message="A confirmação não confere com a nova senha." />}
        <button
          className="inline-flex min-h-11 items-center justify-center rounded-lg bg-cyan-700 px-5 text-sm font-black text-white transition hover:bg-cyan-800 disabled:opacity-60"
          type="submit"
          disabled={mutation.isPending || confirmacaoDiferente || novaSenha.length < 8}
        >
          {mutation.isPending ? 'Salvando...' : 'Alterar senha'}
        </button>
        {mutation.isSuccess && <FormAlert tone="success" message="Senha alterada." />}
        {mutation.isError && (
          <FormAlert
            tone="error"
            title="Não foi possível alterar a senha"
            message={getApiErrorMessage(mutation.error)}
            details={mutation.error instanceof ApiError ? mutation.error.errors : []}
          />
        )}
      </form>
    </div>
  );
}
