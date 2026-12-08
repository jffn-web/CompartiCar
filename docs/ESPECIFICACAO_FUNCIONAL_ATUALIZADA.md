# CompartiCar — funcionalidades e regras atualizadas

Revisão de 08/12/2026. Este é o documento funcional vigente; os relatórios de 05–07/12 são históricos.

O professor autorizou três integrantes, conforme informação de João nesta conversa. O enunciado geral exige funcionalidades completas, com gravação, em uma das combinações: duas altas; uma média e duas baixas; ou quatro baixas. A classificação técnica abaixo mantém os compromissos e explica as mudanças de escopo. A aceitação acadêmica das classificações cabe ao professor.

Responsabilidade funcional indica quem desenvolve, integra, revisa, testa e apresenta a função. Não constitui declaração de autoria individual de código gerado com assistência de IA. Registrar contribuições reais em REGISTRO_CONTRIBUICOES.md.

## Divisão da entrega

| Integrante | Funções que compõem a combinação | Adicional |
|---|---|---|
| João Falcão Ferraz Neto | J-GRU — viagens (alta); J-FIN — pagamentos e acertos (alta) | Mapas e análise administrativa integram as funções, não contam separadamente. |
| Guilherme Melo | GU-CON — contas e vínculos (média); GU-FAV — favoritos (baixa); GU-LIS — checklists (baixa) | Separação dos papéis administrativos integra contas. |
| Gabriel Tabosa | GA-AVA — avaliações (média); GA-PER — apresentação pessoal (baixa); GA-AVI — avisos (baixa) | GA-CHAT — chat privado (média), função adicional que substitui os antigos modelos. |

São nove funcionalidades e 45 regras descritas. Menus, gráficos, resumo, perfil de notas apenas consultivo e histórico não são contados isoladamente. O novo perfil tem apresentação pessoal com CRUD próprio; reputação calculada continua em avaliações. Checklists permanecem; rotinas semanais e contatos de confiança não foram implementados nesta revisão.

## J-GRU — Formação e gerenciamento de viagens

**Responsável:** João Falcão Ferraz Neto. **Complexidade:** Alta.

Publicar e editar trajetos; criar grupos; aceitar ou recusar pedidos; confirmar o plano, iniciar e concluir viagens; registrar presenças, corrigir registros e analisar divergências. Novos grupos usam endereços, embarques individuais, destino comum e estimativa automática de rota.

**Ações de gravação:** Criar, editar/cancelar trajeto, solicitar/aceitar/recusar, aprovar, iniciar, registrar, votar e decidir análises.

**Entidades:** Intencao, Grupo, Participacao, Parada, Ponto, Trecho, RegistroViagem, Presenca, PercursoRealizado, Manifestacao, Voto.

**Consultas relevantes:** Contas/vínculos, intenções e intervalos, participações e vagas, pontos/trechos ou rota, versões do plano/registro e votos/manifestações.

**Por que esta complexidade:** Estados, cálculo e revalidação de horários/rota, vagas simultâneas, versões, correções e reflexos em outros módulos.

**Código:** Viagens.java; Enderecos.java; Planejador.java; MapasPublicos.java; grupo.html; painel.html; AdminController.java.

**Onde demonstrar:** Planejar viagem → Grupos → Meu grupo; Administração → Viagens e análises.

**Verificação:** EnderecosHttpTest, EnderecosTest, CorrecoesRegrasTest, CorrecoesHttpTest, NucleoTest, AdministracaoHttpTest; viagem.feature.

