/* Mapas e estimativas pelo servidor; sem API paga e sem exigir duração manual. */
(() => {
  'use strict';
  const q=(el,s)=>el?.querySelector(s),qa=(el,s)=>[...el.querySelectorAll(s)];
  const cache=new Map(),campos=new Map();let offset=0;
  const valido=p=>Array.isArray(p)&&p.length===2&&p.every(Number.isFinite)&&Math.abs(p[0])<=90&&Math.abs(p[1])<=180;
  const ler=(lat,lon)=>lat==null||lon==null||String(lat).trim()===''||String(lon).trim()===''?null:(valido([Number(lat),Number(lon)])?[Number(lat),Number(lon)]:null);
  const km=n=>(n/1000).toLocaleString('pt-BR',{maximumFractionDigits:1});
  const hora=n=>new Date(n).toLocaleString('pt-BR',{timeZone:'America/Recife',hour:'2-digit',minute:'2-digit'});
  function avisar(el,texto,erro=false){if(!el)return;el.textContent=texto;el.classList.toggle('status-falha',erro);}
  async function api(url,body){
    const chave=url+(body?JSON.stringify(body):'');if(cache.has(chave))return cache.get(chave);
    const ctrl=new AbortController(),timer=setTimeout(()=>ctrl.abort(),20000);
    try{
      const headers={Accept:'application/json'};if(body){headers['Content-Type']='application/json';headers['X-CSRF-TOKEN']=document.querySelector('input[name="_csrf"]')?.value||'';}
      const r=await fetch(url,{method:body?'POST':'GET',credentials:'same-origin',headers,body:body?JSON.stringify(body):undefined,signal:ctrl.signal});
      if(r.redirected)throw new Error('Sua sessão terminou. Entre novamente para usar o mapa.');
      const dados=await r.json();if(!r.ok)throw new Error(dados.mensagem||'Não foi possível consultar o mapa. Tente novamente.');
      cache.set(chave,dados);return dados;
    }catch(e){if(e.name==='AbortError')throw new Error('O mapa demorou a responder. Tente novamente; seus endereços continuam preenchidos.');throw e;}
    finally{clearTimeout(timer);}
  }
  function abrirMapa(el,centro=[-8.055,-34.91]){
    if(!el||!window.L)throw new Error('O mapa não carregou. Atualize a página com Ctrl+F5.');
    el.hidden=false;if(el._mapa){setTimeout(()=>el._mapa.invalidateSize(),0);return el._mapa;}
    const m=L.map(el,{scrollWheelZoom:false}).setView(centro,13);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'}).addTo(m);
    el._mapa=m;setTimeout(()=>m.invalidateSize(),20);return m;
  }
  function pino(m,p,texto,numero){
    const span=document.createElement('span');span.className='numero-mapa';span.textContent=numero;
    const tip=document.createElement('span');tip.textContent=texto;
    return L.marker(p,{icon:L.divIcon({html:span,className:'pino-comparticar',iconSize:[34,34],iconAnchor:[17,17]})}).bindPopup(tip).addTo(m);
  }
  function desenhar(area,pontos,rotulos,rota){
    const m=abrirMapa(area,pontos[0]);if(area._camada)area._camada.remove();const camada=L.featureGroup().addTo(m);area._camada=camada;
    if(rota.desenho?.length)L.polyline(rota.desenho.map(p=>[p[1],p[0]]),{color:'#245bea',weight:5,opacity:.85}).addTo(camada);
    pontos.forEach((p,n)=>pino(camada,p,rotulos[n],n===pontos.length-1?'D':String(n)));
    m.fitBounds(camada.getBounds(),{padding:[30,30],maxZoom:16});return m;
  }
  class Endereco {
    constructor(el){
      this.el=el;this.input=q(el,'[data-endereco]');this.lat=q(el,'[data-lat]');this.lon=q(el,'[data-lon]');this.status=q(el,'[data-status-local]');this.resultados=q(el,'[data-resultados]');this.versao=0;
      const inicial=el.closest('[data-ponto-inicial]');if(inicial){const p=ler(inicial.dataset.latInicial,inicial.dataset.lonInicial);if(p){this.lat.value=p[0];this.lon.value=p[1];avisar(this.status,'Localização salva.');}}
      this.input.addEventListener('input',()=>{this.versao++;this.lat.value='';this.lon.value='';this.resultados.replaceChildren();this.marker?.remove();avisar(this.status,'');el.dispatchEvent(new CustomEvent('local-alterado',{bubbles:true}));});
      q(el,'[data-localizar]')?.addEventListener('click',()=>this.buscar(true).catch(e=>avisar(this.status,e.message,true)));
      q(el,'[data-posicao]')?.addEventListener('click',()=>this.localizacao());
      this.input.addEventListener('change',()=>{if(!this.ponto()&&this.input.value.trim().length>=6)this.buscar(false).catch(e=>avisar(this.status,e.message,true));});
      campos.set(el,this);
    }
    ponto(){return ler(this.lat.value,this.lon.value);}
    escolher(p,nome){
      if(nome)this.input.value=nome.slice(0,250);this.lat.value=p[0];this.lon.value=p[1];this.resultados.replaceChildren();
      avisar(this.status,'✓ Ponto confirmado no mapa.');this.el.dispatchEvent(new CustomEvent('local-confirmado',{bubbles:true}));
      if(this.mapa){this.marker?.remove();this.marker=pino(this.mapa,p,this.input.value,'●');this.mapa.setView(p,16);}
    }
    mostrar(){
      const area=q(this.el,'[data-mapa-local]');this.mapa=abrirMapa(area,this.ponto()||[-8.055,-34.91]);
      if(!area.dataset.clique){this.mapa.on('click',e=>this.escolher([e.latlng.lat,e.latlng.lng]));area.dataset.clique='sim';}
      if(this.ponto())this.escolher(this.ponto());
    }
    async buscar(mostrar){
      if(this.ponto()){if(mostrar)this.mostrar();return this.ponto();}
      const texto=this.input.value.trim();if(!texto)throw new Error('Digite um endereço ou use sua localização.');
      if(this.emBusca)return this.emBusca;
      const versao=this.versao;avisar(this.status,'Buscando o endereço…');const botao=q(this.el,'[data-localizar]');if(botao)botao.disabled=true;
      this.emBusca=(async()=>{
        const locais=await api('/mapas/enderecos?q='+encodeURIComponent(texto));if(versao!==this.versao)return null;
        this.resultados.replaceChildren();
        if(locais.length===1){const p=locais[0];this.escolher([p.coordenada.latitude,p.coordenada.longitude],p.endereco);if(mostrar)this.mostrar();return this.ponto();}
        for(const local of locais){const b=document.createElement('button');b.type='button';b.className='resultado-local';b.textContent=local.endereco;
          b.addEventListener('click',()=>{this.escolher([local.coordenada.latitude,local.coordenada.longitude],local.endereco);if(mostrar)this.mostrar();});this.resultados.append(b);}
        avisar(this.status,locais.length?'Escolha um dos endereços encontrados abaixo.':'Não encontramos esse endereço. Inclua rua, número, bairro e cidade ou marque o local no mapa.',!locais.length);
        if(!locais.length||mostrar)this.mostrar();return null;
      })();
      try{return await this.emBusca;}finally{this.emBusca=null;if(botao)botao.disabled=false;}
    }
    async resolver(){const ponto=this.ponto()||await this.buscar(false);if(!ponto){this.resultados.scrollIntoView({block:'center',behavior:'smooth'});q(this.resultados,'button')?.focus();throw new Error('Escolha o endereço correto nas sugestões para continuar.');}return ponto;}
    localizacao(){
      if(!navigator.geolocation){avisar(this.status,'Localização indisponível neste navegador. Digite o endereço.',true);return;}
      avisar(this.status,'Autorize sua localização no navegador.');
      navigator.geolocation.getCurrentPosition(p=>{if(!this.input.value.trim())this.input.value='Meu ponto de embarque (localização atual)';this.escolher([p.coords.latitude,p.coords.longitude]);this.mostrar();},()=>avisar(this.status,'Não foi possível obter sua posição. Digite o endereço ou marque o ponto no mapa.',true),{enableHighAccuracy:true,timeout:12000,maximumAge:30000});
    }
  }
  qa(document,'[data-local]').forEach(el=>new Endereco(el));
  qa(document,'[data-favorito-para]').forEach(select=>select.addEventListener('change',()=>{if(!select.value)return;const input=document.querySelector('[name="'+select.dataset.favoritoPara+'"]');input.value=select.value;input.dispatchEvent(new Event('input',{bubbles:true}));input.dispatchEvent(new Event('change',{bubbles:true}));}));
  fetch('/mapas/horario',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{offset=d.agora-Date.now();qa(document,'[data-hora-servidor]').forEach(el=>el.textContent='Horário de Recife · agora '+hora(d.agora));}).catch(()=>{});
  qa(document,'[data-planejar]').forEach(form=>{
    const enderecos=qa(form,'[data-local]').map(el=>campos.get(el)),area=q(form,'[data-mapa-preview]'),status=q(form,'[data-status-rota]');let rota=null,assinatura='',calculando=null,reenviar=false,timer;
    const resumo=()=>{
      q(form,'[data-resumo-origem]').textContent=enderecos[0].input.value||'Onde começa?';q(form,'[data-resumo-destino]').textContent=enderecos[1].input.value||'Para onde vamos?';
      const marcado=q(form,'[name="quando"]:checked')?.value==='agendar';const data=q(form,'[name="saidaMarcada"]');q(form,'[data-campo-agendamento]').hidden=!marcado;data.required=marcado;data.disabled=!marcado;
      if(!rota){q(form,'[data-resumo-tempo]').textContent='Rota a calcular';q(form,'[data-resumo-chegada]').textContent='O mapa informa o tempo e a previsão de chegada.';return;}
      const inicio=marcado?new Date(data.value+'-03:00').getTime():Date.now()+offset+30000;
      q(form,'[data-resumo-tempo]').textContent=km(rota.metros)+' km · '+Math.max(1,Math.ceil(rota.segundos/60))+' min';
      q(form,'[data-resumo-chegada]').textContent=Number.isFinite(inicio)?'Chegada estimada às '+hora(inicio+rota.segundos*1000)+' · sem trânsito ao vivo.':'Escolha o horário de saída.';
    };
    function rotaAtual(){return rota && enderecos.every(e=>e.ponto()) && JSON.stringify(enderecos.map(e=>e.ponto()))===assinatura;}
    async function calcular(){
      if(rotaAtual()){resumo();avisar(status,'✓ Rota calculada. O tempo será recalculado quando novos embarques entrarem no grupo.');return rota;}
      if(calculando)return calculando;
      const botao=q(form,'[data-rota-preview]');botao.disabled=true;avisar(status,'Buscando os pontos e calculando o caminho…');
      calculando=(async()=>{const pontos=[];for(const e of enderecos)pontos.push(await e.resolver());const nova=JSON.stringify(pontos);
        if(rota&&nova===assinatura){resumo();return rota;}
        const r=await api('/mapas/rota',{pontos:pontos.map(p=>({latitude:p[0],longitude:p[1]}))});
        rota=r;assinatura=nova;desenhar(area,pontos,enderecos.map(e=>e.input.value),r);resumo();avisar(status,'✓ Rota calculada. O tempo será recalculado quando novos embarques entrarem no grupo.');return r;
      })();
      try{return await calculando;}catch(e){rota=null;resumo();avisar(status,e.message,true);throw e;}finally{calculando=null;botao.disabled=false;}
    }
    form.addEventListener('input',resumo);form.addEventListener('change',resumo);
    form.addEventListener('local-alterado',()=>{rota=null;resumo();});
    form.addEventListener('local-confirmado',()=>{clearTimeout(timer);if(enderecos.every(e=>e.ponto()))timer=setTimeout(()=>calcular().catch(()=>{}),100);resumo();});
    q(form,'[data-rota-preview]').addEventListener('click',()=>calcular().catch(()=>{}));
    form.addEventListener('submit',async e=>{if(reenviar||e.submitter?.hasAttribute('data-salvar-trajeto')||rotaAtual())return;e.preventDefault();const botao=e.submitter;try{await calcular();reenviar=true;form.requestSubmit(botao);}catch(erro){avisar(status,erro.message||'Não foi possível publicar. Confira os endereços e tente novamente.',true);}});
    resumo();try{abrirMapa(area);}catch(e){avisar(status,e.message,true);}
    if(enderecos.every(e=>e.ponto()))calcular().catch(()=>{});
  });
  qa(document,'form[action$="/grupos/pedir-vaga"]').forEach(form=>{let pronto=false;form.addEventListener('submit',async e=>{if(pronto)return;const locais=qa(form,'[data-local]');if(!locais.length||locais.every(el=>campos.get(el).ponto()))return;e.preventDefault();try{for(const el of locais)await campos.get(el).resolver();pronto=true;form.requestSubmit(e.submitter);}catch(erro){avisar(campos.get(locais[0]).status,erro.message,true);}});});
  qa(document,'[data-mapa-grupo]').forEach(grupo=>{
    const itens=qa(q(grupo,'[data-embarques]'),':scope > li'),pontos=itens.map(el=>ler(el.dataset.lat,el.dataset.lon)),area=q(grupo,'[data-mapa-rota]'),status=q(grupo,'[data-status-rota]');let minhaPosicao,precisao,watch=null;
    async function calcular(){
      if(pontos.some(p=>!p)){avisar(status,'Este grupo antigo tem um endereço sem localização confirmada. O roteiro escrito e o Google Maps continuam disponíveis.',true);return;}
      const botao=q(grupo,'[data-calcular-rota]');if(botao)botao.disabled=true;avisar(status,'Calculando as paradas do grupo…');
      try{const rota=await api('/mapas/rota',{pontos:pontos.map(p=>({latitude:p[0],longitude:p[1]}))});desenhar(area,pontos,itens.map(i=>i.dataset.rotulo),rota);let restante=rota.metros,segundos=rota.segundos;
        itens.slice(0,-1).forEach((el,n)=>{avisar(q(el,'[data-km-restantes]'),km(restante)+' km até o destino · ≈ '+Math.max(1,Math.ceil(segundos/60))+' min dirigindo');restante-=rota.trechos[n].metros;segundos-=rota.trechos[n].segundos;});
        avisar(status,'Rota do grupo: '+km(rota.metros)+' km · ≈ '+Math.max(1,Math.ceil(rota.segundos/60))+' min dirigindo, além dos embarques. A ordem é a aprovada pelo grupo.');
      }catch(e){avisar(status,e.message,true);}finally{if(botao)botao.disabled=false;}
    }
    q(grupo,'[data-calcular-rota]')?.addEventListener('click',calcular);calcular();
    q(grupo,'[data-usar-local-grupo]')?.addEventListener('click',()=>{
      if(!navigator.geolocation){avisar(status,'Seu navegador não disponibilizou a localização.',true);return;}if(watch!==null)return;
      avisar(status,'Autorize sua localização para acompanhar sua própria posição neste mapa.');
      watch=navigator.geolocation.watchPosition(p=>{try{const m=abrirMapa(area),atual=[p.coords.latitude,p.coords.longitude];minhaPosicao?.remove();precisao?.remove();minhaPosicao=L.circleMarker(atual,{radius:8,color:'#fff',weight:3,fillColor:'#1678ff',fillOpacity:1}).addTo(m).bindPopup('Sua localização atual');precisao=L.circle(atual,{radius:Math.min(500,p.coords.accuracy),color:'#1678ff',weight:1,fillOpacity:.07}).addTo(m);q(grupo,'[data-parar-local-grupo]').hidden=false;avisar(q(grupo,'[data-status-localizacao]'),'Sua posição está no mapa. Precisão aproximada: '+Math.round(p.coords.accuracy)+' m.');}catch(e){avisar(status,e.message,true);}},()=>{avisar(q(grupo,'[data-status-localizacao]'),'Localização não autorizada ou indisponível. O roteiro da viagem continua funcionando.',true);navigator.geolocation.clearWatch(watch);watch=null;},{enableHighAccuracy:true,timeout:12000,maximumAge:10000});
    });
    q(grupo,'[data-parar-local-grupo]')?.addEventListener('click',e=>{if(watch!==null)navigator.geolocation.clearWatch(watch);watch=null;minhaPosicao?.remove();precisao?.remove();e.currentTarget.hidden=true;avisar(q(grupo,'[data-status-localizacao]'),'Acompanhamento da sua posição encerrado.');});
    window.addEventListener('pagehide',()=>{if(watch!==null)navigator.geolocation.clearWatch(watch);});
  });
  function distancia(a,b){const rad=n=>n*Math.PI/180;const h=Math.sin(rad(b[0]-a[0])/2)**2+Math.cos(rad(a[0]))*Math.cos(rad(b[0]))*Math.sin(rad(b[1]-a[1])/2)**2;return 6371*2*Math.asin(Math.sqrt(Math.min(1,h)));}
  const cards=qa(document,'[data-outro="true"]');
  q(document,'[data-filtrar-proximos]')?.addEventListener('click',async e=>{
    const box=e.currentTarget.closest('details'),status=q(box,'[data-status-filtro]');
    try{const p=await campos.get(q(box,'[data-local]')).resolver();let n=0;for(const card of cards){const origem=ler(card.dataset.grupoLat,card.dataset.grupoLon),d=origem?distancia(p,origem):Infinity;card.hidden=d>3;if(!card.hidden)n++;avisar(q(card,'[data-distancia-grupo]'),Number.isFinite(d)?d.toFixed(1).replace('.',',')+' km em linha reta da sua referência à saída.':'Localização não confirmada.');}avisar(status,n+' viagem(ns) com saída até 3 km. Esse limite também é conferido ao pedir vaga.');}catch(erro){avisar(status,erro.message,true);}
  });
  q(document,'[data-limpar-proximos]')?.addEventListener('click',()=>{cards.forEach(c=>c.hidden=false);avisar(q(document,'[data-status-filtro]'),'Mostrando todas as viagens abertas.');});
})();
