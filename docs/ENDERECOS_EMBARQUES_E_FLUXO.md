> Revisão vigente: [ROTAS_AUTOMATICAS_E_PARADAS.md](ROTAS_AUTOMATICAS_E_PARADAS.md). A duração manual, a publicação sem localização e a descoberta de grupos expirados descritas em versões anteriores foram substituídas. Este arquivo mantém o histórico daquela atualização.

# Endereços, embarques e fluxo da viagem — 07/12/2026

Atualização sobre a versão com aprovação de vínculo. Preserva os dados existentes e as correções anteriores. Aplicar com a aplicação parada e backup de `src`, `docs` e `dados`.

## O que mudou

- O líder cria a viagem em **Planejar viagem**, escrevendo saída, destino comum, janela de saída, capacidade e duração estimada. Sugestões opcionais: CESAR School, UFPE e UNICAP.
- Cada passageiro pede vaga no próprio cartão ou nos detalhes, indicando embarque e disponibilidade. A intenção necessária às regras de horário é criada automaticamente.
- O líder aceita as solicitações, combina a ordem de embarque e informa a duração total. Alterações na ordem, participantes, duração ou horário invalidam as confirmações anteriores.
- **Meus grupos e pedidos** diferencia grupos organizados, participações e pedidos pendentes. Os outros cartões mostram saída, destino, horário, vagas e responsável.
- Favoritos com qualquer endereço podem preencher uma intenção. Não é necessário escolher um dos cinco pontos antigos. As coordenadas e associações antigas são preservadas na edição do formulário.
- **Confirmar os combinados** significa concordar com horário, embarques e rateio. Não inicia nem encerra a viagem.
- **Iniciar** exige líder, duas ou mais pessoas aceitas, confirmação de todos, horário atingido e prazo ainda válido. O botão explica o bloqueio.
- **Finalizar** informa os presentes e destino. Todos confirmam o registro; então aparece **Começar o rateio e lançar despesas**. Despesas continuam condicionadas à viagem realizada e ao registro encerrado.
- Corrigida a leitura dos nomes na tela de despesas, que causava erro 500 ao abrir um demonstrativo com participantes. O fluxo HTTP agora verifica também lançamento e aprovação do rateio.

## Raio de 3 km e mapa

O usuário escolheu proximidade da saída, e não limite de caminho extra. O filtro compara, por Haversine, a distância **em linha reta** entre o ponto da pessoa e a saída do grupo. Grupos sem coordenadas ficam identificados como não classificados, sem fingir que estão próximos.

O campo de desvio antigo só se aplica ao modo legado de trajetos cadastrados e está em uma seção explicativa. Os novos grupos usam embarques individuais, destino comum e rateio igualitário previamente combinado. Não são calculados pesos por distância sem distâncias confiáveis.

A busca de endereço é opcional e só acontece ao clicar. A pessoa escolhe o resultado e pode ajustar o ponto no mapa. Nenhuma coordenada precisa ser digitada. Alterar o texto limpa a localização previamente escolhida. Na edição de uma intenção, mudar apenas o horário preserva o ponto anterior.

O mapa apresenta a ordem definida pelo líder e, após **Ver mapa e calcular quilômetros**, consulta a rota de carro para essa ordem. Mostra os quilômetros restantes de cada embarque até o destino, seguindo as próximas paradas. É uma estimativa estática, sem GPS contínuo, trânsito ao vivo ou otimização automática da ordem. A duração sugerida pode ser aplicada pelo líder; o servidor gera uma nova versão que todos devem confirmar.

Endereços de solicitantes são apresentados ao próprio solicitante e ao líder. O mapa com endereços de participantes confirmados só é renderizado para integrantes confirmados. O endereço de saída e o destino publicados pelo líder constam do cartão da viagem.

## Serviços externos e custo

Não há chave de API, cartão ou API paga do Google. Leaflet renderiza o mapa; OpenStreetMap fornece os tiles; Photon é usado para buscas ocasionais e OSRM para consultas de rota. As requisições são explícitas, com timeout, cache de página e mensagens de falha. A busca envia o endereço ao Photon; a rota envia coordenadas ao OSRM, sem os nomes dos estudantes.

São serviços públicos sem garantia de disponibilidade, adequados aqui a demonstração e buscas ocasionais. Não usar o servidor público do Photon como infraestrutura de grande volume. Para uso contínuo de produção, escolher provedor/instância apropriados. Os endpoints podem ser substituídos definindo `window.COMPARTICAR_MAPAS` antes de `mapas.js`, com `buscaUrl`, `rotaUrl` e `tilesUrl`.

Se o serviço não responder ou faltarem pontos confirmados, é possível continuar com endereço escrito e duração combinada. O botão Google Maps abre um link de direções com os embarques, sem integração paga. Não há distância fictícia de reserva. A distância interna zero nas etapas deste modo representa **não medida**, fica oculta na apresentação e não é usada para rateio por trechos.

## Persistência e compatibilidade