| RN | Regra verificável |
|---|---|
| J-GRU-RN1 | Dados e intervalo válidos. A intenção indica origem, destino e intervalo futuro de saída; o início não pode ser posterior ao fim. O desvio não negativo se aplica ao modo legado. No pedido direto a intenção é criada automaticamente na mesma transação. |
| J-GRU-RN2 | Participação autorizada. Somente estudantes ativos com vínculo aprovado podem participar. O responsável ocupa uma vaga; ninguém pode ter participação duplicada nem viagens incompatíveis, considerando a chegada e a margem de 15 minutos. |
| J-GRU-RN3 | Compatibilidade do grupo. Novos grupos por endereço combinam embarques individuais, destino comum, horários compatíveis, capacidade de duas a quatro pessoas e duração estimada automaticamente pelo serviço de rotas. A ordem é combinada e alterações exigem nova confirmação. Grupos antigos mantêm origem comum, desvios aceitos e trechos cadastrados. O filtro de proximidade mede distância em linha reta até a saída; não se presume uma distância desconhecida. |
| J-GRU-RN4 | Confirmação e aprovação do plano. O responsável aceita ou recusa solicitações. A aceitação revalida vagas, vínculo e compatibilidade. Todos os confirmados devem aprovar a mesma versão de horário, percurso e método de rateio antes do início. |
| J-GRU-RN5 | Mudanças antes da viagem. Solicitações podem ser retiradas e participantes podem sair antes do início. Mudanças relevantes exigem recálculo e novas aprovações. A saída do responsável exige transferência aceita; o cancelamento preserva o histórico. |
| J-GRU-RN6 | Registro da realização. O responsável inicia uma viagem pronta e registra depois o percurso e as presenças reais, ou sua não realização. Todos os integrantes do plano, inclusive os declarados ausentes, têm 48 horas para responder. Falta de resposta não equivale a concordância. |
| J-GRU-RN7 | Correção de registro encerrado. Uma correção exige motivo e evidência, conserva a versão anterior e admite apenas uma proposta aberta. Os envolvidos respondem à proposta em 48 horas; a mudança confirmada deve repercutir nas finanças e na elegibilidade das avaliações. |
| J-GRU-RN8 | Análise de divergências. Contestação ou ausência de resposta pode levar à análise administrativa, com 72 horas para manifestações. A decisão precisa ser fundamentada; silêncio não é prova. Administrador envolvido deve se afastar, permitindo análise pelo outro administrador. |
| J-GRU-RN9 | Expiração e remarcação. Sem início dentro do intervalo permitido, o grupo expira e libera a ocupação. Não pode iniciar expirado. Uma remarcação exige novo horário válido, revalidação das intenções e novas aprovações. |

## J-FIN — Cobrança, comprovantes e acerto da corrida

**Responsável:** João Falcão Ferraz Neto. **Complexidade:** Alta.

Líder envia valor total e recibo. Dividir igualmente entre presentes; administrador aprova corrida e comprovantes de repasse. Rejeições permitem correção, revisões preservam pagamentos e calculam saldos atualizados. Não transferir dinheiro pelo site.

**Ações de gravação:** Criar cobrança, enviar/revisar recibo, aprovar/recusar corrida, enviar comprovante, aprovar/recusar repasse e registrar decisões.

**Entidades:** Demonstrativo, VersaoRateio, Despesa, Adiantamento, Parcela, Acerto, Anexo.

**Consultas relevantes:** Registro vigente e presentes; versões de despesas e parcelas; adiantamentos; comprovantes e pagamentos pendentes/confirmados; saldos e administrador responsável.

**Por que esta complexidade:** Exatidão em centavos, compensação, estados e autorizações, prevenção de duplicidade e preservação de créditos após revisões.

**Código:** Cobrancas.java; Financas.java; dominio/rateio; FinanceiroView.java; despesas.html.

**Onde demonstrar:** Grupo concluído → Pagamentos; Administração → Financeiro.

**Verificação:** PagamentosEPerfisHttpTest, NucleoTest, CorrecoesRegrasTest; pagamentos-perfis.feature, rateio.feature.

