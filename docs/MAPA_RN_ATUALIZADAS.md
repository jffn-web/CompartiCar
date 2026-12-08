# Mapa vigente de regras por funcionalidade

Revisão de 08/12/2026 — gerado a partir de especificacao-funcional.json. Total: 45 RN em nove funcionalidades. Descrições completas e justificativas em ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md.

## J-GRU — Formação e gerenciamento de viagens

Responsável: João Falcão Ferraz Neto. Complexidade: Alta.

| Identificação | Regra e explicação |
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

Responsável: João Falcão Ferraz Neto. Complexidade: Alta.

| Identificação | Regra e explicação |
|---|---|
| J-FIN-RN1 | Viagem concluída e cobrança única. Só o líder cria a cobrança, após registro vigente encerrado de uma viagem realizada em que esteve presente. Um demonstrativo por grupo. |
| J-FIN-RN2 | Valor e arquivo comprovados. O líder informa o total positivo pago no Uber e envia arquivo próprio PDF, PNG ou JPEG, até 5 MB. A corrida entra em análise. Reenvio durante a análise é bloqueado; correção ou reenvio após recusa gera nova versão. |
| J-FIN-RN3 | Partes iguais automáticas. Dividir apenas entre os presentes do registro vigente, incluindo o líder. Calcular em centavos inteiros e distribuir eventuais centavos restantes de forma determinística. Sem edição manual da parte individual. |
| J-FIN-RN4 | Aprovação administrativa da corrida. Somente administrador ativo e não envolvido aprova valor e recibo da mesma versão enviada. Recusa exige motivo e permite correção. Sem aprovação, a divisão é uma previsão e nenhum pagamento novo é liberado. Guardar decisão, responsável e horário. |
| J-FIN-RN5 | Comprovante de repasse obrigatório. A pessoa vê a dívida e o destinatário calculados a partir dos saldos, paga fora do site e envia arquivo próprio do valor devido. Um comprovante em análise por pagador nessa cobrança; não permitir valores ou destinatários obsoletos. Enviar arquivo não reduz o saldo. |
| J-FIN-RN6 | Administrador confirma o pagamento. Só administrador ativo e não envolvido pode aprovar ou recusar. Recusa exige motivo. Aprovação revalida saldo e versão e só então efetiva o acerto. Repetir a decisão não quita duas vezes. Líder e recebedor não podem contornar o fluxo pelos endpoints antigos. |
| J-FIN-RN7 | Histórico e revisão. Preservar comprovantes, decisões e pagamentos confirmados. Correções exigem nova análise e recalculam o que falta, inclusive devoluções se houver excesso. Revisão da viagem bloqueia pagamentos até nova cobrança aprovada. Quitação só com versão aprovada, saldos zerados e nenhuma análise pendente. Pendências impedem desativação da conta. |

## GU-CON — Contas, vínculo e acesso administrativo

Responsável: Guilherme Melo. Complexidade: Média.

