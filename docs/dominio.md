# Domínio e linguagem onipresente — 08/12/2026

CompartiCar organiza estudantes com vínculo aprovado que compartilham uma corrida solicitada em aplicativo externo. Cada pessoa informa onde embarca, o grupo combina um destino e o líder organiza as buscas. O sistema estima o percurso, registra quem realmente viajou e divide a despesa. O dinheiro é transferido fora da plataforma e os comprovantes passam por análise administrativa.

## Atores e limites

Estudante planeja, pede vaga, participa, conversa, comprova pagamentos e avalia companheiros. Administrador verifica vínculos, analisa divergências e comprovantes e publica avisos; possui navegação própria e não realiza ações estudantis. Líder é o estudante responsável por um grupo, não é motorista profissional nem uma terceira categoria de conta. Duas contas administrativas permitem identificar cada decisão e afastar administrador envolvido em registro antigo.

O produto é universitário e demonstrativo. Não chama Uber automaticamente, não fornece preço oficial antes da corrida, não valida matrícula diretamente na faculdade, não transfere dinheiro e não rastreia o veículo de outro serviço. Endereços e rotas dependem de serviços públicos externos; a posição mostrada com permissão é a do próprio dispositivo.

## Vocabulário

| Termo | Significado |
|---|---|
| Vínculo | Situação da comprovação acadêmica: pendente, aprovada ou rejeitada. Login não equivale a aprovação. |
| Conta administrativa | Identidade de gestão; aprovar um estudante não transforma esse estudante em administrador. |
| Intenção / trajeto salvo | Planejamento pessoal de origem, destino e disponibilidade; salvar não publica um grupo automaticamente. |
| Grupo | Viagem de até quatro pessoas, incluindo o líder, com solicitações e participantes confirmados. |
| Pedido de vaga | Solicitação ainda não aceita, que não libera o chat nem aprova o plano. |
| Saída fixa | Origem do líder usada como referência de proximidade para os novos grupos. |
| Raio de 3 km | Distância em linha reta entre embarque solicitado e saída fixa; é diferente da distância rodoviária. |
| Parada de embarque | Local onde o carro busca uma pessoa, na ordem combinada. |
| Destino comum | Endereço final compartilhado nos novos grupos. |
| Rota estimada | Percurso e duração consultados no serviço externo; não são trânsito ao vivo nem horário garantido. |
| Plano | Versão dos horários, participantes, ordem de buscas e condições da viagem. |
| Confirmar combinados | Concordar com a mesma versão do plano. Não é iniciar nem finalizar a viagem. |
| Registro da viagem | Versão de realização, presenças e percurso informados após a viagem e confirmados pelos envolvidos. |
| Registro inconclusivo | Não há confirmação/evidência suficiente; não autoriza despesa nem avaliação. |
| Demonstrativo / cobrança | Histórico financeiro único da viagem, vinculado ao registro encerrado. |
| Recibo da corrida | Documento do total pago ao transporte, enviado pelo líder para análise administrativa. |
| Adiantamento | Valor que uma pessoa já pagou ao transporte. No fluxo novo, o líder adianta o total da corrida. |
| Parcela | Parte igual do total atribuída a cada presente, com distribuição exata de centavos. |
| Saldo | Adiantamento menos parcela, mais pagamentos feitos e menos pagamentos recebidos já confirmados. Positivo é crédito; negativo é dívida. |
| Comprovante de repasse | Arquivo de pagamento de uma pessoa a outra, enviado após aprovação da cobrança. Envio não é quitação. |
| Aprovação administrativa | Decisão sobre recibo ou repasse, com conta responsável, horário e justificativa quando recusado. |
| Quitação | Cobrança aprovada, saldos zerados e ausência de análise pendente. |
| Revisão | Nova versão de registro/valor que preserva a versão anterior e os pagamentos confirmados. |
| Mediação e estorno legados | Fluxos conservados nos demonstrativos antigos; não substituem a análise por administrador das cobranças novas. |
| Apresentação pessoal | Curso, turno e sobre mim opcionais que o estudante pode criar, editar e remover em seu perfil. |
| Reputação | Média, quantidade de avaliações válidas e viagens concluídas; não é editável pelo perfil pessoal. |
| Avaliação recebida anônima | Nota e comentário sem autor/grupo/data exibidos ao destinatário. A associação permanece interna; contexto e texto podem permitir inferência em grupos pequenos. |
| Chat | Conversa privada de estudantes ativos, aprovados e confirmados no grupo. Administradores não acessam. |
| Favorito | Endereço privado reutilizado no planejamento, com cópia independente dos dados anteriores. |
| Checklist | Lista privada de preparação; não substitui presença nem bloqueia início da viagem. |
| Aviso | Comunicado administrativo que só aparece aos estudantes quando publicado. |

## Jornada e consistência

Cadastro pendente → aprovação do vínculo → planejar/encontrar grupo → aceitar pedidos → confirmar combinados → iniciar → registrar viagem → confirmar presença/realização → enviar recibo → administrador aprova → enviar repasses → administrador confirma → avaliar companheiros.

A apresentação pessoal, favoritos e checklists têm seus próprios ciclos de criação, edição e exclusão. A operação de gestão está distribuída pelos domínios Contas, Viagens, Despesas e Avisos; um painel não é uma nova funcionalidade independente.

Detalhes de cada uma das nove funções, responsáveis e 45 regras estão em ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md.