| RN | Regra verificável |
|---|---|
| J-FIN-RN1 | Viagem concluída e cobrança única. Só o líder cria a cobrança, após registro vigente encerrado de uma viagem realizada em que esteve presente. Um demonstrativo por grupo. |
| J-FIN-RN2 | Valor e arquivo comprovados. O líder informa o total positivo pago no Uber e envia arquivo próprio PDF, PNG ou JPEG, até 5 MB. A corrida entra em análise. Reenvio durante a análise é bloqueado; correção ou reenvio após recusa gera nova versão. |
| J-FIN-RN3 | Partes iguais automáticas. Dividir apenas entre os presentes do registro vigente, incluindo o líder. Calcular em centavos inteiros e distribuir eventuais centavos restantes de forma determinística. Sem edição manual da parte individual. |
| J-FIN-RN4 | Aprovação administrativa da corrida. Somente administrador ativo e não envolvido aprova valor e recibo da mesma versão enviada. Recusa exige motivo e permite correção. Sem aprovação, a divisão é uma previsão e nenhum pagamento novo é liberado. Guardar decisão, responsável e horário. |
| J-FIN-RN5 | Comprovante de repasse obrigatório. A pessoa vê a dívida e o destinatário calculados a partir dos saldos, paga fora do site e envia arquivo próprio do valor devido. Um comprovante em análise por pagador nessa cobrança; não permitir valores ou destinatários obsoletos. Enviar arquivo não reduz o saldo. |
| J-FIN-RN6 | Administrador confirma o pagamento. Só administrador ativo e não envolvido pode aprovar ou recusar. Recusa exige motivo. Aprovação revalida saldo e versão e só então efetiva o acerto. Repetir a decisão não quita duas vezes. Líder e recebedor não podem contornar o fluxo pelos endpoints antigos. |
| J-FIN-RN7 | Histórico e revisão. Preservar comprovantes, decisões e pagamentos confirmados. Correções exigem nova análise e recalculam o que falta, inclusive devoluções se houver excesso. Revisão da viagem bloqueia pagamentos até nova cobrança aprovada. Quitação só com versão aprovada, saldos zerados e nenhuma análise pendente. Pendências impedem desativação da conta. |

## GU-CON — Contas, vínculo e acesso administrativo

**Responsável:** Guilherme Melo. **Complexidade:** Média.

Cadastrar estudante, atualizar dados e comprovantes, acompanhar e decidir vínculo, desativar/reativar respeitando pendências; separar a atuação administrativa da atuação estudantil.

**Ações de gravação:** Cadastrar, atualizar, aprovar/recusar vínculo, desativar/reativar estudante e atualizar o próprio nome administrativo.

**Entidades:** Conta, Anexo, Historico.

**Consultas relevantes:** Conta por e-mail normalizado, instituição/matrícula, papel e atividade, comprovação vigente, participações/obrigações e histórico.

**Por que esta complexidade:** Unicidades, permissões por papel e situação, acesso a documentos e dependência de obrigações de viagens anteriores.

**Código:** Contas.java; AcessoCadastro.java; Configuracao.java; ComprovanteProtegido.java; AdminController.java; cadastro.html; entrar.html.

**Onde demonstrar:** Cadastro → Minha conta; Administração → Cadastros e vínculos / Usuários / Minha conta.

**Verificação:** VinculoTest, VinculoHttpTest, AdministracaoHttpTest, CorrecoesHttpTest; apoio.feature, atualizacao.feature, gestao-perfil.feature.

