document.querySelectorAll('[data-prova-vinculo]').forEach(campo => {
  const arquivo = campo.querySelector('[data-prova-arquivo]');
  const link = campo.querySelector('[data-prova-link]');
  const status = campo.querySelector('[data-prova-status]');
  function atualizar() {
    const anexado = arquivo.files.length > 0;
    const temProva = anexado || link.value.trim() !== '' || campo.dataset.provaAtual === 'true';
    arquivo.setCustomValidity(temProva ? '' : 'Envie o comprovante de matrícula ou informe o link do documento.');
    // O arquivo tem prioridade; um link antigo não deve impedir o envio do arquivo escolhido.
    link.disabled = anexado;
    status.textContent = anexado ? 'Arquivo selecionado. Você não precisa preencher o link.' :
      campo.dataset.provaAtual === 'true' && !link.value.trim() ? 'Seu comprovante atual será mantido.' :
      link.value.trim() ? 'Você está usando um link. Não é necessário anexar um arquivo.' :
      'Escolha um arquivo ou informe o link do comprovante.';
  }
  arquivo.addEventListener('change', atualizar);
  link.addEventListener('input', atualizar);
  atualizar();
});
