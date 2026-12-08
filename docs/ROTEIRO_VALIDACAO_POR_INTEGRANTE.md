# Validação do sistema — ordem combinada com o grupo

Revisão de 08/12/2026. Executar nesta ordem. Usar três estudantes aprovados e uma sessão administrativa separada. Senha demo: Demo@12345; contas joao, guilherme, gabriel, admin e admin2 com domínio @comparticar.local. Cadastros novos usam a senha definida pelo próprio testador.

| Ordem | O que testar | Resultado esperado | Responsável funcional |
|---:|---|---|---|
| 1 | Cadastrar conta, recusar vínculo com motivo, corrigir e aprovar. | Pendente acessa somente acompanhamento/cadastro; recusa mostra motivo; após aprovação, recursos liberados. | Guilherme / GU-CON |
| 2 | Repetir e-mail e, separadamente, matrícula na mesma instituição. | Cadastro recusado com mensagem clara; sem nova conta e sem apagar os dados preenchidos. | Guilherme / GU-CON |
| 3 | Entrar nas duas contas administrativas e tentar páginas estudantis. | Menu de gestão; ações estudantis bloqueadas. Estudante também não acessa a gestão. | Guilherme / GU-CON |
| 4 | Criar, editar, usar e excluir favorito. | Preenche origem/destino; uma intenção ou viagem já salva não muda ao editar/excluir o favorito. | Guilherme / GU-FAV |
| 5 | Criar checklist e itens, editar, marcar, reiniciar e excluir. | Alterações persistem após atualizar; dados restritos ao titular. | Guilherme / GU-LIS |
| 6 | Criar grupo com três lugares e pedir entrada nas outras contas. | Líder ocupa uma vaga; pedidos aparecem; embarques além de 3 km da saída fixa são recusados. | João / J-GRU |
| 7 | Aceitar pedidos, organizar paradas e confirmar nas três contas. | Todos precisam confirmar a mesma versão antes de iniciar; mudanças pedem nova confirmação. | João / J-GRU |
| 8 | Conversar entre participantes; tentar acessar como visitante/administrador. | Mensagens aparecem entre sessões; quem não participa não lê nem envia. | Gabriel / GA-CHAT |
| 9 | Iniciar, finalizar e confirmar quem participou. | Início respeita horário e aprovações; registro encerrado libera pagamentos e avaliações. | João / J-GRU |
| 10 | Informar corrida de R$ 60 com três presentes e enviar recibo. | Partes iguais de R$ 20; aguardando aprovação administrativa. | João / J-FIN |
| 11 | Recusar/aprovar recibo e comprovantes de repasse. | Motivo na recusa; envio de arquivo não quita dívida; aprovação atualiza o saldo; dois repasses quitam a corrida. | João / J-FIN |
| 12 | Avaliar, editar e excluir avaliação. | Média/quantidade atualizam; destinatário vê nota/comentário sem autor ou link da viagem. | Gabriel / GA-AVA |
| 13 | Criar, editar e remover apresentação pessoal. | Outro estudante consulta, mas não altera; reputação permanece ao remover apresentação. | Gabriel / GA-PER |
| 14 | Criar, publicar, retirar, editar e excluir aviso. | Somente publicados aparecem aos estudantes; manutenção restrita à gestão. | Gabriel / GA-AVI |
| 15 | Parar e reiniciar o servidor na mesma pasta. | Cadastros, viagens e comprovantes continuam salvos. | Infraestrutura comum |

## Casos adicionais

- Cancelamento, saída, transferência de responsabilidade e remarcação em grupo separado, preservando a viagem principal do vídeo.
- Após criar a viagem do item 6 a partir de um favorito, alterar/excluir esse favorito e conferir que a viagem mantém seus próprios dados. Essa segunda parte do item 4 depende de já existir uma viagem.
- Capacidade cheia, pedido duplicado, e-mail duplicado e matrícula duplicada devem ser tentativas separadas para identificar cada validação.
- Testes de 48/72 horas usam relógio controlado nas verificações automatizadas. Não alterar a data do Windows para a demonstração.
- Se uma verificação falhar, guardar a mensagem exata e o trecho ERROR/Caused by; não apagar dados/ para esconder o problema.

## Registro desta validação

João confirmou sequencialmente o cadastro, a recusa/correção/aprovação, as duplicidades, as contas administrativas, os favoritos, os checklists e os pedidos do grupo. Depois informou que o sistema estava funcionando no computador do grupo. Este registro distingue o relato manual do grupo das execuções automatizadas anexadas em auditoria/. Não representa cobertura exaustiva de todas as combinações das 45 regras.
