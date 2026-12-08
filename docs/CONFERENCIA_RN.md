> Registro histórico de uma revisão anterior. Para a situação vigente de 08/12/2026, consulte CONFERENCIA_ENTREGA.md, ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md e rastreabilidade.md.

# Conferência das 38 regras de negócio — CompartiCar

> **Atualização de 06/12/2026:** este arquivo conserva a auditoria anterior às correções, incluindo as reproduções e contagens originais. Os quatro defeitos descritos abaixo receberam correções no código e testes de regressão; consulte [CORRECOES_QUATRO_BUGS.md](CORRECOES_QUATRO_BUGS.md) para o resultado atual e os limites da validação. Os testes Spring/HTTP da nova versão ainda precisam ser executados no ambiente Windows.

Data: 05/12/2026. Documento de referência: **CompartiCar1(6).pdf**, 15 páginas. Versão de código auditada: **CompartiCar_Chat_e_Telas.zip**, o pacote enviado para a cópia de teste.

Os **115 arquivos de `src` do ZIP foram comparados byte a byte** com a cópia de trabalho e não apresentaram divergências. Esta auditoria corresponde ao pacote entregue; não verifica eventuais alterações posteriores feitas no computador do usuário. SHA-256 do ZIP: `2bf161007e7270ff713825406a4cac1b2257f85eacdc39ea52549edd69c74954`.

## Resultado e significado dos estados

- **Localizada**: regra encontrada no código e sem divergência específica identificada nesta inspeção. Não significa certificação de todos os caminhos, da interface ou da concorrência real.
- **Parcial / divergência**: há implementação, mas foi encontrada lacuna, comportamento incorreto ou diferença concreta em relação ao documento.
- **Substituída na interface**: a funcionalidade original do PDF saiu da tela; seu código legado ou uma funcionalidade diferente não comprovam atendimento integral.

Resultado: **31 localizadas**, **4 parciais/divergentes** e **3 substituídas na interface**, totalizando **38 RN**. Não é correto dizer que as 38 estão integralmente atendidas.

As quatro divergências são: sugestão/aceitação com horários diferentes, remarcação de grupo expirado escondida, desativação durante pendência contestada e coordenadas de favoritos removidas da interface (com perda de valores antigos na edição). As três RN substituídas pertencem aos modelos de mensagem. A troca por chat foi uma escolha do produto; precisa aparecer na especificação atualizada.

As RN reiniciam em 1 em cada funcionalidade. Por isso, esta matriz usa prefixos para não confundir, por exemplo, a RN 3 de viagens com a RN 3 de avaliações.

## João, Guilherme e Gabriel — conferência individual

### João — formação e gerenciamento de grupos

