> Registro histórico de uma revisão anterior. Para a situação vigente de 08/12/2026, consulte CONFERENCIA_ENTREGA.md, ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md e rastreabilidade.md.

# CompartiCar — chat e revisão das telas

Atualização de 05/12/2026 para a cópia de teste. Esta revisão inclui as correções anteriores de colunas JPA, rotas estáticas, visual azul e ações da tela de grupo.

## Mudanças entregues

- Chat dentro do grupo: envio de texto, autor, horário, mensagens persistidas e consulta automática a cada cinco segundos. Exibe até 100 mensagens recentes. Um reenvio da mesma requisição não duplica a mensagem.
- Somente contas ativas com participação CONFIRMADA podem ler e enviar. O responsável já participa. Visitante, solicitação pendente, participante que saiu e administrador que não participa não têm acesso. A verificação acontece em cada requisição, não só na tela.
- Em grupo cancelado ou expirado, participantes confirmados consultam o histórico, mas não enviam. A conversa continua disponível após a viagem encerrada para combinar os acertos. Mensagem não substitui aprovação formal do plano nem confirmação de pagamento.
- Favoritos sem latitude/longitude no formulário. Nome e endereço pessoais, ponto de encontro opcional, copiar endereço e atalhos “Sair daqui” / “Ir para cá”. Os atalhos preenchem um ponto já atendido; não calculam uma rota para qualquer endereço.
- Avaliações mostram companheiros das viagens realizadas com registro encerrado e presença confirmada, avaliação anterior para edição e avaliações recebidas. Não listam todas as contas nem administradores sem viagem conjunta.
- Página inicial menor, com viagens pessoais em formação/em andamento e atalhos ao plano e ao chat. O contador de grupos passa a considerar as participações confirmadas do usuário.
- “Reativar” aparece só na conta desativada. Uma tentativa direta de reativar conta já ativa é rejeitada. Histórico da conta mostra eventos reais, com estado vazio quando ainda não existem eventos.
- Substituir comprovante de vínculo agora grava o novo documento e solicita nova análise, mesmo sem alterar instituição/matrícula. Como na alteração acadêmica, é necessário resolver participações futuras/em andamento antes disso.
- Administração com contadores, vínculos, download dos comprovantes, viagens contestadas, mediações, avisos e histórico. Formulário de decisão de vínculo só aparece quando pendente. A abertura da análise de viagem e as alterações de avisos também geram histórico.
- Checklists mantidos como “Antes de sair”, com explicação e exemplos. Não foram implementadas rotinas semanais.
- Modelos de mensagem saíram da interface. Seus dados antigos foram preservados; o chat usa outra tabela.

## Administração

As duas contas existentes usam o mesmo painel `/admin`, cada uma com seu login:

- `admin@comparticar.local`
- `admin2@comparticar.local`

Na base de demonstração, a senha original de ambas é `Demo@12345`. Esses acessos são para testes. Uma conta não herda a sessão da outra. O painel é acessível pelo menu Administração após login.

Os PDFs enviados ficam vinculados ao cadastro e são baixados pelo botão do respectivo estudante. Não há envio por e-mail. Um administrador que participou de uma disputa não pode julgá-la; o outro deve analisar. O administrador não confirma pagamentos em nome do recebedor nem obtém acesso automático aos chats.

## Roteiro para testar em duas sessões

1. João no navegador normal e Guilherme em janela anônima. Todas as janelas anônimas do mesmo navegador compartilham a sessão entre si; para um terceiro login simultâneo, use outro perfil ou navegador.
2. Crie intenções com a mesma origem e horários futuros compatíveis. Dê margem suficiente para testar, por exemplo uma saída dentro de uma hora e limite mais tarde. Não reutilize o grupo antigo já expirado.
3. João cria o grupo. Guilherme abre o grupo: antes da aceitação não deve aparecer o chat nem o botão para aprovar plano.
4. Guilherme solicita a vaga usando uma intenção própria. Enquanto aguarda, continua sem chat.
5. João aceita. Guilherme atualiza a página; ambos passam a ver o chat. Envie mensagens nas duas sessões e aguarde até cinco segundos para a atualização na outra.
6. Um terceiro estudante e os administradores fora do grupo não podem consultar `/grupos/ID/chat`. Guilherme sai antes da viagem: na próxima consulta, o chat deve bloquear o acesso. O responsável não precisa solicitar uma vaga para si.
7. Salve um favorito ligado a um ponto de encontro. Teste os atalhos de origem e destino. Um favorito sem ponto associado só guarda/copia o endereço, sem oferecer viagem automática.
8. Em conta sem viagem encerrada, Avaliações deve explicar que ainda não há companheiros elegíveis. Após o fluxo de realização/presença confirmado, deve listar somente os companheiros daquela viagem. Publique, edite e exclua a avaliação; confira a recebida na outra conta.
9. Cadastre uma conta de teste com PDF e confira o vínculo pendente e o download em Administração. Aprove/rejeite, confira a justificativa e o histórico na conta. Use arquivos de teste.
10. Teste uma conta sem pendências: desative, observe o botão de reativação, reative e confira os eventos. Contas antigas de demonstração não recebem histórico retroativo inventado.

## Validação realizada e limites

Passaram 171 verificações locais: 73 do núcleo existente, 47 dos estados da tela de grupo e 51 de chat, favoritos, avaliações e conta. O núcleo foi compilado para o alvo Java 17 usando o compilador disponível. A sintaxe Java de 102 arquivos, a sintaxe do JavaScript, a leitura dos templates e `git diff --check` também foram verificadas.

Há testes de integração HTTP/JPA preparados em `ChatHttpTest`, `TelasTest` e nos testes existentes. **Não foram executados com sucesso neste ambiente**: o Maven não resolve `repo.maven.apache.org` para baixar o parent Spring Boot. A aplicação completa, a atualização do banco H2 existente, a renderização Thymeleaf, o download real do PDF e o comportamento no navegador precisam ser conferidos na cópia local. Não há alegação de teste visual ou de funcionamento de ponta a ponta concluído.

O banco recebe uma tabela de mensagens e um campo opcional de ponto em favoritos pelo `ddl-auto=update` existente. Não exclua a pasta `dados`. Antes de aplicar, pare a aplicação e faça cópia de `src` e `dados`, incluindo seus comprovantes. Não restaure somente o código após alterar o banco sem considerar a cópia correspondente dos dados.

O chat usa consultas periódicas, não WebSocket, e busca mensagens pelo repositório genérico atual. É adequado ao teste acadêmico com poucos grupos, não foi submetido a teste de carga. Esta atualização não adiciona GPS, mapas, pagamentos nem rotas de rua calculadas.

A substituição da função do PDF por chat está descrita em `RELATORIO_RESPONSABILIDADES.md`; a classificação proposta é técnica, não aprovação do professor.
