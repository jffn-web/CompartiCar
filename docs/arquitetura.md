# Arquitetura, DDD e padrões — 08/12/2026

## Organização e dependências

O CompartiCar é um monólito Java 17. Apresentação web em Spring MVC/Thymeleaf; serviços de aplicação coordenam regras; entidades/algoritmos de domínio não importam Spring ou JPA. A porta Repositorio pertence à aplicação e RepositorioJpa usa EntityManager e adaptadores *Jpa. Configuracao compõe os serviços; Transacoes delimita leitura e escrita.

```mermaid
flowchart TD
  Web["Controllers e Thymeleaf"] --> Aplicacao["Casos de uso"]
  Aplicacao --> Dominio["Entidades e algoritmos"]
  Aplicacao --> Portas["Portas da aplicação"]
  Jpa["Adaptador JPA"] --> Portas
  Mapas["Adaptador de mapas"] --> Portas
  Jpa --> Banco["H2 relacional em arquivo"]
```

Controllers dependem também da fronteira transacional externa. O repositório é compartilhado e os contextos não estão isolados em pacotes de microsserviços. Portanto, a arquitetura aplica inversão de dependências no núcleo, com limites lógicos e acoplamentos externos explicitados. ArquiteturaTest verifica importações; não é uma prova completa de todos os princípios arquiteturais.

## Quatro níveis de DDD

| Nível | Aplicação no projeto | Artefatos verificáveis |
|---|---|---|
| Preliminar | Atores, problema universitário, linguagem onipresente e limites em relação ao transporte/pagamento externos | dominio.md; especificação funcional; histórias |
| Estratégico | Contas, Viagens, Despesas, Reputacao, Apoio e Conversas; relações upstream/downstream do monólito | modelo.cml validado no Context Mapper; visão de contextos |
| Tático | Entidades com identidade, agregados conceituais de grupo/registro/versão financeira/listas, repositório, serviços e conceitos de valor | domínio/entidades, domínio/viagens, domínio/rateio, portas e CML |
| Operacional | Casos de uso transacionais, autenticação, autorização a cada requisição, ORM e cenários executáveis | Configuracao, Transacoes, controllers, *Jpa, testes HTTP/núcleo/Cucumber |

ApresentacaoPessoal é um registro próprio de apresentação do estudante, separado de Conta e Avaliacao. Remover esse registro não altera identidade acadêmica ou reputação. O CML representa a composição conceitual; diversas associações são resolvidas por IDs no código. Dinheiro e IntervaloSaida são conceitos representados por centavos inteiros e campos temporais validados, sem alegar classes Java homônimas inexistentes. Muitas entidades têm estrutura simples com getters/setters e as regras são coordenadas nos serviços.

## Quatro padrões da lista do enunciado

| Padrão | Código e uso real | Como demonstrar |
|---|---|---|
| Strategy | MetodoRateio, RateioIgualitario, RateioPorTrechos; Financas escolhe o método nos registros legados. Cobrancas usa a estratégia igualitária no fluxo novo. | Testes com o mesmo total e ocupações distintas; exatidão dos centavos e diferentes parcelas. O fluxo novo é intencionalmente igualitário. |
| Template Method | CadastroPessoal.salvar/excluir fixa o fluxo de autorização, validação e persistência. Favoritos e Perfis fornecem dono e validações particulares. | Criar/editar apresentação ou favorito, negar edição alheia e validar campos específicos. |
| Observer | ObservadorRegistro; Viagens avisa Financas quando efetiva revisão do registro. | Correção marca a cobrança como REVISAO_NECESSARIA sem apagar pagamentos. Avaliações revalidam elegibilidade na consulta; não são um assinante adicional fictício. |
| Proxy | ConsultaComprovante, ComprovanteDoCadastro e ComprovanteProtegido; consulta administrativa de comprovação usa a interface protegida. | Titular/admin consultam comprovação; outro estudante é recusado. O arquivo físico tem autorização própria em Arquivos. |

Não é preciso contar Iterator/Decorator que não foram adotados. Testes do núcleo e BDD verificam comportamentos associados; a apresentação deve mostrar a finalidade de cada padrão, além do nome.

## Persistência e transações

H2 é um banco relacional, armazenado em dados/comparticar. Entidades *Jpa possuem identificadores/versões, associações e restrições únicas (e-mail, participação estudante/grupo, demonstrativo por viagem, chave de mensagem e apresentação por dono, entre outras). O repositório desembrulha proxies Hibernate antes de copiar campos públicos para evitar perda de identificador em atualizações.

A escrita usa uma trava global de banco para serializar revalidação de vagas e saldos no porte acadêmico. Isso reduz paralelismo e não é proposta de alta escala. Testes HTTP verificam uso via JPA; DurabilidadeTest encerra/reabre processos separados sobre o mesmo H2 em arquivo e confirma a gravação, sem usar dados reais.

Comprovantes ficam em dados/comprovantes, fora das rotas estáticas. Arquivos permite PDF/PNG/JPEG até 5 MB com verificação básica de assinatura, acesso autorizado e descarte do arquivo novo se a transação reverter. A conferência administrativa é humana; não existe validação automática com banco/Uber nem antivírus de documentos.

## Apresentação e papéis

AdminController oferece navegação de gestão separada. WebController mantém casos de estudantes e as ações dos domínios. AcessoCadastro revalida conta/papel e orienta o acesso; serviços de análise também verificam papel e envolvimento. Chat possui verificação própria de estudante confirmado. O fragmento de navegação é compartilhado entre páginas e varia pelo papel. Administrador tem consulta de registro/financeiro, sem formulários de participação estudantil.

Cada área de gestão é parte de uma função: vínculo/conta de Guilherme, viagem/financeiro de João e aviso de Gabriel. Resumo, menu e histórico não são contabilizados como funções separadas.

## Integrações de mapas e limites

Mapas é uma porta de aplicação; MapasPublicos usa provedores externos públicos de busca e rota (Photon/OSRM). Leaflet é servido localmente e exibe o mapa. Rotas dependem da rede e da disponibilidade dos provedores; estimativas não são trânsito em tempo real. Coordenadas exigem confirmação e a ordem das buscas é combinada pelo líder. A localização opcional acompanha somente o próprio dispositivo enquanto a página está aberta. Não há integração autenticada com a frota Uber.

## Verificação

37 testes Maven, 40 cenários Cucumber/150 passos, validação CML com zero erros/avisos e conferência de desktop/celular. Evidências em auditoria/gestao-entrega-2026-12-08* e auditoria/contextmapper-2026-12-08.txt. A cobertura não é exaustiva; publicações no GitHub e interações originais dependem do grupo.
