"""Conferência estática de artefatos; não substitui Cucumber, navegador ou parser CML."""
from pathlib import Path
from html.parser import HTMLParser
import re, json
root=Path(__file__).resolve().parents[2]
class Html(HTMLParser):
 def __init__(self):super().__init__();self.ids=[];self.targets=[];self.screens=[];self.labels=[];self.in_script=False;self.js=''
 def handle_starttag(self,tag,attrs):
  a=dict(attrs)
  if 'id' in a:self.ids.append(a['id'])
  if tag=='section' and 'screen' in a.get('class','').split():self.screens.append(a['id'])
  if a.get('href','').startswith('#'):self.targets.append(a['href'][1:])
  if 'data-go' in a:self.targets.append(a['data-go'])
  if tag=='script':self.in_script=True
 def handle_endtag(self,tag):
  if tag=='script':self.in_script=False
 def handle_data(self,text):
  if self.in_script:self.js+=text
h=Html();h.feed((root/'docs/prototipos.html').read_text())
assert len(h.ids)==len(set(h.ids)), 'IDs duplicados'
assert set(h.targets)<=set(h.ids), 'Navegação aponta para tela inexistente'
assert len(h.screens)==23, "A galeria deve conter as 23 telas documentadas"
expressions=[]
for path in (root/'src/test/java/br/edu/cesar/comparticar/bdd').glob('*.java'):
 for exp in re.findall(r'@(?:Given|When|Then)\("([^"\n]*(?:\\.[^"\n]*)*)"\)',path.read_text()):
  exp=exp.replace('\\"','"')
  regex=re.escape(exp).replace(re.escape('{string}'),'"[^"\\n]*"').replace(re.escape('{long}'),r'-?\d+').replace(re.escape('{int}'),r'-?\d+')
  expressions.append(re.compile('^'+regex+'$'))
count=0;steps=0
for path in (root/'src/test/resources/features').glob('*.feature'):
 text=path.read_text()
 for match in re.finditer(r'^\s*(?:Dado|Dada|Dados|Dadas|Quando|Então|E|Mas)\s+(.+)$',text,re.M):
  step=match.group(1);matches=sum(bool(exp.fullmatch(step)) for exp in expressions)
  assert matches==1,(str(path),step,matches)
  steps+=1
 for block in re.split(r'^\s*(?:Esquema do Cenário|Cenário):',text,flags=re.M)[1:]:
  if 'Exemplos:' in block:
   rows=re.findall(r'^\s*\|.*\|\s*$',block,re.M);count+=len(rows)-1
  else:count+=1
cml=(root/'docs/modelo.cml').read_text()
contexts=set(re.findall(r'BoundedContext\s+(\w+)',cml))
contains=set(re.search(r'contains ([^\n]+)',cml).group(1).replace(' ','').split(','))
assert contexts==contains and len(contexts)==6
refs=set(re.findall(r'-\s*(?:List<)?(\w+)',cml))
types=set(re.findall(r'(?:Entity|ValueObject|DomainEvent)\s+(\w+)',cml))
assert refs<=types,(refs-types)
assert cml.count('{')==cml.count('}')
assert 'Entity ModeloMensagem' not in cml
body=re.search(r'Entity MensagemGrupo\s*\{([^}]+)',cml).group(1)
java=(root/'src/main/java/br/edu/cesar/comparticar/dominio/entidades/MensagemGrupo.java').read_text()
for field in re.findall(r'private \w+ (\w+)',java):assert re.search(r'\b'+field+r'\b',body),field
# Links relativos dos documentos ativos; URLs e âncoras são tratados separadamente.
active=['README.md','docs/dominio.md','docs/mapa-historias.md','docs/arquitetura.md','docs/rastreabilidade.md','docs/uso-ia.md','docs/validacao-cml.md','docs/PROTOTIPOS.md','docs/ATUALIZACAO_DOCUMENTACAO_E_TESTES.md','docs/CONFERENCIA_ENTREGA.md','docs/REGISTRO_CONTRIBUICOES.md','docs/ROTEIRO_VALIDACAO_POR_INTEGRANTE.md','docs/PUBLICAR_NO_GITHUB.md','docs/interacoes-ia/README.md']
for name in active:
 file=root/name
 if not file.exists():continue
 for target in re.findall(r'\]\(([^)]+)\)',file.read_text()):
  if '://' in target or target.startswith('#'):continue
  assert (file.parent/target.split('#')[0]).exists(),(name,target)
print(json.dumps({'telas_prototipo':len(h.screens),'cenarios_bdd_expandidos':count,'passos_textuais_com_definicao_unica':steps,'contextos_cml':len(contexts),'limite':'Conferência estática; não executa Cucumber nem parser Context Mapper.'},ensure_ascii=False,indent=2))
(root/'docs/auditoria/prototipo-verificacao.js').write_text(h.js)
