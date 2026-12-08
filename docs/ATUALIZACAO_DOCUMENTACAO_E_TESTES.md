> Registro histórico de uma revisão anterior. Para a situação vigente de 08/12/2026, consulte CONFERENCIA_ENTREGA.md, ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md e rastreabilidade.md.

# Atualização de documentação e testes — 06/12/2026

Esta atualização deve ser aplicada sobre a versão **CompartiCar_Chat_e_Telas**. Atualiza documentação, protótipos e testes. O código de produção (`src/main`) permanece igual ao pacote anterior; as falhas funcionais da auditoria não foram corrigidas neste trabalho.

## O que foi entregue

| Requisito | Artefato atualizado | Resultado e limite |
|---|---|---|
| Domínio e linguagem onipresente | `dominio.md` | Inclui conversa privada, mensagem, chave de envio, favorito e checklist |
| Mapa de histórias | `mapa-historias.md` | Chat substitui modelos; critérios para acesso, saída, favoritos, avaliações e comprovante |
| Protótipos de alta fidelidade | `prototipos.html`, `PROTOTIPOS.md` | 12 telas navegáveis, CSS/JS embutidos, azul, simulação explícita de perfis e situação do grupo |
| Context Mapper | `modelo.cml`, `validacao-cml.md` | Seis contextos, incluindo Conversas; referências e correspondência revisadas. Parser oficial ainda não executado |
| BDD | `src/test/resources/features/atualizacao.feature` | 21 casos novos após expandir exemplos; 32 casos no conjunto das quatro features |
| Cucumber | `PassosAtualizacao`, `CenariosAtualizacao`, runner existente | Passos e assertivas preparados. Motor Cucumber não executado por bloqueio de dependências |
| Quatro níveis de DDD | `arquitetura.md` | Explica aplicação ao chat e diferenças entre conceitos CML e representação Java |
| Arquitetura limpa | `arquitetura.md` | Explica dependências e registra acoplamentos existentes nas camadas externas |
| Quatro padrões | `arquitetura.md`, roteiro | Strategy, Template Method, Observer e Proxy relacionados aos fluxos reais |
| Interações com IA | `uso-ia.md`, `interacoes-ia/README.md` | Registro factual atualizado e índice preparado. Conversas originais ainda dependem de exportação pelo titular |

## Verificação efetivamente executada

- Núcleo Java compilado com o compilador do JDK 21, usando `-source 17 -target 17`. Isso não substitui uma compilação integral com JDK 17 e dependências reais.
- `verificacao.Verificacao`: **73 verificações aprovadas**.
- `verificacao.VerificacaoConversas`: **51 verificações aprovadas**.
- `verificacao.VerificacaoAtualizacao`: **21 casos novos aprovados**, usando as mesmas ações/assertivas chamadas pelos novos passos BDD, mas sem executar o motor Cucumber.
- Conferência estática: **32 cenários expandidos**, **75 linhas de passos com definição única**, **12 telas com navegação válida** e **6 contextos CML com referências locais resolvidas**. Reproduzir com `python docs/ferramentas/conferir_artefatos.py`.
- **12 combinações de perfil/situação do grupo** verificadas em DOM simulado por `node docs/ferramentas/verificar_prototipo.cjs`; não é renderização em navegador.
- **105 arquivos Java** analisados sintaticamente, incluindo os novos passos BDD. Isso não verifica resolução de dependências ou integração Spring.
- `src/main` comparado byte a byte com `CompartiCar_Chat_e_Telas.zip`: nenhuma divergência.

A tentativa de `./mvnw -B test` terminou antes dos testes: não foi possível resolver `repo.maven.apache.org` para obter o POM pai do Spring Boot. Não há relatório Cucumber aprovado nesta atualização. Também não há validação pelo parser do Context Mapper nem inspeção visual em navegador completo neste ambiente.

O cenário de texto literal verifica o conteúdo armazenado. Proteção contra execução de HTML no navegador depende também do escape na tela e dos testes HTTP; não é comprovada apenas por esse cenário de núcleo.

## Executar no computador do grupo

Na pasta com `pom.xml`, executar os comandos separadamente, aguardando o retorno de cada um:

1. Apenas a suíte Cucumber:
   ```powershell
   .\mvnw.cmd "-Dtest=CucumberBddTest" test
   ```
   Com dependências resolvidas, o runner deve descobrir os cenários e gerar `target/cucumber.html`.
2. Depois, a suíte completa:
   ```powershell
   .\mvnw.cmd clean test
   ```
3. Conferir o resultado real do terminal e os relatórios em `target/surefire-reports`. Não interpretar apenas a existência de arquivos de teste como sucesso.
4. Validar `docs/modelo.cml` na extensão Context Mapper e registrar os diagnósticos conforme `validacao-cml.md`.
5. Abrir `docs/prototipos.html` para a apresentação das telas. O protótipo não inicia o sistema.

## Pendências preservadas

- Corrigir divergência de horário entre sugestão e aceitação de grupo.
- Exibir a remarcação permitida para grupo expirado.
- Bloquear a desativação durante voto pendente em registro contestado.
- Preservar dados legados de coordenadas ao editar favoritos.
- Confirmar composição da equipe e substituição acadêmica de modelos por chat.
- Executar Maven/Cucumber, validar CML e realizar teste completo com banco e duas contas.
- Anexar as interações originais e publicar os artefatos finais no repositório autorizado.

Nenhum commit ou push foi realizado nesta atualização. O ZIP não contém banco, comprovantes reais ou histórico Git.
