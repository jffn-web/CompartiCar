# Correções de horários, remarcação, conta e favoritos

Data: 06/12/2026. Aplicar sobre CompartiCar_Chat_e_Telas com a atualização CompartiCar_Documentacao_e_Testes já instalada.

Este pacote atualiza a cópia de teste. Não inclui banco, comprovantes, configuração de ambiente, credenciais ou histórico Git. Não modifica os relatórios que você já salvou em docs/auditoria nem o modelo.cml validado no seu computador.

## Mudanças

| Regra | Falha anterior | Comportamento corrigido |
| --- | --- | --- |
| J-GRU-RN3/RN4 | João 10h–12h e Guilherme 11h–12h eram compatíveis na sugestão, mas o aceite insistia em sair às 10h. | O aceite calcula o horário comum pelo mesmo procedimento da sugestão: 11h nesse exemplo. Atualiza chegada e versão do plano e zera as aprovações. Continua recusando falta de vagas, incompatibilidade e conflitos. |
| J-GRU-RN9 | O serviço admitia remarcar, mas o formulário ficava escondido quando o grupo expirava. | O responsável confirmado, ativo e aprovado vê a remarcação. Cada participante atualiza a intenção vencida; o responsável informa um horário futuro compatível. A remarcação revalida o plano e exige novas aprovações. Pedidos de vaga, início e aprovação continuam indisponíveis enquanto expirado. |
| GU-CON-RN5 | Um voto pendente deixava de bloquear a desativação quando outra pessoa contestava o registro. | A verificação inclui PENDENTE, CONTESTADO e EM_ANALISE. A tentativa recusada mantém a conta ativa e não grava uma desativação no histórico. A exceção para registros inconclusivos encerrados permanece. |
| GU-FAV-RN2 | Editar nome/endereço pelo novo formulário sobrescrevia coordenadas antigas com campos vazios. | A ausência dos dois parâmetros mantém as coordenadas existentes. O titular pode editar nome, endereço e ponto associado. Coordenadas continuam opcionais e não reaparecem na tela. A operação verifica autoria antes de copiar ou salvar os dados antigos. |

A preservação de favoritos protege os valores ainda existentes no banco. Ela não recupera coordenadas apagadas em edições anteriores: isso depende de backup. Não foi feita migração nem alteração de esquema.

## Verificação realizada nesta atualização

Compilação dos serviços, domínio e auxiliares de teste em Java, usando compilador do JDK 21 com nível de linguagem e bytecode 17. Isso verifica a compilação nesse ambiente; não substitui executar com o JDK 17 e as dependências Spring do projeto.

| Execução isolada | Resultado |
| --- | --- |
| verificacao.Verificacao | 73 verificações passaram |
| verificacao.VerificacaoConversas | 51 verificações passaram |
| verificacao.VerificacaoAtualizacao | 21 casos passaram |
| verificacao.VerificacaoCorrecoes | 48 verificações novas passaram |
| br.edu.cesar.comparticar.VerificacaoTelaGrupo | 57 verificações passaram; 10 novas |

Total: 250 verificações do núcleo e do cálculo de estados da interface. Os números incluem as verificações antigas; não são 250 testes novos nem execução de navegador.

As regressões novas exercitam o aceite de intervalos diferentes, rejeição por falta de intervalo/vagas, reversão da confirmação rejeitada, remarcação com intenções atualizadas, proteção de autoria, expiração, novas aprovações, início da viagem remarcada, contestação real de registro e conservação de favoritos antigos.

`CorrecoesRegrasTest` incorpora os quatro fluxos ao JUnit. `CorrecoesHttpTest` acrescenta dois testes com autenticação, CSRF, H2 e renderização real: submissão do formulário de favorito sem coordenadas e acesso à remarcação somente pelo responsável. Os scripts verificar-nucleo.ps1 e verificar-nucleo.sh também executam as regressões do núcleo.

**Limite:** `./mvnw -B test` não chegou à compilação Spring nesta máquina. O Maven falhou ao resolver repo.maven.apache.org (Temporary failure in name resolution), impedindo obter o parent Spring Boot 4.2.0. Portanto, os novos testes HTTP/JUnit integrados estão preparados, mas ainda não têm execução bem-sucedida comprovada. Os resultados anteriores de 10 testes Maven e 32 cenários Cucumber, enviados pelo usuário, pertencem à versão anterior a este pacote.

Após aplicar, executar no PowerShell, dentro da pasta com pom.xml:

```powershell
.\mvnw.cmd clean test
```

## Roteiro de teste no navegador

1. **Horários diferentes:** use João no navegador normal e Guilherme em janela anônima. Cadastre a mesma origem e destino, com janelas futuras sobrepostas e inícios diferentes (por exemplo amanhã 10h–12h e amanhã 11h–12h). João cria o grupo; Guilherme pede vaga. João aceita. A saída deve mudar para 11h e os dois precisam aprovar a nova versão.
2. **Grupo expirado:** abra um grupo de teste expirado. Cada confirmado edita sua própria intenção para uma nova janela futura compatível. João, como responsável, abre o grupo e usa “Propor novo horário ou rateio”. Antes de todos atualizarem, uma remarcação incompatível deve ser recusada. Depois, o grupo deve ficar em formação e pedir novas aprovações. Guilherme não deve ver o formulário de remarcação.
3. **Desativação:** conclua uma viagem com duas pessoas e envie o registro. João contesta antes de Guilherme votar. Na conta de Guilherme, tente desativar: deve aparecer a pendência e a conta continuar ativa. Resolva o registro pelo fluxo administrativo antes de tentar novamente.
4. **Favoritos:** edite um favorito antigo que ainda possua coordenadas e salve nome/endereço/ponto pelo formulário atual. Os valores antigos devem continuar no banco. A regressão HTTP faz essa conferência automaticamente; a tela continua sem campos de coordenadas. Favoritos novos podem ser criados sem coordenadas.

O objetivo é conferir cada comportamento, não apenas ver o servidor iniciar.

## Aplicação

Pare o servidor antes de atualizar. Faça um backup da pasta src e dos documentos/scripts que serão substituídos. Extraia o ZIP em uma pasta separada; copie o conteúdo da pasta CompartiCar de dentro dele para a raiz da cópia de teste (a pasta que contém pom.xml), mesclando src e docs. Não apague as pastas antigas antes de copiar. O ZIP é uma atualização parcial, não um projeto completo para rodar separado.

Não copie arquivos para o repositório principal antes de executar os testes e conferir os fluxos. Nenhum commit ou push foi feito por esta atualização.