| RN | Regra verificável |
|---|---|
| GU-CON-RN1 | Cadastro e e-mail exclusivo. Nome, e-mail, senha de 8 a 72 caracteres, instituição e matrícula são obrigatórios. O e-mail deve ser válido e único, desconsiderando espaços nas extremidades e diferenças de maiúsculas. Contas desativadas também reservam seu e-mail. |
| GU-CON-RN2 | Matrícula exclusiva por instituição. Duas contas não podem usar a mesma matrícula na mesma instituição. O mesmo número em instituições diferentes é permitido. |
| GU-CON-RN3 | Análise do comprovante. É obrigatório enviar um arquivo PDF, PNG ou JPEG de até 5 MB OU informar um link HTTP(S) do comprovante de matrícula; não se exigem os dois. Texto livre não substitui documento ou link no cadastro novo. O arquivo tem prioridade quando ambos são enviados. Comprovantes antigos são mantidos ao atualizar a conta sem substituição. O cadastro comum começa com vínculo pendente. O login permite apenas acompanhar a situação, corrigir dados e reenviar comprovante; as funcionalidades são liberadas após aprovação, com bloqueio também de URLs e formulários enviados diretamente. Administrador analisa o comprovante e aprova ou rejeita com motivo. Uma rejeição admite reenvio e mantém o histórico. O comprovante acadêmico é acessível ao titular e aos administradores autorizados. |
| GU-CON-RN4 | Mudança de dados acadêmicos. Trocar instituição ou matrícula exige nova verificação e não pode ocorrer com participação futura ou em andamento. A nova pendência não elimina obrigações financeiras nem o acesso às avaliações de viagens anteriores. |
| GU-CON-RN5 | Desativação e reativação. A pessoa não pode desativar a conta abandonando participações ou obrigações abertas. Disputas formalmente arquivadas e registros inconclusivos seguem as exceções do documento. A reativação exige autenticação e preserva o vínculo ou solicita nova análise quando aplicável. |
| GU-CON-RN6 | Papéis separados. Administradores ativos acessam somente gestão de vínculos, usuários, análises de viagens, comprovantes financeiros, avisos, histórico e o próprio nome administrativo. Não podem planejar, pedir vaga, entrar no chat, avaliar, manter favoritos/checklists ou apresentação estudantil, mesmo por requisição direta. Estudantes não executam ações administrativas. O cadastro público cria somente estudante. |

## GU-FAV — Locais favoritos pessoais

**Responsável:** Guilherme Melo. **Complexidade:** Baixa.

Criar, pesquisar, editar e excluir endereços privados; reutilizar como origem ou destino do planejamento. Dados antigos são preservados e não se exige digitar coordenadas.

**Ações de gravação:** Cadastrar, editar e excluir favoritos do titular.

**Entidades:** Favorito.

**Consultas relevantes:** Favoritos do titular e, quando associado, ponto existente. Limites de nome/endereço não exigem consulta adicional.

**Por que esta complexidade:** Cadastro individual com validações simples; integração preenche dados e não altera automaticamente viagens anteriores.

**Código:** Utilidades.java; CadastroPessoal.java; FavoritoJpa.java; painel.html; fragmentos/enderecos.html.

**Onde demonstrar:** Meu espaço → Locais favoritos → Usar na viagem.

**Verificação:** CorrecoesHttpTest, CorrecoesRegrasTest, EnderecosHttpTest; atualizacao.feature.

| RN | Regra verificável |
|---|---|
| GU-FAV-RN1 | Nome e endereço. Cada favorito pessoal deve ter nome de 1 a 60 caracteres e endereço de 1 a 250, após remover espaços nas extremidades. Nomes repetidos são permitidos. |
| GU-FAV-RN2 | Endereço reutilizável. Qualquer favorito próprio pode preencher origem ou destino. A interface não exige latitude ou longitude; localizar e confirmar no mapa é opcional. Texto escrito, por si só, não comprova coordenadas nem distância pelas ruas. |
| GU-FAV-RN3 | Viagens independentes do favorito. Usar um favorito preenche os dados da nova intenção. Alterar ou excluir esse favorito posteriormente não modifica intenções ou viagens já registradas. |

## GU-LIS — Checklists pessoais antes da saída

**Responsável:** Guilherme Melo. **Complexidade:** Baixa.

Criar, consultar, editar e excluir listas; adicionar/alterar/remover itens; marcar/desmarcar conclusão e reiniciar para reutilizar.

**Ações de gravação:** CRUD de listas/itens, marcar conclusão e reiniciar.

**Entidades:** Checklist, ItemChecklist.

**Consultas relevantes:** Checklist do titular e seus itens. Limites de textos são locais; exclusão/reinício carregam somente os itens da lista.

**Por que esta complexidade:** Agregado pessoal de lista e itens, validação de texto e transições simples, sem dependência da confirmação da viagem.

