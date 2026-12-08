"""Gera a especificação PDF usando os dados funcionais e a conferência vigentes."""
from pathlib import Path
import json,re
from xml.sax.saxutils import escape
from reportlab.platypus import SimpleDocTemplate,Paragraph,Spacer,PageBreak,LongTable,TableStyle,KeepTogether
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet,ParagraphStyle
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4

root=Path(__file__).resolve().parents[1]
dados=json.loads((root/'especificacao-funcional.json').read_text())
saida=root/'CompartiCar_Funcionalidades_e_Requisitos.pdf'
styles=getSampleStyleSheet()
styles.add(ParagraphStyle(name='Capa',fontName='Helvetica-Bold',fontSize=27,leading=32,textColor=colors.HexColor('#123368'),spaceAfter=18))
styles.add(ParagraphStyle(name='TituloCcar',fontName='Helvetica-Bold',fontSize=17,leading=22,textColor=colors.HexColor('#123368'),spaceAfter=12))
styles.add(ParagraphStyle(name='TextoCcar',fontName='Helvetica',fontSize=9.4,leading=14,spaceAfter=8,textColor=colors.HexColor('#243b59')))
styles.add(ParagraphStyle(name='CelulaCcar',fontName='Helvetica',fontSize=8.6,leading=12,textColor=colors.HexColor('#243b59')))
styles.add(ParagraphStyle(name='CabecalhoCcar',fontName='Helvetica-Bold',fontSize=8.6,leading=12,textColor=colors.white))
styles.add(ParagraphStyle(name='PequenoCcar',fontName='Helvetica',fontSize=8,leading=11,textColor=colors.HexColor('#52647b'),spaceAfter=8))

def normal(t):
    for c in ['—','–','‑','−']:t=t.replace(c,'-')
    return t.replace('**','')