PDF: página(s) 1–4.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| J-GRU-RN1 | Dados e intervalo de saída válidos | **Localizada** | Regras.intervalo; Viagens.intencao (16–29). Valida campos, intervalo futuro, desvio não negativo e pontos existentes. | Tentar início passado, início depois do fim e desvio negativo; depois publicar dados válidos. |
| J-GRU-RN2 | Participação permitida somente a estudantes aprovados | **Localizada** | Viagens.intencaoDisponivel, criarGrupo, conferirConflitos, solicitar e aprovarPlano. Conta/vínculo, vaga do responsável, participação única e ocupação até chegada + 15 min são conferidos. | Tentar conta não aprovada, participação duplicada e grupos sobrepostos, inclusive após mudar o plano. |
| J-GRU-RN3 | Formação e ordenação de grupos compatíveis | **Parcial / divergência** | Planejador.calcular e Viagens.sugerir/sugerirNovos existem: origem, janela, permutações, desvio, paradas iguais, 5 min, distâncias direcionais e ordenação. Falha reproduzida: a sugestão calcula um novo horário, mas a aceitação pode conservar o horário anterior incompatível. | João 10h–12h, Guilherme 11h–12h: o grupo é sugerido, mas aceitar falha porque mantém 10h. Ver caso A. |
| J-GRU-RN4 | Confirmação sem excesso de vagas | **Localizada** | Viagens.decidirSolicitacao, recalcular e aprovarPlano; Transacoes.alterar usa trava pessimista global. A regra de capacidade/aprovação está localizada. O caso A mostra divergência entre sugestão e aceitação, não autorização indevida de plano incompatível. | ConcorrenciaTest foi preparado para dois pedidos disputando a última vaga, mas não foi executado com JPA nesta auditoria. Testar também aprovação da versão antiga. |
| J-GRU-RN5 | Alteração, saída e cancelamento antes da viagem | **Localizada** | Viagens.intencao/recalcular/sair/transferir/aceitarResponsabilidade/cancelarGrupo. Alterações incrementam versão, zeram aprovações, recalculam vagas e registram cancelamento. | Editar intenção confirmada; sair; transferir e aceitar na outra conta. Verificar nova aprovação e histórico do cancelamento. |
| J-GRU-RN6 | Conclusão e registro da viagem realizada | **Localizada** | Viagens.iniciar/registrarViagem/confirmarRegistro/expirar. Início pelo responsável; registro versionado; votos de todos do plano, inclusive ausentes; prazo de 48h; não realização e consulta do registro. | Concluir com pessoa ausente e exigir sua resposta. Falta de resposta deve gerar contestação, não aprovação automática. |
| J-GRU-RN7 | Correção de registro encerrado | **Localizada** | Viagens.registrarViagem/efetivar: motivo/evidência na correção, uma proposta aberta, versão anterior preservada e votação dos integrantes originais. Finanças recebem evento; avaliações revalidam a versão vigente na consulta. | Abrir correção, tentar outra simultânea, conferir versão antiga durante a proposta e mudanças somente após confirmação. Avaliações usam revalidação sob demanda, não um observador próprio. |
| J-GRU-RN8 | Análise de contestação ou falta de resposta | **Localizada** | Viagens.abrirAnalise/manifestar/decidirRegistro: 72h, fundamentação, evidência para aprovar, rejeição da correção ou inconclusivo, impedimento de administrador envolvido. | Tentar decidir antes de 72h e com administrador participante. Usar o segundo administrador e verificar decisão visível aos envolvidos. |
| J-GRU-RN9 | Validade do planejamento e expiração | **Parcial / divergência** | Viagens.expirar e alterarPlano permitem expiração e remarcação validada no serviço. EstadoTelaGrupo e grupo.html ocultam toda a gerência do grupo expirado, inclusive a remarcação exigida pelo documento. | Atualizar intenções vencidas e tentar remarcar o mesmo grupo expirado. A interface só oferece planejar outra saída. Ver caso C. |

### João — rateio e acerto de despesas

PDF: página(s) 5–7.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| J-FIN-RN1 | Demonstrativo vinculado a uma viagem encerrada | **Localizada** | Financas.registro/criar: exige registro ENCERRADO e realizado, participante efetivo e inexistência de outro demonstrativo. VersaoRateio identifica o registro de origem. | Tentar criar como visitante, duplicar o demonstrativo ou usar registro inconclusivo/não realizado. |
| J-FIN-RN2 | Despesas e adiantamentos consistentes | **Localizada** | Financas.despesa/corrigirDespesa/revisar: valor positivo, soma exata dos adiantamentos, novos pagadores efetivos, cópia de adiantamentos anteriores e chave de requisição com comparação dos dados. Comprovante é obrigatório. | Reenviar a mesma chave; trocar dados mantendo a chave; informar soma errada; revisar mantendo um pagador histórico retirado da presença. A validação exige comprovante para toda despesa, mais restritiva que apenas o valor da corrida. |
| J-FIN-RN3 | Rateio por trechos e arredondamento exato | **Localizada** | RateioIgualitario, RateioPorTrechos e Centavos implementam centavos exatos e maiores restos em duas etapas. Financas.trechos lê os metros preservados em PercursoRealizado do registro referenciado pela versão financeira. | Testar valores indivisíveis (ex.: R$ 10,01), distâncias diferentes, desembarques intermediários e desempates. Distâncias ficam preservadas pelo vínculo ao registro imutável, não por campos duplicados em VersaoRateio. |
| J-FIN-RN4 | Compensação de saldos e proposta de acertos | **Localizada** | Financas.saldos usa só a versão vigente e acertos CONFIRMADO, sem ESTORNADO. Compensador ordena saldos e IDs e propõe transferências até zerar. | Confirmar acerto, revisar despesas e conferir que o mesmo pagamento não é contado duas vezes. |
| J-FIN-RN5 | Aprovação, contestação e retirada de lançamento | **Localizada** | Financas.submeter/aprovar/invalidar/retirar/pedirMediacao/mediar/expirar/reabrir. Novas aprovações, motivo da contestação, 48h, mediação de 72h e arquivamento sem quitação estão codificados. | Contestar, esperar prazo com relógio de teste, mediar, arquivar sem acordo e reabrir. Administrador não confirma pagamento. |
| J-FIN-RN6 | Confirmação e cancelamento de acerto | **Localizada** | Financas.registrarAcerto/decidirAcerto/validarValor/expirar e mediação do acerto. Confirmação pelo recebedor, saldos revalidados, prazo, cancelamento e estorno bilateral estão codificados. | Tentar confirmar o próprio pagamento, exceder dívida, confirmar após prazo e estornar sem a outra parte. Conferir que pendente não muda saldo. |
| J-FIN-RN7 | Correção com preservação dos pagamentos | **Localizada** | Financas.revisar/registroRevisado/aprovar/atualizarSituacao: revisão única, pagamentos preservados, envolvidos históricos, reaprovação e quitação condicionada. Registro corrigido sinaliza REVISAO_NECESSARIA; a abertura da versão financeira é uma ação separada. | Corrigir presença de alguém que já pagou, abrir revisão, aprovar com envolvidos antigos/novos e verificar restituição. Exercitado no núcleo; validar também o formulário e o banco real. |

