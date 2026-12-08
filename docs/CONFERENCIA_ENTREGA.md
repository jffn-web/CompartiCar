# Conferência do enunciado — 08/12/2026

Fonte: `fontes/enunciado-professor.pdf`, sete páginas; especificação original em `fontes/funcionalidades-originais.pdf`. A revisão foi feita sobre o código entregue nesta atualização, não apenas sobre as telas anteriores.

## Resultado por requisito

| Exigência | Página | Situação e evidência |
|---|---:|---|
| Sistema web em Java e banco relacional | 2–3 | Implementado com Java 17, Spring Boot, Thymeleaf, JPA/Hibernate e H2 em arquivo. Testes HTTP, ORM e reinício executados. Angular e Vaadin são sugestões do enunciado; não é necessário trocar Thymeleaf. |
| Funcionalidades completas, não somente leitura | 2 | Nove funções descritas com ações de gravação, responsável, entidades, validações e localização no código. Perfil pessoal inclui criar/editar/excluir apresentação; dashboards, menus e resumos não são contados isoladamente. |
| Combinação de complexidade por integrante | 2 | João: duas altas. Guilherme: contas média + favoritos e checklists baixas. Gabriel: avaliações média + apresentação pessoal e avisos baixas; chat é média adicional. Classificação técnica justificada em ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md, sujeita à avaliação do professor. |
| Cada integrante desenvolver sua parte | 2 | Registro atualizado com a declaração de João: cada integrante trabalhou nas funções atribuídas, em conjunto por chamadas, com apoio de IA. O documento identifica a fonte da declaração e mantém os commits efetivamente realizados, sem fabricar histórico individual. |
| Grupo de quatro a seis pessoas | 3 | Exceção de três autorizada pelo professor, conforme informado por João nesta conversa. Não foi inventado quarto integrante. |
| Todos os artefatos em repositório GitHub público ou acessível a @profsauloaraujo | 3 | Repositório público confirmado pela API do GitHub em 08/12/2026: jffn-web/CompartiCar, branch main. A versão atual ainda precisa ser enviada: leitura disponível, mas o envio deste ambiente falhou por falta de autenticação. Publicar-GitHub.ps1 prepara cópia, testa e envia pelo computador do grupo. Conferir o SHA remoto e Actions após a execução. |
| Descrição do domínio e linguagem onipresente | 4 | Atualizada em dominio.md, com diferença entre vínculo, perfil, reputação, plano, registro, recibo, aprovação e pagamento. |
| Mapa da história do usuário | 4 | Atualizado em mapa-historias.md, com jornada, responsável e critérios observáveis. |
| Protótipos de alta fidelidade | 4 | Prévias da aplicação em banco de teste, com dados fictícios; navegação de demonstração em prototipos.html e imagens de desktop/celular. Não se confundem com backend executável. |
| Modelo em Context Mapper, arquivo CML | 4 | modelo.cml atualizado e validado pelo parser e pelas regras semânticas do Context Mapper DSL 6.12.0: zero erros e zero avisos. SHA-256 e comando reproduzível em auditoria/contextmapper-2026-12-08.txt. |
| Cenários BDD | 4 | Features Gherkin em src/test/resources/features; cobrem viagens, finanças, apoio, comunicação, gestão e perfil. Não se afirma cobertura exaustiva de todas as combinações das 45 RN. |
| Automação BDD com Cucumber | 4 | 40 cenários e 150 passos aprovados. CucumberBddTest executa o motor real e gera target/cucumber.html. |
| Quatro níveis de DDD | 5 | Preliminar, estratégico, tático e operacional explicitados em arquitetura.md e dominio.md, com modelo, código e limites do monólito. |
| Arquitetura limpa | 5 | Núcleo sem importações Spring/JPA/infraestrutura; portas na aplicação e adaptadores externos. ArquiteturaTest passou. Controller ainda depende da fronteira transacional externa; os limites de contexto são lógicos e compartilhados. |
| Pelo menos quatro padrões da lista | 6 | Strategy, Template Method, Observer e Proxy presentes, com exemplos rastreáveis e testes. Não é necessário acrescentar os outros dois padrões só para aumentar a lista. |
| ORM e apresentação web | 6 | Entidades *Jpa, relacionamentos/chaves e conversão para domínio; controllers/Thymeleaf e formulários autenticados com CSRF. |
| Declaração de não uso de IA ou entrega das interações | 7 | Houve uso substancial de IA; não cabe declarar não uso. João informou uso somente desta conversa. Declaração pública em uso-ia.md. A seleção técnica de interações autênticas foi preparada em arquivo separado, com cortes identificados; a entrega ao professor está pendente. Conversas e roteiro de gravação não integram o repositório público. |

## O que esta atualização resolveu

- Separou o ambiente administrativo em oito áreas laterais e bloqueou ações estudantis para administradores no servidor.
- Ligou cada análise de gestão à função e ao integrante responsável, sem contar menus como funções.
- Completou o CRUD da apresentação pessoal de Gabriel, mantendo o chat como função adicional de dificuldade média.
- Atualizou nove funcionalidades e 45 RN, histórias, domínio, CML, protótipos e rastreabilidade.
- Executou 41 testes Maven, incluindo persistência após encerrar e reabrir um processo com H2 em arquivo; 40 cenários Cucumber; validação CML e conferência visual.

## O que falta concluir

1. Publicar esta versão no GitHub pelo script preparado e conferir o commit remoto, o README e os resultados de Actions. O repositório já é público; não é preciso convite para leitura pública.
2. Gravar o vídeo no mesmo computador, com divisão de falas e duração de até 30 minutos, usando o roteiro privado do grupo. Acrescentar o link real ao README e publicar esse ajuste.
3. Baixar o ZIP da main publicada em outra pasta e seguir o README para conferir instalação, banco novo e contas demo. A pasta original com dados de teste deve ser preservada.
4. Entregar o endereço do repositório/vídeo e o arquivo separado das interações técnicas com IA pelo canal e prazo combinados com o professor. Se solicitado, fornecer mais contexto original.

Contribuições e uso de IA foram atualizados conforme a declaração do grupo. Os resultados automatizados são evidência do que foi executado; não equivalem a ausência garantida de bugs nem antecipam a avaliação acadêmica do professor.
