# Rotas automáticas e embarques individuais

Atualização de 07/12/2026 sobre CompartiCar_Planejamento_e_Correcao_500.

## Planejamento

1. Partida e destino: escrever um endereço, reutilizar um favorito ou usar a própria localização. A busca oferece resultados para escolher. Um único resultado pode ser selecionado automaticamente. Confirmar o local ou ajustar no mapa; nunca digitar latitude/longitude.
2. Consultar a rota: o cálculo localiza os endereços ainda não confirmados e consulta o servidor. Se houver ambiguidade, destaca as escolhas; não finge ter encontrado a casa. Quando ambos estão confirmados, a estimativa pode ser calculada automaticamente.
3. Escolher Sair agora ou Agendar e a tolerância para formar o grupo. O servidor controla o horário de Recife. Nenhuma duração manual é pedida.
4. Publicar abre um grupo. Salvar trajeto mantém apenas a intenção e funciona mesmo se o serviço de rotas estiver indisponível.

## Viagem e proximidade

O carro busca cada pessoa em sua parada. Novos grupos usam saída fixa como referência e destino comum; cada embarque deve ficar a até 3 km da saída, em linha reta. O servidor verifica o limite em solicitações e replanejamentos. A localização do destino não é limitada por esse raio. A distância pelas ruas é uma medida separada, fornecida pelo roteador.

Ao aceitar um passageiro, o percurso é recalculado na ordem combinada, com acréscimo de 3 minutos por embarque intermediário. O líder pode organizar a ordem. Mudanças exigem nova confirmação de todos. A ordem não é otimizada automaticamente.

Confirmar o plano não inicia a viagem. O líder inicia quando todos confirmaram e o horário chegou. A tela mostra o roteiro e os quilômetros restantes a partir de cada parada, antes e durante a viagem. Depois de chegar, o líder registra os presentes; os envolvidos confirmam o registro para liberar as despesas.

## Localização e navegação

O botão Mostrar minha posição pede autorização e acompanha apenas a própria localização no mapa, enquanto a página está aberta. O botão Parar localização e a saída da página encerram o acompanhamento. A precisão depende do dispositivo. A posição não é transmitida para colegas e não representa um carro rastreado. O link Ir a pé até meu embarque abre Google Maps em modo de caminhada; o trajeto do grupo é de carro.

## Descoberta e favoritos

A lista de outras viagens apresenta somente grupos abertos com vagas e localização confirmada no modo novo. Expirados de outras pessoas não aparecem. Os grupos anteriores do titular ficam no próprio histórico. Sem viagens disponíveis, há um estado vazio e, quando o titular repetiu o mesmo planejamento, uma sugestão pessoal para refazer o caminho; isso não representa trânsito, demanda ou viagens de outros usuários.

Favoritos oferecem Criar viagem daqui e Viajar para este local. O formulário também permite escolher um favorito para partida e destino. O endereço é preenchido; publicação ainda exige conferir a rota e o horário.

## Integração e falhas

O navegador consulta `/mapas/enderecos` e `/mapas/rota` na mesma origem. O servidor usa Photon e OSRM, com timeout e cache limitado, sem chave/cartão de API Google. As consultas exigem sessão e vínculo aprovado; o POST da rota exige CSRF. Não existe proxy aberto de URLs.

Os serviços são públicos e podem falhar. O sistema informa a falha, preserva o formulário e permite salvar o trajeto. Um grupo novo não é publicado com um tempo inventado ou duração fornecida pelo cliente. Os grupos antigos e seus dados são preservados; a nova política está marcada nos novos grupos para manter a compatibilidade.

Novas colunas opcionais em cc_grupo: rota_automatica, referencia_proximidade e modo_embarque. Não apagar dados.

## Fontes técnicas

- https://project-osrm.org/docs/v5.24.0/api/
- https://github.com/komoot/photon
- https://developers.google.com/maps/documentation/urls/get-started
- https://developer.mozilla.org/en-US/docs/Web/API/Geolocation/watchPosition

O CML foi atualizado e precisa ser salvo/validado novamente no Context Mapper.

## Verificação no navegador

Foi executado um teste com Chrome headless e duas sessões reais da aplicação, usando H2 isolado. A busca Photon e a rota OSRM foram consultadas de verdade. O teste preencheu CESAR School e Praça do Derby, calculou aproximadamente 4 km / 7 minutos, publicou, entrou como Guilherme com embarque na Rua da Guia, solicitou vaga, aceitou, confirmou o plano nas duas contas e iniciou após o horário permitido. A rota com a parada de Guilherme retornou aproximadamente 5,6 km e 11 minutos dirigindo, além do tempo de embarque. São estimativas daquela consulta, não valores fixos do produto.

A localização foi exercitada com permissão e coordenada simulada do dispositivo pelo navegador de teste, não com GPS físico. O link de caminhada foi conferido. O favorito preencheu o destino e os seletores de favoritos ficaram disponíveis. A tela de 390 pixels não apresentou rolagem horizontal (conteúdo de 390 pixels). Nenhum erro JavaScript foi registrado nesse fluxo. Capturas ficam em `previas-rotas-automaticas/`.

Os testes Java usam um provedor de mapas controlado para conferir regras sem depender da rede. Isso é distinto da consulta real realizada no navegador. A compilação local usa Java 21 com source/target 17 porque o ambiente não possui símbolos de --release 17; pom.xml continua exigindo Java 17.

Resultado final: **27 testes Maven, zero falhas/erros/ignorados; BUILD SUCCESS. Cucumber: 32 cenários e 120 passos aprovados.** Evidência em `auditoria/rotas-automaticas-2026-12-07.txt`.