### Guilherme — contas e verificação de vínculo

PDF: página(s) 8–9.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| GU-CON-RN1 | Dados obrigatórios e e-mail exclusivo | **Localizada** | Contas.cadastrar/verificarUnicidade: campos obrigatórios, e-mail aparado e em minúsculas, formato básico, duplicidade inclusive desativados e orientação para recuperar/reativar. | Cadastrar e-mail repetido variando maiúsculas e espaços; repetir com a conta anterior desativada. |
| GU-CON-RN2 | Matrícula exclusiva por instituição | **Localizada** | Contas.verificarUnicidade compara instituição + matrícula sem diferenciar maiúsculas, no cadastro e atualização. | Repetir matrícula na mesma instituição e em instituição diferente: só o segundo caso deve ser permitido. |
| GU-CON-RN3 | Análise de comprovação | **Localizada** | Contas.cadastrar/analisar/atualizar, ComprovanteProtegido e Arquivos: novo cadastro pendente, decisão administrativa, rejeição motivada, reenvio e histórico. Download tem autorização. | Enviar PDF, tentar baixar em outra conta comum, rejeitar sem motivo e reenviar após rejeição. As contas de demonstração são criadas aprovadas pelo povoamento; isso não é o fluxo do cadastro normal. |
| GU-CON-RN4 | Alteração de dados acadêmicos | **Localizada** | Contas.atualizar/emViagem revalidam unicidade, bloqueiam alteração com grupo futuro/em andamento e tornam vínculo pendente. Finanças/avaliações antigas não exigem vínculo aprovado novamente. | Alterar matrícula estando em grupo ativo; depois, sem grupo ativo, alterar e conferir nova análise e acesso às obrigações anteriores. |
| GU-CON-RN5 | Desativação sem abandonar pendências | **Parcial / divergência** | Contas.desativar bloqueia participações e vários tipos de pendência, mas ignora registro CONTESTADO ao procurar voto pendente: só considera PENDENTE e EM_ANALISE. Falha reproduzida em fluxo real de serviços. | Uma pessoa contesta o registro enquanto a outra ainda não respondeu. A segunda consegue desativar a conta antes da análise/encerramento. Ver caso B. |

### Guilherme — locais favoritos

PDF: página(s) 10.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| GU-FAV-RN1 | Nome e endereço obrigatórios | **Localizada** | Utilidades.favoritos.validar + CadastroPessoal: nome 1–60 e endereço 1–250 após trim; não há bloqueio de nomes repetidos. | Testar vazio/espaços, limites, nomes repetidos e tentativa de editar favorito alheio. |
| GU-FAV-RN2 | Coordenadas opcionais válidas | **Parcial / divergência** | A validação de latitude/longitude juntas e dos intervalos continua em Utilidades. Contudo, os campos foram removidos da tela por decisão de produto. Na edição, WebController recria o favorito e recebe coordenadas vazias, apagando valores antigos se existirem. | Se o escopo original for mantido, preservar valores antigos e oferecer entrada opcional adequada. Se removido do produto, revisar esta RN no documento; não declarar cobertura integral da interface. |
| GU-FAV-RN3 | Favoritos independentes das viagens | **Localizada** | Favorito guarda ponto opcional, mas Utilidades.pontoFavorito apenas preenche o formulário. A intenção salva IDs de origem/destino próprios, sem referência ao favorito. CadastroPessoal.excluir não bloqueia uso anterior. | Usar favorito numa intenção; editar/excluir o favorito e conferir que a intenção anterior continua igual. |

