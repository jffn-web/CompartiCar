document.querySelectorAll('[data-copiar]').forEach(botao => {
  botao.addEventListener('click', async () => {
    try { await navigator.clipboard.writeText(botao.dataset.copiar); const texto=botao.textContent; botao.textContent='Copiado!'; setTimeout(()=>botao.textContent=texto,1800); }
    catch { botao.textContent='Selecione o texto e copie com Ctrl+C'; }
  });
});
document.querySelectorAll('[data-pesquisa]').forEach(campo => campo.addEventListener('input', () => {
  const busca=campo.value.toLocaleLowerCase('pt-BR');
  document.querySelectorAll('.pesquisavel').forEach(item => { item.hidden=!item.textContent.toLocaleLowerCase('pt-BR').includes(busca); });
}));

// O servidor verifica a participação em toda consulta. O texto nunca é interpretado como HTML.
document.querySelectorAll('[data-chat-url]').forEach(chat => {
  const lista=chat.querySelector('[data-chat-mensagens]');
  const status=chat.querySelector('[data-chat-status]');
  const form=chat.querySelector('[data-chat-form]');
  let ultima=Number(chat.dataset.ultima || 0), ativo=true;
  lista.scrollTop=lista.scrollHeight;
  async function atualizar() {
    if(!ativo)return;
    if(document.hidden){setTimeout(atualizar,5000);return;}
    try {
      const resposta=await fetch(chat.dataset.chatUrl+'?depois='+ultima,{headers:{Accept:'application/json'},cache:'no-store'});
      if(resposta.status===403 || resposta.status===401 || resposta.redirected) {
        ativo=false; lista.replaceChildren(); if(form)form.hidden=true;
        status.textContent='Acesso encerrado. Entre novamente e confirme sua participação no grupo.';return;
      }
      if(!resposta.ok)throw new Error('Falha na atualização');
      const dados=await resposta.json();
      const acompanhar=lista.scrollHeight-lista.scrollTop-lista.clientHeight<70;
      for(const m of dados.mensagens) {
        if(m.id<=ultima)continue;
        chat.querySelector('[data-chat-vazio]')?.remove();
        const item=document.createElement('article');item.className='chat-mensagem'+(m.minha?' minha':'');
        const linha=document.createElement('div');linha.className='linha';
        const nome=document.createElement('b');nome.textContent=m.nome;
        const hora=document.createElement('small');hora.textContent=m.horario;
        const texto=document.createElement('p');texto.className='preservar';texto.textContent=m.texto;
        linha.append(nome,hora);item.append(linha,texto);lista.append(item);ultima=m.id;
        if(lista.children.length>100)lista.firstElementChild.remove();
      }
      if(acompanhar)lista.scrollTop=lista.scrollHeight;
      if(form)form.hidden=!dados.podeEnviar;
      status.textContent=dados.podeEnviar?'Atualizado. As mensagens chegam automaticamente a cada 5 segundos.':'Chat somente para leitura: o grupo foi cancelado ou expirou.';
    } catch {status.textContent='Não foi possível atualizar agora. Suas mensagens digitadas foram mantidas; tentando novamente.';}
    if(ativo)setTimeout(atualizar,5000);
  }
  setTimeout(atualizar,5000);
});

// Mostra apenas o que é necessário para a decisão atual.
document.querySelectorAll('[data-decisao]').forEach(select=>{
  const form=select.closest('form'),campo=form.querySelector('[data-motivo-decisao]');
  function atualizar(){const recusar=select.value==='nao';campo.hidden=!recusar;campo.querySelector('textarea').required=recusar;}
  select.addEventListener('change',atualizar);atualizar();
});
document.querySelectorAll('[data-corrida-form]').forEach(form=>{
  const input=form.querySelector('[data-total-corrida]'),previa=form.querySelector('[data-previa-parcela]');
  input.addEventListener('input',()=>{const total=Number(input.value),pessoas=Number(form.dataset.pessoas);previa.textContent=total>0&&pessoas>0?(total/pessoas).toLocaleString('pt-BR',{style:'currency',currency:'BRL'}):'—';});
});
