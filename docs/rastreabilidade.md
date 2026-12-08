# Rastreabilidade vigente — 08/12/2026

A fonte de funcionalidades é especificacao-funcional.json, apresentada em ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md e MAPA_RN_ATUALIZADAS.md. São nove funcionalidades e 45 regras. A conferência do enunciado e as pendências externas estão em CONFERENCIA_ENTREGA.md.

| Função / responsável | Implementação | Verificação executada |
|---|---|---|
| J-GRU / João | Viagens, Enderecos, Planejador, MapasPublicos, grupo.html, painel.html, análise em AdminController | EnderecosHttpTest, EnderecosTest, CorrecoesHttpTest, CorrecoesRegrasTest, AdministracaoHttpTest e núcleo; BDD de viagem |
| J-FIN / João | Cobrancas, Financas, estratégias, Centavos, Compensador, Arquivos, FinanceiroView, despesas.html | PagamentosEPerfisHttpTest e núcleo: PDF multipart, saldo durante análise, aprovações/recusas, revisões e histórico legado; BDD de pagamentos e rateio |
| GU-CON / Guilherme | Contas, AcessoCadastro, Configuracao, ComprovanteProtegido, AdminController | VinculoTest, VinculoHttpTest, AdministracaoHttpTest, núcleo e BDD de gestão |
| GU-FAV / Guilherme | Utilidades, CadastroPessoal, FavoritoJpa, painel | CorrecoesHttpTest, CorrecoesRegrasTest, EnderecosHttpTest e BDD de favoritos |
| GU-LIS / Guilherme | Utilidades, ChecklistJpa, ItemChecklistJpa | Núcleo e BDD de reinício de lista |
| GA-AVA / Gabriel | Utilidades.avaliar/elegivel/perfil/recebidasAnonimas, AvaliacaoJpa | PagamentosEPerfisHttpTest, núcleo, ConversasTest e BDD de elegibilidade/reputação |
| GA-PER / Gabriel | Perfis, CadastroPessoal, ApresentacaoPessoalJpa, perfil.html | AdministracaoHttpTest, DurabilidadeTest e quatro cenários de gestão/perfil |
| GA-AVI / Gabriel | Utilidades.aviso/acaoAviso, AvisoJpa, admin.html | AdministracaoHttpTest: criar/publicar/retirar/editar/excluir; núcleo e BDD de avisos |
| GA-CHAT / Gabriel | Conversas, ChatController, MensagemGrupoJpa, grupo.html, app.js | ConversasTest, ChatHttpTest e BDD de acesso, conteúdo literal, reenvio e estados |

## Artefatos de execução

- 37 testes Maven, sem falhas, erros ou ignorados: auditoria/gestao-entrega-2026-12-08.txt e diretório JUnit correspondente.
- 40 cenários / 150 passos Cucumber: auditoria/gestao-entrega-2026-12-08-cucumber.html.
- Parser e validação semântica CML 6.12.0: auditoria/contextmapper-2026-12-08.txt, com hash do modelo validado.
- Navegador: cadastro de apresentação e consulta por outro estudante, duas contas administrativas, oito páginas de gestão, fluxo financeiro com três estudantes, PDFs de teste e celular de 390 px. Imagens em previas-administracao/ e previas-pagamentos-perfis/.
- O teste de persistência inicia dois processos separados sobre o mesmo banco H2 em arquivo temporário. Não depende somente de H2 em memória nem usa os dados do usuário.

## Limites

A cobertura não é exaustiva por combinação de RN. Mapas externos podem estar indisponíveis; a ordem dos embarques é combinada, não otimizada automaticamente. A posição exibida é a do próprio dispositivo, com permissão; não é GPS compartilhado de um Uber. O dinheiro é transferido fora do site, com conferência humana dos comprovantes. O núcleo usa uma fila global de escrita para o porte acadêmico. Ver limites em arquitetura.md.

Atribuição de responsabilidade não substitui registro de autoria/contribuição. Conversas originais com IA, revisão humana e publicação no GitHub permanecem nas condições descritas em CONFERENCIA_ENTREGA.md.