Novas colunas opcionais: `cc_grupo.origem_combinada`, `destino_combinado`, `duracao_estimada_minutos`; `cc_ponto.latitude`, `longitude`; `cc_participacao.ordem_embarque`. Grupos antigos continuam no algoritmo de origens iguais e trechos previamente cadastrados. Novos pontos são criados sem sobrescrever pontos referenciados por viagens antigas. Não é necessário apagar `dados`.

## Roteiro de verificação

1. Rodar `mvnw.cmd clean test` com a aplicação parada.
2. João: Planejar viagem → Publicar viagem e criar grupo. Escrever saída e destino, localizar ambos se quiser mapa. Escolher saída em 5 minutos e limite em 1 hora. Consultar rota ou informar duração; criar.
3. Guilherme, em outra sessão: Grupos → Outras viagens → pedir vaga. Escrever um embarque diferente e horário compatível. Não cadastrar intenção antes.
4. João: Gerenciar meu grupo → aceitar Guilherme. Conferir endereços e organizar ordem. Se usar o mapa, conferir quilômetros e duração e salvar a ordem.
5. João e Guilherme: cada um confirma os combinados na própria conta. Antes do horário o início fica bloqueado com explicação.
6. No horário: João atualiza a situação e inicia. Depois usa Finalizar, marca os presentes e confirma o destino.
7. Cada presente confirma o registro. João abre o rateio, lança R$60 pagos por ele; duas pessoas devem receber parcela de R$30.
8. Testar o filtro de proximidade, favorito sem ponto, solicitação incompatível, mudança de ordem e falta de internet. Um visitante não deve receber os endereços individuais dos participantes.

## Evidência de testes

- `VerificacaoEnderecos`: 34 verificações do fluxo e validações, incluindo embarques diferentes até o rateio real, rollback de pedido incompatível e controle de responsável.
- Regressões do núcleo executadas: 73 + 51 + 21 + 48 + 79 verificações; visibilidade da tela: 57 verificações.
- Total Java sem dependências externas: 363 verificações aprovadas.
- `EnderecosTest` e `EnderecosHttpTest` incluídos. O teste HTTP usa H2 isolado, autenticação real e relógio controlado, e cobre telas, privacidade, início/finalização e abertura do rateio.
- Maven/Spring: **21 testes, zero falhas, zero erros, zero ignorados; BUILD SUCCESS**. O teste novo percorreu login, criação, pedido com outro embarque, aceite, confirmação, início, registro, confirmação dos presentes, abertura das despesas, lançamento de R$60 e aprovação de duas parcelas de R$30. As novas rotas também estão no teste de bloqueio de cadastro pendente.
- Cucumber: **32 cenários e 120 passos aprovados**. Os novos casos de endereço são testes Java/JUnit; não foram contabilizados como novos cenários Cucumber.
- JavaScript passou na verificação de sintaxe. Photon, OSRM e um tile OpenStreetMap responderam HTTP 200; a busca e a rota responderam com CORS permitido para localhost. Serviços públicos podem ficar indisponíveis depois dessa consulta.
- As páginas foram renderizadas pelo Spring e percorridas por HTTP, mas o mapa interativo ainda precisa ser conferido visualmente no navegador do usuário. Não houve verificação visual automatizada.
- O ambiente de verificação usou Java 21 com `source/target=17`, pois não dispõe da biblioteca de símbolos de `--release`. O projeto continua configurado para Java 17; a execução final no Windows é `mvnw.cmd clean test`. Isso é uma limitação do ambiente local de verificação, não uma mudança da versão exigida pelo projeto.

## Referências consultadas em 07/12/2026

- Google Maps URLs, sem chave: https://developers.google.com/maps/documentation/urls/get-started
- OSRM route: https://project-osrm.org/docs/v5.24.0/api/
- Photon, uso ocasional do servidor demo: https://github.com/komoot/photon
- Leaflet 1.9.4: https://leafletjs.com/reference-1.9.4.html
- Política dos tiles: https://operations.osmfoundation.org/policies/tiles/
- CESAR: https://www.cesar.school/infraestrutura-e-localizacao/
- UFPE: https://www.ufpe.br/institucional/a-instituicao
- UNICAP: https://portal.unicap.br/biblioteca/como-chegar

## Revisão de navegação e correção 500 — 07/12/2026

O planejamento foi unificado em `/intencoes`, com o nome Planejar viagem. Salvar trajeto guarda a intenção sem exigir duração ou abrir grupo. Publicar cria o grupo com aquele trajeto; retomar um trajeto existente reutiliza a intenção e preserva a localização. Grupos apresenta os cartões e os pedidos de vaga, sem outro formulário de criação.

O erro 500 reproduzido ao voltar das despesas para Grupos ocorria quando o cartão lia `r.lat` e o mapa de atributos não continha essa chave. O resumo agora inclui os valores opcionais e o template usa `get`, aceitando viagens sem coordenadas. A regressão cobre grupos novos sem mapa e um grupo antigo expirado.

Resultado posterior à revisão: **23 testes Maven, nenhuma falha/erro/ignorado; 32 cenários Cucumber e 120 passos aprovados**. Ver `PLANEJAMENTO_E_CORRECAO_500.md`.