**Código:** Utilidades.java; ChecklistJpa.java; ItemChecklistJpa.java; painel.html.

**Onde demonstrar:** Meu espaço → Antes de sair.

**Verificação:** NucleoTest; apoio.feature.

| RN | Regra verificável |
|---|---|
| GU-LIS-RN1 | Textos preenchidos. A lista tem título de 1 a 80 caracteres; cada item tem descrição de 1 a 150, sem aceitar apenas espaços. |
| GU-LIS-RN2 | Marcação dos itens. Todo item novo começa pendente. Seu dono pode marcar, desmarcar e reiniciar a lista, deixando todos os itens pendentes. |
| GU-LIS-RN3 | Exclusão coerente. Excluir um item mantém os demais. Excluir uma lista remove seus itens; listas vazias são permitidas. |

## GA-AVA — Avaliações e reputação de companheiros

**Responsável:** Gabriel Tabosa. **Complexidade:** Média.

Avaliar somente companheiros presentes em viagem encerrada; editar/excluir opinião própria. Calcular média, quantidade e selo reais. Quem recebe vê nota/comentário sem autor ou referência à viagem.

**Ações de gravação:** Publicar, atualizar e excluir avaliação do próprio autor.

**Entidades:** Avaliacao; leitura de Grupo, RegistroViagem e Presenca.

**Consultas relevantes:** Registro vigente encerrado, presentes, avaliação autor/avaliado/viagem e notas elegíveis para o resumo.

**Por que esta complexidade:** Elegibilidade entre módulos, unicidade autor/avaliado/viagem, revisão de presença e projeção sem autoria.

**Código:** Utilidades.java; AvaliacaoJpa.java; painel.html; perfil.html.

**Onde demonstrar:** Avaliações; perfil acessado pelos nomes no grupo.

**Verificação:** PagamentosEPerfisHttpTest, NucleoTest, ConversasTest; atualizacao.feature, pagamentos-perfis.feature.

| RN | Regra verificável |
|---|---|
| GA-AVA-RN1 | Somente companheiros de viagem realizada. Autor e avaliado devem constar como presentes no registro vigente e encerrado da mesma viagem. Não é permitido avaliar a si mesmo ou pessoas sem essa relação. |
| GA-AVA-RN2 | Uma avaliação por pessoa e viagem. Cada estudante pode avaliar um companheiro uma vez por viagem. Novo envio para a mesma combinação atualiza a avaliação existente. |
| GA-AVA-RN3 | Nota e comentário. A nota é um número inteiro de 1 a 5. O comentário é opcional e aceita até 500 caracteres. |
| GA-AVA-RN4 | Controle pelo autor. Somente o autor pode alterar ou excluir sua avaliação. A identidade do autor e a associação da avaliação existente não podem ser transferidas para outra pessoa ou viagem. |
| GA-AVA-RN5 | Resumo válido. Quantidade e média, com uma casa decimal, usam apenas avaliações elegíveis existentes. Alterar ou excluir atualiza o resumo. Correção confirmada de presença pode tornar uma avaliação inelegível, retirando-a da exibição e da média, mas preservando o histórico. |

## GA-PER — Apresentação pessoal do perfil

**Responsável:** Gabriel Tabosa. **Complexidade:** Baixa.

Criar, consultar, editar e remover apresentação opcional com curso, turno e sobre mim; outros estudantes aprovados podem lê-la. Não alterar notas ou identidade acadêmica por esse formulário.

**Ações de gravação:** Criar, editar e excluir a apresentação, com persistência relacional.

**Entidades:** ApresentacaoPessoal; identidade por Conta.

**Consultas relevantes:** Conta e situação do titular/visitante; apresentação única por dono. Validação de tamanho/turno é local.

**Por que esta complexidade:** CRUD de registro único por titular, limites simples e separação dos dados acadêmicos e da reputação calculada.

**Código:** Perfis.java; ApresentacaoPessoalJpa.java; WebController.java; perfil.html.

**Onde demonstrar:** Clique no seu nome → Completar meu perfil / Editar minha apresentação.