def p(t,style='TextoCcar'):return Paragraph(escape(normal(t)),styles[style])
def tabela(linhas,larguras):
    celulas=[[p(c,'CabecalhoCcar' if n==0 else 'CelulaCcar') for c in row] for n,row in enumerate(linhas)]
    t=LongTable(celulas,colWidths=larguras,repeatRows=1,hAlign='LEFT')
    t.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),colors.HexColor('#173d74')),('ROWBACKGROUNDS',(0,1),(-1,-1),[colors.white,colors.HexColor('#f1f5fc')]),('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),9),('RIGHTPADDING',(0,0),(-1,-1),9),('TOPPADDING',(0,0),(-1,-1),8),('BOTTOMPADDING',(0,0),(-1,-1),8),('LINEBELOW',(0,0),(-1,0),.5,colors.HexColor('#173d74')),('LINEBELOW',(0,1),(-1,-1),.3,colors.HexColor('#dce5f2'))]))
    return t

def rodape(c,doc):
    c.saveState();w,h=A4;c.setStrokeColor(colors.HexColor('#dbe4f2'));c.line(42,39,w-42,39);c.setFont('Helvetica',7.5);c.setFillColor(colors.HexColor('#52647b'));c.drawString(42,27,'CompartiCar | Especificação e conferência | 08/12/2026');c.drawRightString(w-42,27,str(doc.page));c.restoreState()

story=[Spacer(1,12),p('CompartiCar','Capa'),p('Funcionalidades, regras e requisitos','TituloCcar'),p('Revisão de 08/12/2026 - Java 17 / Spring Boot / JPA / apresentação web.'),p('Equipe: João Falcão Ferraz Neto, Guilherme Melo e Gabriel Tabosa.'),p('Professor autorizou três integrantes, conforme informação fornecida por João. O enunciado geral está preservado em docs/fontes/enunciado-professor.pdf.'),p('Esta revisão documenta nove funcionalidades e 45 regras. Menus, resumo e consultas isoladas não são contados como funções independentes.'),p('Responsabilidade funcional indica desenvolvimento, integração, revisão, teste e apresentação. Não comprova autoria individual de código assistido por IA. Contribuições reais precisam ser registradas pelo grupo.','PequenoCcar'),Spacer(1,12)]
linhas=[['Integrante','Combinação documentada','Adicional']]
linhas += [['João Falcão Ferraz Neto','Viagens/grupos: alta. Pagamentos/acertos: alta.','Mapas e análises integram essas funções.'],['Guilherme Melo','Contas/vínculo: média. Favoritos: baixa. Checklists: baixa.','Segregação administrativa integra contas.'],['Gabriel Tabosa','Avaliações: média. Apresentação pessoal: baixa. Avisos: baixa.','Chat privado: média adicional.']]
story+=[tabela(linhas,[126,241,144]),Spacer(1,14),p('A classificação é uma estimativa técnica justificada, sujeita à avaliação acadêmica. O chat não foi rebaixado para caber na vaga dos antigos modelos de mensagem.','PequenoCcar'),PageBreak()]
for f in dados['funcionalidades']:
    story += [p(f['id']+' - '+f['titulo'],'TituloCcar'),p('Responsável: '+f['responsavel']+' | Complexidade: '+f['complexidade']),p(f['descricao']),p('Ações de gravação: '+f['gravacoes']),p('Entidades: '+f['entidades'],'PequenoCcar'),p('Consultas relevantes: '+f['consultas'],'PequenoCcar'),p('Justificativa de complexidade: '+f['justificativa'],'PequenoCcar'),p('Onde demonstrar: '+f['telas'],'PequenoCcar'),p('Código: '+f['codigo'],'PequenoCcar'),p('Verificação: '+f['testes'],'PequenoCcar'),Spacer(1,5),tabela([['RN','Regra verificável']]+[[r['id'],r['descricao']] for r in f['regras']],[80,431]),PageBreak()]
story += [p('Conferência do enunciado','TituloCcar'),p('Fonte: Trabalho em grupo, professor Saulo Araújo, sete páginas. O quadro distingue evidência executada de ações externas ainda pendentes.')]
texto=(root/'CONFERENCIA_ENTREGA.md').read_text()
linhas=[['Exigência','Pág.','Situação e evidência']]
for linha in texto.splitlines():
    if linha.startswith('| ') and not linha.startswith('| Exigência'):
        partes=[x.strip() for x in linha.strip().strip('|').split('|')]
        if len(partes)==3:linhas.append(partes)
story += [tabela(linhas,[141,44,326]),Spacer(1,14),p('Resultados da revisão','TituloCcar'),p('41 testes Maven aprovados, sem falhas/erros/ignorados. Cucumber: 40 cenários e 150 passos aprovados. Context Mapper DSL 6.12.0: zero erros e zero avisos. O motor Cucumber é um dos testes Maven; não se somam essas contagens como testes independentes.'),p('O teste de persistência inicia dois processos separados sobre o mesmo H2 em arquivo temporário. O teste visual usa contas e comprovantes fictícios. A validação não afirma cobertura exaustiva de todas as combinações das regras.'),p('Pendências para a entrega','TituloCcar'),p('Contribuições conjuntas e uso de IA foram declarados. Falta publicar a versão atual, conferir os testes remotos, gravar o vídeo e entregar separadamente ao professor as interações técnicas preparadas. Conversas e roteiro são materiais privados e não integram o repositório público.'),p('Documentos complementares','TituloCcar'),p('Domínio: docs/dominio.md. Histórias: docs/mapa-historias.md. DDD, camadas e quatro padrões: docs/arquitetura.md. Modelo validado: docs/modelo.cml. Protótipos: docs/prototipos.html. Roteiro por integrante: docs/ROTEIRO_VALIDACAO_POR_INTEGRANTE.md. Evidências: docs/auditoria/gestao-entrega-2026-12-08* e contextmapper-2026-12-08.txt.','PequenoCcar')]
SimpleDocTemplate(str(saida),pagesize=A4,rightMargin=42,leftMargin=42,topMargin=45,bottomMargin=54,title='CompartiCar - Funcionalidades e requisitos',author='CompartiCar - documentação assistida por IA').build(story,onFirstPage=rodape,onLaterPages=rodape)
print(saida)
