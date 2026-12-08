"""Protótipo navegável com capturas reais de teste, incorporadas para uso offline."""
from pathlib import Path
from base64 import b64encode
from html import escape
root=Path(__file__).resolve().parents[1]
telas=[
 ('inicio','Visão geral','estudante','previas-entrega/painel.png'),
 ('entrar','Entrar','estudante','previas-entrega/entrar.png'),
 ('cadastro','Cadastro','estudante','previas-cadastro/cadastro-arquivo-ou-link.png'),
 ('planejar','Planejar viagem','estudante','previas-entrega/planejar.png'),
 ('grupos','Grupos de viagem','estudante','previas-entrega/grupos.png'),
 ('roteiro','Roteiro e paradas','estudante','previas-rotas-automaticas/viagem-paradas-real.png'),
 ('registro','Registro da viagem','estudante','previas-entrega/registro.png'),
 ('pagamento','Pagamento da corrida','estudante','previas-pagamentos-perfis/04-passageiro-paga.png'),
 ('quitado','Corrida quitada','estudante','previas-pagamentos-perfis/05-corrida-quitada.png'),
 ('espaco','Favoritos e checklists','estudante','previas-entrega/favoritos-checklists.png'),
 ('avaliacoes','Avaliações recebidas','estudante','previas-pagamentos-perfis/07-avaliacoes-anonimas.png'),
 ('perfil','Perfil e apresentação','estudante','previas-administracao/perfil-apresentacao.png'),
 ('conta','Minha conta','estudante','previas-cadastro/minha-conta-comprovante.png'),
 ('admin-resumo','Resumo','admin','previas-administracao/admin-resumo.png'),
 ('admin-vinculos','Cadastros e vínculos','admin','previas-administracao/admin-vinculos.png'),
 ('admin-usuarios','Usuários','admin','previas-administracao/admin-usuarios.png'),
 ('admin-viagens','Viagens e análises','admin','previas-administracao/admin-viagens.png'),
 ('admin-financeiro','Financeiro','admin','previas-administracao/admin-financeiro.png'),
 ('admin-avisos','Avisos','admin','previas-administracao/admin-avisos.png'),
 ('admin-historico','Histórico de decisões','admin','previas-administracao/admin-historico.png'),
 ('admin-conta','Minha conta administrativa','admin','previas-administracao/admin-conta.png'),
 ('celular','Celular: estudante','estudante','previas-pagamentos-perfis/09-pagamento-celular.png'),
 ('admin-celular','Celular: administração','admin','previas-administracao/admin-celular.png')]
css='''*{box-sizing:border-box}body{margin:0;background:#f3f6fc;color:#17335a;font:15px/1.5 system-ui,sans-serif}aside{position:fixed;inset:0 auto 0 0;width:238px;background:white;border-right:1px solid #dce5f2;padding:24px 18px;overflow:auto}.brand{font-size:24px;font-weight:800;letter-spacing:-1px}.sub{font-size:11px;color:#617695}.abas{display:flex;gap:7px;margin:20px 0}button{cursor:pointer;font:inherit;border:1px solid #d6e2fa;background:#edf2ff;color:#2454b1;border-radius:9px;padding:9px 12px}button.ativo{background:#2458e8;color:white}nav a{display:block;padding:9px 12px;color:#526988;text-decoration:none;border-radius:8px;font-size:13px}nav a.ativo{background:#eaf0ff;color:#2458e8;font-weight:700}main{margin-left:238px;padding:26px 30px}h1{font-size:27px;margin:8px 0}header p{max-width:850px;font-size:13px}.aviso{background:#eaf2ff;border:1px solid #d7e4fb;border-radius:12px;padding:14px 18px;font-size:12px;margin:20px 0}.foto{background:white;border:1px solid #d8e3f2;border-radius:15px;padding:12px;overflow:auto}img{display:block;width:100%;height:auto;border-radius:8px}img.ampliada{width:auto;max-width:none}.barra{display:flex;align-items:center;justify-content:space-between;gap:20px;margin-bottom:18px}.barra small{color:#526988}.screen[hidden],[hidden]{display:none!important}button:focus-visible,a:focus-visible{outline:3px solid #39baca;outline-offset:3px}@media(max-width:800px){aside{position:static;width:auto;border-right:0}main{margin:0;padding:18px}nav{display:flex;overflow:auto}nav a{white-space:nowrap}h1{font-size:23px}}'''
nav=''.join('<a data-role="'+role+'" href="#'+i+'">'+escape(t)+'</a>' for i,t,role,f in telas)
sections=''
for i,t,role,f in telas:
 data=b64encode((root/f).read_bytes()).decode()
 nota='Captura do roteiro com mapa consultado em 07/12/2026; demais capturas da revisão de 08/12/2026.' if i=='roteiro' else 'Captura da revisão de 08/12/2026 em banco isolado.'
 sections+='<section class="screen" id="'+i+'" data-role="'+role+'" hidden><div class="barra"><div><h1>'+escape(t)+'</h1><small>'+nota+'</small></div><button class="ampliar">Ampliar imagem</button></div><div class="foto"><img alt="'+escape(t)+' - dados fictícios de teste" src="data:image/png;base64,'+data+'"></div></section>'
js='''let papel='estudante';function mostrar(id){let sec=document.getElementById(id);if(!sec){id=papel==='admin'?'admin-resumo':'inicio';sec=document.getElementById(id)}papel=sec.dataset.role;document.querySelectorAll('.screen').forEach(x=>x.hidden=x!==sec);document.querySelectorAll('nav a').forEach(x=>{x.hidden=x.dataset.role!==papel;x.classList.toggle('ativo',x.hash==='#'+id)});document.querySelectorAll('[data-trocar]').forEach(x=>x.classList.toggle('ativo',x.dataset.trocar===papel));document.title='CompartiCar · '+sec.querySelector('h1').textContent;window.scrollTo(0,0)}document.querySelectorAll('[data-trocar]').forEach(x=>x.onclick=()=>{location.hash=x.dataset.trocar==='admin'?'admin-resumo':'inicio'});document.querySelectorAll('.ampliar').forEach(x=>x.onclick=()=>{const img=x.closest('section').querySelector('img');img.classList.toggle('ampliada');x.textContent=img.classList.contains('ampliada')?'Ajustar à tela':'Ampliar imagem'});addEventListener('hashchange',()=>mostrar(location.hash.slice(1)));mostrar(location.hash.slice(1));'''
html='<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>CompartiCar · Protótipos</title><style>'+css+'</style></head><body><aside><div class="brand">CompartiCar.</div><p class="sub">PRÉVIAS DA APLICAÇÃO</p><div class="abas"><button data-trocar="estudante">Estudante</button><button data-trocar="admin">Gestão</button></div><nav>'+nav+'</nav></aside><main><header><p>Protótipo navegável de alta fidelidade · Capturas da aplicação com dados fictícios.</p></header><div class="aviso">Escolha uma tela no menu. As imagens mostram estados reais de teste; os formulários da imagem não gravam dados. Para executar as funcionalidades, use o sistema Spring Boot. A separação entre gestão e estudante é aplicada no servidor do produto.</div>'+sections+'</main><script>'+js+'</script></body></html>'
(root/'prototipos.html').write_text(html)
print('Protótipos:',len(telas),'telas; imagens incorporadas; navegação por papel; sem dependência de internet.')