**Verificação:** AdministracaoHttpTest, DurabilidadeTest; gestao-perfil.feature.

| RN | Regra verificável |
|---|---|
| GA-PER-RN1 | Titularidade e unicidade. Um estudante ativo e aprovado pode criar, editar ou remover somente a própria apresentação. Existe no máximo uma apresentação por conta. Administrador não mantém apresentação estudantil. |
| GA-PER-RN2 | Dados válidos. Curso é opcional, até 100 caracteres; sobre mim é opcional, até 300; turno admite Manhã, Tarde, Noite, Integral ou não informado. Remover espaços externos e exigir ao menos uma informação ao salvar. Tratar o conteúdo como texto, sem executar HTML. |
| GA-PER-RN3 | Visibilidade. Apresentação de estudante ativo e aprovado pode ser consultada por outros estudantes ativos e aprovados. Formulários de edição/exclusão aparecem somente ao titular; o servidor revalida a autorização. E-mail, matrícula e comprovantes não integram essa apresentação. |
| GA-PER-RN4 | Exclusão independente. Remover a apresentação exclui somente o registro de curso/turno/sobre. Não exclui conta, histórico de viagens, avaliações nem modifica a média. O estudante pode criar novamente sua apresentação. |

## GA-AVI — Avisos gerais da plataforma

**Responsável:** Gabriel Tabosa. **Complexidade:** Baixa.

Administrador cria rascunho, consulta/pesquisa, edita, publica, retira de publicação e exclui aviso. Estudantes veem apenas avisos publicados.

**Ações de gravação:** Criar, editar rascunho, publicar, retirar e excluir.

**Entidades:** Aviso, Historico.

**Consultas relevantes:** Aviso identificado e estado de publicação; papel do administrador. Conteúdo e limites são locais.

**Por que esta complexidade:** Cadastro com dois estados e validações locais de texto/publicação.

**Código:** Utilidades.java; AvisoJpa.java; AdminController.java; admin.html; painel.html.

**Onde demonstrar:** Administração → Avisos; publicados aparecem na Visão geral do estudante.

**Verificação:** AdministracaoHttpTest, NucleoTest; apoio.feature.

| RN | Regra verificável |
|---|---|
| GA-AVI-RN1 | Conteúdo obrigatório. Administradores cadastram aviso com título de 1 a 100 caracteres e conteúdo de 1 a 2.000, sem aceitar apenas espaços. |
| GA-AVI-RN2 | Publicação explícita. O aviso começa como rascunho e só aparece para estudantes depois de publicado. Retirar a publicação volta a ocultá-lo. Não há expiração automática. |
| GA-AVI-RN3 | Correção e exclusão. Antes de editar ou excluir um aviso publicado, o administrador deve retirar sua publicação. Depois de corrigido, pode publicá-lo novamente. |

## GA-CHAT — Chat privado da viagem

**Responsável:** Gabriel Tabosa. **Complexidade:** Média — adicional.

Enviar e consultar mensagens do grupo em sessões distintas, com autorização a cada acesso, conteúdo literal, histórico e prevenção de reenvio duplicado. Substitui os antigos modelos de mensagem na interface.

**Ações de gravação:** Enviar mensagens novas e persistir histórico com autor/horário definidos pelo servidor.

**Entidades:** MensagemGrupo; leitura de Conta, Grupo e Participacao.

**Consultas relevantes:** Conta, papel, vínculo, participação confirmada, estado/prazo do grupo, mensagens por grupo e chave de envio.

**Por que esta complexidade:** Permissões dependentes da participação e do papel, idempotência, sincronização periódica entre sessões e consulta incremental. Não é um cadastro baixo equivalente aos antigos modelos.

**Código:** Conversas.java; ChatController.java; MensagemGrupoJpa.java; grupo.html; app.js.

**Onde demonstrar:** Grupo do estudante confirmado → Chat da viagem.

**Verificação:** ConversasTest, ChatHttpTest; atualizacao.feature.

