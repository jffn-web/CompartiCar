> Revisão vigente: [ROTAS_AUTOMATICAS_E_PARADAS.md](ROTAS_AUTOMATICAS_E_PARADAS.md). A duração manual, a publicação sem localização e a descoberta de grupos expirados descritas em versões anteriores foram substituídas. Este arquivo mantém o histórico daquela atualização.

# Planejamento unificado e correção da lista de grupos

Revisão de 07/12/2026 sobre CompartiCar_Enderecos_Embarques_e_Mapas.zip.

## Caminho do usuário

- **Planejar viagem** é o nome de Minhas intenções. Há um formulário, com percurso, disponibilidade e opções do grupo.
- **Salvar trajeto para depois** guarda a intenção. Não cria um grupo e permite deixar a duração em branco.
- **Publicar viagem e criar grupo** cria a intenção e o grupo juntos. Ao retomar uma intenção própria, ela é reutilizada.
- Se o trajeto já integra um grupo ativo, a página oferece salvar alterações e abrir o grupo, sem outro botão para publicar. Alterações continuam sujeitas às regras de horário e nova aprovação.
- **Grupos de viagem** serve para descobrir viagens, pedir vaga e acompanhar grupos. O botão Planejar uma viagem leva à página de planejamento. Foram retirados os dois formulários de criação dessa lista.
- Cartões exibem partida/destino em linhas separadas, horário, vagas, duração e organizador. Endereços longos quebram linha.

## Tempo previsto

A duração total inclui dirigir e os embarques. Por exemplo, sair às 8h com 35 minutos previstos sugere chegada às 8h35. A coluna de resumo atualiza essa previsão conforme os campos são preenchidos. A janela de saída e as confirmações continuam sendo revalidadas no servidor.

A consulta ao mapa, após confirmar os endereços, preenche uma estimativa de direção, sem trânsito ao vivo. O responsável pode ajustar o número para incluir embarques/esperas. Não é preciso informar duração para apenas salvar uma intenção. No grupo, a duração é alterada junto ao plano e exige nova confirmação de todos.

## Erro 500 reproduzido

Ao abrir a lista com uma viagem sem coordenadas, Thymeleaf avaliava `r.lat` em um mapa que não continha a chave. A regressão reproduziu `EL1008E: Property or field lat cannot be found`, no fragmento de cartão, linha 11, coluna 92. Isso podia acontecer ao retornar da tela de despesas.

A correção preenche as chaves opcionais e lê latitude/longitude por `get`. Um grupo sem localização continua visível; proximidade não é inventada. Nenhuma migração ou exclusão de dados é necessária. O recorte de log enviado pelo usuário informa a exceção externa; a causa específica foi reproduzida localmente no caminho informado.

## Validação

- Maven: 23 testes, zero falhas, zero erros, zero ignorados; BUILD SUCCESS.
- Cucumber: 32 cenários e 120 passos aprovados. Os novos testes são JUnit/HTTP, sem inflar a contagem Cucumber.
- Regressões HTTP: Despesas → Grupos → Painel → Planejamento → Grupos com endereço sem mapa; lista de grupo antigo expirado; salvar sem duração; retomar preservando coordenadas; publicar sem duplicar intenção; impedir leitura do trajeto por outra conta; viagem até o rateio aprovado.
- JavaScript: sintaxe conferida. Páginas renderizadas com autenticação e H2 de testes.
- Ambiente local: Java 21 compilando source/target 17 e Mockito como agente de teste; o projeto mantém Java 17 no pom.xml. No Windows, executar `mvnw.cmd clean test`.
- Não foi possível realizar inspeção visual automatizada em um navegador neste ambiente. Conferir a apresentação e a interação com os mapas no navegador do usuário.

## Aplicação

Parar o servidor, fazer backup de src/docs/dados, extrair o ZIP numa pasta de atualização e copiar o conteúdo de CompartiCar sobre a cópia de testes. Executar clean test, iniciar em 8081 e atualizar o navegador com Ctrl+F5. Não apagar dados. Esse pacote requer a atualização de endereços anterior já aplicada.