### Guilherme — checklists pessoais

PDF: página(s) 11.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| GU-LIS-RN1 | Textos obrigatórios | **Localizada** | Utilidades.checklist/item usam Regras.texto com limites 80 e 150 e trim. | Salvar título/descrição vazios ou longos; verificar também edição. |
| GU-LIS-RN2 | Situação dos itens | **Localizada** | ItemChecklist.concluido inicia false; Utilidades.acaoItem alterna o estado e acaoLista(false) reinicia todos. | Concluir, desmarcar e reiniciar uma lista com vários itens. |
| GU-LIS-RN3 | Exclusão completa da lista | **Localizada** | Utilidades.acaoLista(true) remove itens e lista; acaoItem(true) só remove o item escolhido. Lista vazia é permitida. | Excluir um item preservando os outros; excluir a lista e conferir ausência de itens órfãos no banco real. |

### Gabriel — avaliações

PDF: página(s) 12–13.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| GA-AVA-RN1 | Avaliar somente companheiros de viagem realizada | **Localizada** | Utilidades.avaliar/elegivel/companheirosAvaliaveis exigem registro vigente ENCERRADO, realização, presença de autor/avaliado e pessoas diferentes. | Tentar avaliar a si mesmo, um visitante e uma pessoa removida por correção confirmada. |
| GA-AVA-RN2 | Uma avaliação por companheiro em cada viagem | **Localizada** | Utilidades.avaliar procura o mesmo autor + avaliado + grupo e atualiza essa avaliação, em vez de inserir outra. A escrita HTTP passa pela trava transacional. | Enviar nova nota para o mesmo companheiro/viagem e conferir que a quantidade permanece uma. |
| GA-AVA-RN3 | Nota e comentário válidos | **Localizada** | Utilidades.avaliar: nota inteira de 1 a 5; comentário até 500, podendo ser vazio. WebController converte a nota para inteiro. | Testar 0, 6, valor não inteiro, comentário vazio e acima do limite. |
| GA-AVA-RN4 | Alteração e exclusão pelo autor | **Localizada** | Utilidades.avaliar usa o usuário autenticado como autor; atualiza apenas o par/viagem correspondente. excluirAvaliacao exige titularidade. A tela usa campos de associação e o serviço revalida. | Tentar excluir avaliação de outra pessoa e alterar associações por requisição. Uma associação diferente cria outra avaliação elegível; não reatribui a avaliação antiga. |
| GA-AVA-RN5 | Resumo baseado nas avaliações existentes | **Localizada** | WebController calcula quantidade/média das recebidas elegíveis, com uma casa decimal; Utilidades.elegivel consulta a versão confirmada, mantendo inválidas armazenadas. A tela usa “Ainda sem avaliações”, equivalente funcional ao rótulo do PDF. | Incluir/editar/excluir e conferir média. Propor correção ainda pendente não deve mudar a média; confirmar correção de presença deve ocultar a avaliação inelegível sem apagar o registro. |

### Gabriel — modelos pessoais de mensagem do PDF

PDF: página(s) 14.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| GA-MOD-RN1 | Título e conteúdo obrigatórios | **Substituída na interface** | Utilidades.mensagens ainda valida título 1–60 e conteúdo 1–500, e as classes/rotas antigas existem. A interface de cadastro/edição dos modelos foi retirada quando entrou o chat. | Código legado localizado, função original indisponível pela interface. Chat de até 1.000 caracteres não equivale a modelo pessoal com título. |
| GA-MOD-RN2 | Texto simples e literal | **Substituída na interface** | O legado armazena texto literal. A antiga exibição/cópia do modelo não está mais na interface. O chat também trata texto como texto, mas é outra funcionalidade. | Definir formalmente se o escopo passa a ser chat ou se os modelos precisam voltar. Não usar o teste de texto seguro do chat para certificar a função antiga inteira. |
| GA-MOD-RN3 | Cópia independente | **Substituída na interface** | O fluxo de copiar modelo saiu de painel.html. A rotina genérica de cópia em app.js permanece para favoritos; dados antigos de ModeloMensagem continuam no banco. | Cópia independente de modelos e títulos repetidos não podem ser demonstrados pela interface atual. É necessário restaurar o fluxo ou substituir as RN no documento. |