| RN | Regra verificável |
|---|---|
| GA-CHAT-RN1 | Acesso restrito a estudantes. Somente estudante ativo, com vínculo aprovado e participação confirmada, lê ou envia mensagens. Visitante, solicitante, quem saiu e administradores não acessam, mesmo se houver participação administrativa antiga. A cada acesso, revalidar papel e situação; preservar o histórico ao revogar o acesso. |
| GA-CHAT-RN2 | Mensagem válida e literal. O conteúdo deve ter de 1 a 1.000 caracteres após remover espaços nas extremidades. Texto vazio é rejeitado. A mensagem é tratada como texto, sem executar HTML ou comandos. |
| GA-CHAT-RN3 | Autoria e histórico. Cada mensagem pertence a um grupo e registra o autor autenticado e a data/hora definidas pelo sistema. As mensagens ficam armazenadas e ordenadas por envio. Sair do grupo não apaga as mensagens já enviadas. |
| GA-CHAT-RN4 | Reenvio sem duplicação. Repetir a mesma tentativa de envio com o mesmo conteúdo não cria outra mensagem. Reutilizar o identificador dessa tentativa com conteúdo diferente é rejeitado. Duas tentativas novas podem conter o mesmo texto. |
| GA-CHAT-RN5 | Envio conforme a situação do grupo. Grupo cancelado ou expirado permite apenas leitura aos participantes ainda autorizados. Grupo em formação ou pronto também bloqueia envio quando passa o limite de saída. O encerramento de uma viagem realizada permite continuar a conversa para tratar de assuntos posteriores, como despesas. |

## Gestão administrativa e responsabilidade

| Área do administrador | Funcionalidade proprietária | Integrante |
|---|---|---|
| Papéis, cadastros, documentos acadêmicos, usuários e nome administrativo | GU-CON | Guilherme |
| Registros e divergências de viagens | J-GRU | João |
| Recibos das corridas e comprovantes dos repasses | J-FIN | João |
| Rascunhos, publicação e retirada de avisos | GA-AVI | Gabriel |
| Resumo, navegação lateral e histórico | Apoio às funções acima; não contam como novas funções | Integração compartilhada |

As duas contas de administrador acessam o mesmo ambiente de gestão. O papel é revalidado no servidor. Endereços diretos e requisições manuais não liberam ações estudantis. Consultas de gestão são separadas das páginas de participação. Comprovantes continuam restritos às pessoas autorizadas. O chat permanece privado para estudantes participantes confirmados; a administração não ganha leitura geral da conversa.

## Diferenças em relação ao PDF funcional original

- Grupos novos: endereços livres confirmados no mapa, buscas individuais, destino comum e raio de 3 km em linha reta a partir da saída fixa. A ordem é combinada pelo líder; não existe otimização automática dessa ordem. O modo original por pontos/trechos continua para registros anteriores.
- Duração: estimada por serviço externo gratuito e apresentada como estimativa; o usuário não precisa adivinhar minutos. Não é trânsito ao vivo nem acompanhamento de outro veículo.
- Pagamentos novos: partes iguais automáticas, aprovação administrativa do recibo e dos comprovantes dos repasses. O fluxo anterior de votos/mediação/estorno é preservado para dados anteriores e não pode contornar a aprovação nas novas cobranças.
- Modelos pessoais de mensagem foram substituídos por chat (complexidade média). O chat não foi reclassificado artificialmente como baixa. A combinação de Gabriel usa avaliações, apresentação pessoal e avisos; chat é adicional.
- O resumo da reputação não é contado como uma função somente de leitura. Apresentação pessoal é um CRUD independente com registro próprio, exclusão e regras de titularidade.
- A autoria das avaliações não é exibida a quem recebe. Autor/grupo são mantidos internamente para controle. Grupos pequenos e o texto podem permitir inferência; não se promete anonimato absoluto.

As funções e RN substituem os textos antigos correspondentes; o PDF original é preservado como fonte histórica. Esta mudança de escopo deve ser apresentada ao professor com esta documentação.