| Identificação | Regra e explicação |
|---|---|
| GU-CON-RN1 | Cadastro e e-mail exclusivo. Nome, e-mail, senha de 8 a 72 caracteres, instituição e matrícula são obrigatórios. O e-mail deve ser válido e único, desconsiderando espaços nas extremidades e diferenças de maiúsculas. Contas desativadas também reservam seu e-mail. |
| GU-CON-RN2 | Matrícula exclusiva por instituição. Duas contas não podem usar a mesma matrícula na mesma instituição. O mesmo número em instituições diferentes é permitido. |
| GU-CON-RN3 | Análise do comprovante. É obrigatório enviar um arquivo PDF, PNG ou JPEG de até 5 MB OU informar um link HTTP(S) do comprovante de matrícula; não se exigem os dois. Texto livre não substitui documento ou link no cadastro novo. O arquivo tem prioridade quando ambos são enviados. Comprovantes antigos são mantidos ao atualizar a conta sem substituição. O cadastro comum começa com vínculo pendente. O login permite apenas acompanhar a situação, corrigir dados e reenviar comprovante; as funcionalidades são liberadas após aprovação, com bloqueio também de URLs e formulários enviados diretamente. Administrador analisa o comprovante e aprova ou rejeita com motivo. Uma rejeição admite reenvio e mantém o histórico. O comprovante acadêmico é acessível ao titular e aos administradores autorizados. |
| GU-CON-RN4 | Mudança de dados acadêmicos. Trocar instituição ou matrícula exige nova verificação e não pode ocorrer com participação futura ou em andamento. A nova pendência não elimina obrigações financeiras nem o acesso às avaliações de viagens anteriores. |
| GU-CON-RN5 | Desativação e reativação. A pessoa não pode desativar a conta abandonando participações ou obrigações abertas. Disputas formalmente arquivadas e registros inconclusivos seguem as exceções do documento. A reativação exige autenticação e preserva o vínculo ou solicita nova análise quando aplicável. |
| GU-CON-RN6 | Papéis separados. Administradores ativos acessam somente gestão de vínculos, usuários, análises de viagens, comprovantes financeiros, avisos, histórico e o próprio nome administrativo. Não podem planejar, pedir vaga, entrar no chat, avaliar, manter favoritos/checklists ou apresentação estudantil, mesmo por requisição direta. Estudantes não executam ações administrativas. O cadastro público cria somente estudante. |

## GU-FAV — Locais favoritos pessoais

Responsável: Guilherme Melo. Complexidade: Baixa.

| Identificação | Regra e explicação |
|---|---|
| GU-FAV-RN1 | Nome e endereço. Cada favorito pessoal deve ter nome de 1 a 60 caracteres e endereço de 1 a 250, após remover espaços nas extremidades. Nomes repetidos são permitidos. |
| GU-FAV-RN2 | Endereço reutilizável. Qualquer favorito próprio pode preencher origem ou destino. A interface não exige latitude ou longitude; localizar e confirmar no mapa é opcional. Texto escrito, por si só, não comprova coordenadas nem distância pelas ruas. |
| GU-FAV-RN3 | Viagens independentes do favorito. Usar um favorito preenche os dados da nova intenção. Alterar ou excluir esse favorito posteriormente não modifica intenções ou viagens já registradas. |

## GU-LIS — Checklists pessoais antes da saída

Responsável: Guilherme Melo. Complexidade: Baixa.

| Identificação | Regra e explicação |
|---|---|
| GU-LIS-RN1 | Textos preenchidos. A lista tem título de 1 a 80 caracteres; cada item tem descrição de 1 a 150, sem aceitar apenas espaços. |
| GU-LIS-RN2 | Marcação dos itens. Todo item novo começa pendente. Seu dono pode marcar, desmarcar e reiniciar a lista, deixando todos os itens pendentes. |
| GU-LIS-RN3 | Exclusão coerente. Excluir um item mantém os demais. Excluir uma lista remove seus itens; listas vazias são permitidas. |

## GA-AVA — Avaliações e reputação de companheiros

Responsável: Gabriel Tabosa. Complexidade: Média.

| Identificação | Regra e explicação |
|---|---|
| GA-AVA-RN1 | Somente companheiros de viagem realizada. Autor e avaliado devem constar como presentes no registro vigente e encerrado da mesma viagem. Não é permitido avaliar a si mesmo ou pessoas sem essa relação. |
| GA-AVA-RN2 | Uma avaliação por pessoa e viagem. Cada estudante pode avaliar um companheiro uma vez por viagem. Novo envio para a mesma combinação atualiza a avaliação existente. |
| GA-AVA-RN3 | Nota e comentário. A nota é um número inteiro de 1 a 5. O comentário é opcional e aceita até 500 caracteres. |
| GA-AVA-RN4 | Controle pelo autor. Somente o autor pode alterar ou excluir sua avaliação. A identidade do autor e a associação da avaliação existente não podem ser transferidas para outra pessoa ou viagem. |
| GA-AVA-RN5 | Resumo válido. Quantidade e média, com uma casa decimal, usam apenas avaliações elegíveis existentes. Alterar ou excluir atualiza o resumo. Correção confirmada de presença pode tornar uma avaliação inelegível, retirando-a da exibição e da média, mas preservando o histórico. |