### Gabriel — avisos gerais

PDF: página(s) 15.

| RN | Regra | Situação | Onde está / constatação | Verificação e limite |
|---|---|---|---|---|
| GA-AVI-RN1 | Conteúdo obrigatório | **Localizada** | Utilidades.aviso valida título 1–100 e conteúdo 1–2.000 após trim; exige administrador. | Testar vazio, espaços e texto acima do limite, incluindo edição. |
| GA-AVI-RN2 | Publicação e visibilidade | **Localizada** | Aviso.publicado inicia false; Utilidades.acaoAviso publica/retira; WebController.base só envia avisos publicados ao painel comum. Não há expiração automática. | Criar rascunho, conferir ausência no painel do estudante, publicar e retirar. |
| GA-AVI-RN3 | Correção e exclusão | **Localizada** | Utilidades.aviso/acaoAviso bloqueiam edição e exclusão de publicado; permitem depois de retirar. | Tentar editar/excluir publicado; retirar e repetir; publicar a versão corrigida. |

## Casos reproduzidos nesta auditoria

### A. Grupo sugerido, mas aceitação rejeitada pelo horário

**Regra principal afetada: J-GRU-RN3.** A revalidação da RN4 evita aceitar um plano inválido, mas expõe a divergência do fluxo.

1. Relógio de teste às 09h; João publica intenção 10h–12h e Guilherme 11h–12h, mesma origem/destino.
2. João cria grupo; seu horário inicial fica 10h.
3. `sugerir` inclui esse grupo para Guilherme, pois `plano(..., null)` considera a interseção começando às 11h.
4. João aceita a solicitação de Guilherme.
5. `decidirSolicitacao` manda recalcular com a saída anterior, 10h, porque ela ainda está no futuro.
6. O serviço rejeita com **“Horário fora do intervalo comum.”** A transação de teste desfaz a aceitação, preservando a solicitação.

Evidência: `Viagens.java`, `sugerir` (191–197), `plano` (62–67) e `decidirSolicitacao` (85–89). Correção indicada: alinhar o horário avaliado na sugestão ao fluxo de aceitação/proposta e exigir novamente as aprovações. Não retirar a validação de compatibilidade.

### B. Desativação com confirmação pendente em registro contestado

**Regra afetada: GU-CON-RN5.**

1. Dois estudantes criam/confirmam um grupo, aprovam e iniciam a viagem pelo fluxo de serviços.
2. O responsável registra a realização e depois contesta o registro.
3. O registro fica `CONTESTADO`; o voto da outra pessoa permanece `PENDENTE`.
4. A outra pessoa chama a desativação antes da análise administrativa.
5. **A conta é desativada.** `Contas.desativar` só trata votos pendentes de registros em `PENDENTE` ou `EM_ANALISE`, deixando `CONTESTADO` de fora.

Evidência: `Contas.java`, linhas 51–69, especialmente 55. Correção indicada: tratar as pendências abertas de forma consistente, sem bloquear registros efetivamente inconclusivos ou disputas formalmente arquivadas que o PDF permite deixar no histórico.

### C. Remarcação prevista no serviço, escondida na tela

**Regra afetada: J-GRU-RN9.**

`Viagens.alterarPlano` aceita estado `EXPIRADO`, horário futuro e revalidação. Entretanto, `EstadoTelaGrupo` define `podeGerenciar=false` para esse estado, e `grupo.html` coloca o formulário de novo horário dentro da seção condicionada a essa variável. O usuário só encontra o link para planejar outra saída.

O teste confirmou `podeGerenciar=false` e a inspeção localizou o formulário dentro da seção oculta. Não houve execução do navegador nesta auditoria. Correção indicada: separar permissão de remarcar da permissão de iniciar/cancelar/gerir grupo aberto; atualizar intenções vencidas e pedir novas aprovações.

