# Verificação vigente — 08/12/2026

Maven: 41 testes aprovados, zero falhas/erros/ignorados. Cucumber: 40 cenários e 150 passos aprovados. O motor Cucumber é um dos testes Maven.

Context Mapper DSL 6.12.0: parser e validação semântica com zero erros e zero avisos; hash do modelo validado na evidência. DurabilidadeTest encerra imediatamente e reinicia dois processos sobre o mesmo banco H2 em arquivo temporário, confirmando que a apresentação permanece salva. A configuração WRITE_DELAY=0 elimina a janela de escrita adiada reproduzida durante a investigação da falha no Windows; detalhes em CORRECAO_PERSISTENCIA.md.

AdministracaoHttpTest verifica duas contas de gestão, menu/URLs, bloqueios de ações estudantis, ciclo de avisos, CRUD/titularidade da apresentação e prazos de análise de viagem. A suíte anterior de vínculo, chat, viagens e pagamentos continua passando.

Navegador: três estudantes e administrador em sessões separadas; recibos, aprovação, partes iguais, dois repasses e quitação; duas contas administrativas e oito páginas, apresentação pessoal visível para colega, celular 390 px sem overflow e sem erros JS. Dados e arquivos do teste são fictícios.

Evidências em auditoria/gestao-entrega-2026-12-08*, auditoria/contextmapper-2026-12-08.txt e previas-administracao/. Não é cobertura exaustiva de todas as combinações das 45 RN. O checklist manual está em ROTEIRO_VALIDACAO_POR_INTEGRANTE.md.

A compilação deste ambiente usou Java 21 com source/target 17 porque seus símbolos de --release 17 não estão instalados. O pom da aplicação permanece configurado para Java 17. O validador Context Mapper é uma ferramenta separada; suas dependências não entram na aplicação web.

Revisão do cadastro: arquivo OU link obrigatório; quatro casos HTTP adicionais (VinculoHttpTest agora tem cinco), incluindo dados obrigatórios, preservação do formulário, aprovação pendente, acesso do administrador ao PDF e manutenção do comprovante atual. Evidências em auditoria/cadastro-arquivo-ou-link-2026-12-08.txt.