## GA-PER — Apresentação pessoal do perfil

Responsável: Gabriel Tabosa. Complexidade: Baixa.

| Identificação | Regra e explicação |
|---|---|
| GA-PER-RN1 | Titularidade e unicidade. Um estudante ativo e aprovado pode criar, editar ou remover somente a própria apresentação. Existe no máximo uma apresentação por conta. Administrador não mantém apresentação estudantil. |
| GA-PER-RN2 | Dados válidos. Curso é opcional, até 100 caracteres; sobre mim é opcional, até 300; turno admite Manhã, Tarde, Noite, Integral ou não informado. Remover espaços externos e exigir ao menos uma informação ao salvar. Tratar o conteúdo como texto, sem executar HTML. |
| GA-PER-RN3 | Visibilidade. Apresentação de estudante ativo e aprovado pode ser consultada por outros estudantes ativos e aprovados. Formulários de edição/exclusão aparecem somente ao titular; o servidor revalida a autorização. E-mail, matrícula e comprovantes não integram essa apresentação. |
| GA-PER-RN4 | Exclusão independente. Remover a apresentação exclui somente o registro de curso/turno/sobre. Não exclui conta, histórico de viagens, avaliações nem modifica a média. O estudante pode criar novamente sua apresentação. |

## GA-AVI — Avisos gerais da plataforma

Responsável: Gabriel Tabosa. Complexidade: Baixa.

| Identificação | Regra e explicação |
|---|---|
| GA-AVI-RN1 | Conteúdo obrigatório. Administradores cadastram aviso com título de 1 a 100 caracteres e conteúdo de 1 a 2.000, sem aceitar apenas espaços. |
| GA-AVI-RN2 | Publicação explícita. O aviso começa como rascunho e só aparece para estudantes depois de publicado. Retirar a publicação volta a ocultá-lo. Não há expiração automática. |
| GA-AVI-RN3 | Correção e exclusão. Antes de editar ou excluir um aviso publicado, o administrador deve retirar sua publicação. Depois de corrigido, pode publicá-lo novamente. |

## GA-CHAT — Chat privado da viagem

Responsável: Gabriel Tabosa. Complexidade: Média — adicional.

| Identificação | Regra e explicação |
|---|---|
| GA-CHAT-RN1 | Acesso restrito a estudantes. Somente estudante ativo, com vínculo aprovado e participação confirmada, lê ou envia mensagens. Visitante, solicitante, quem saiu e administradores não acessam, mesmo se houver participação administrativa antiga. A cada acesso, revalidar papel e situação; preservar o histórico ao revogar o acesso. |
| GA-CHAT-RN2 | Mensagem válida e literal. O conteúdo deve ter de 1 a 1.000 caracteres após remover espaços nas extremidades. Texto vazio é rejeitado. A mensagem é tratada como texto, sem executar HTML ou comandos. |
| GA-CHAT-RN3 | Autoria e histórico. Cada mensagem pertence a um grupo e registra o autor autenticado e a data/hora definidas pelo sistema. As mensagens ficam armazenadas e ordenadas por envio. Sair do grupo não apaga as mensagens já enviadas. |
| GA-CHAT-RN4 | Reenvio sem duplicação. Repetir a mesma tentativa de envio com o mesmo conteúdo não cria outra mensagem. Reutilizar o identificador dessa tentativa com conteúdo diferente é rejeitado. Duas tentativas novas podem conter o mesmo texto. |
| GA-CHAT-RN5 | Envio conforme a situação do grupo. Grupo cancelado ou expirado permite apenas leitura aos participantes ainda autorizados. Grupo em formação ou pronto também bloqueia envio quando passa o limite de saída. O encerramento de uma viagem realizada permite continuar a conversa para tratar de assuntos posteriores, como despesas. |