### D. Favoritos e modelos: divergências de interface

- **GU-FAV-RN2:** o servidor mantém a validação de coordenadas, mas não há entrada desses campos na tela atual. A edição envia vazio e sobrescreve coordenadas anteriormente salvas. A retirada da entrada foi solicitada no redesenho; a conservação dos dados anteriores ainda precisa ser tratada. Coordenadas opcionais não significam obrigar o usuário comum a digitá-las.
- **GA-MOD-RN1 a RN3:** o chat não é um modelo pessoal reutilizável. Não há mais tela para criar/listar/copiar modelos, embora classes e rotas legadas permaneçam. É preciso registrar a substituição na especificação ou manter ambos os fluxos, conforme o escopo que o grupo decidir apresentar.

## O que foi efetivamente executado

- Compilação do núcleo e das reproduções com alvo Java 17.
- **73** verificações do núcleo original, **51** de chat/favoritos/avaliações/conta e **47** dos estados da tela de grupo: **171 verificações passaram novamente**.
- Três reproduções de problemas em `docs/auditoria/ProvasRN.java`: A e B via serviços e repositório em memória; C via modelo de permissões da tela e inspeção do template.
- Comparação exata dos arquivos do pacote com a fonte auditada.

As reproduções documentam o comportamento defeituoso atual; seus resultados não são “testes de conformidade aprovados”. O fato de os 171 testes anteriores passarem mostra que eles não cobriam esses casos. Quantidade de verificações não equivale a quantidade de RN comprovadas.

**Não executados aqui:** aplicação Spring completa, renderização Thymeleaf, uploads/downloads reais, persistência H2 após reinício e concorrência JPA. O ambiente já apresentou bloqueio de resolução de `repo.maven.apache.org`; não se atribui sucesso a testes que não rodaram. `ConcorrenciaTest`, `TelasTest` e `ChatHttpTest` estão preparados no projeto, mas continuam exigindo execução no ambiente completo.

## Observações fora da contagem das 38 RN

- A descrição de avisos promete pesquisa, mas o painel administrativo atual não tem uma busca específica de avisos. As três RN de avisos são sobre conteúdo/publicação/correção e não cobrem esse requisito de navegação.
- Há formulários de voto/manifestação no histórico de viagens que ainda aparecem em estados sem ação disponível. O serviço bloqueia a operação, mas a apresentação pode continuar confusa.
- O chat precisa de especificação própria: quem entra/lê/envia, perda de acesso ao sair, comportamento após cancelamento/expiração/conclusão, limite do texto, retenção e atualização. Os controles de participantes estão implementados, mas não são substitutos automáticos das RN de modelos.
- A análise cobre este PDF funcional, não certifica todos os entregáveis do enunciado da disciplina, protótipos, CML, documentação ou autoria.

## Arquivos principais para localizar as evidências

Todos os caminhos de código abaixo são relativos à raiz do projeto.

- [aplicacao/Viagens.java](../src/main/java/br/edu/cesar/comparticar/aplicacao/Viagens.java)
- [dominio/viagens/Planejador.java](../src/main/java/br/edu/cesar/comparticar/dominio/viagens/Planejador.java)
- [aplicacao/Financas.java](../src/main/java/br/edu/cesar/comparticar/aplicacao/Financas.java)
- [aplicacao/Contas.java](../src/main/java/br/edu/cesar/comparticar/aplicacao/Contas.java)
- [aplicacao/Utilidades.java](../src/main/java/br/edu/cesar/comparticar/aplicacao/Utilidades.java)
- [apresentacao/web/EstadoTelaGrupo.java](../src/main/java/br/edu/cesar/comparticar/apresentacao/web/EstadoTelaGrupo.java)
- [apresentacao/web/WebController.java](../src/main/java/br/edu/cesar/comparticar/apresentacao/web/WebController.java)
- [infraestrutura/Transacoes.java](../src/main/java/br/edu/cesar/comparticar/infraestrutura/Transacoes.java)

Reproduções: [ProvasRN.java](../docs/auditoria/ProvasRN.java).

Esta conferência não altera o código de produção nem substitui o ZIP que foi instalado. As correções identificadas ainda não foram aplicadas.
