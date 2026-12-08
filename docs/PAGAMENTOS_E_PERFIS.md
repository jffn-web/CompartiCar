# Pagamentos e perfis — 08/12/2026

Atualização cumulativa do CompartiCar, incluindo os ajustes anteriores de vínculo, chat, endereços, rotas automáticas e embarques individuais. A mudança principal deste pacote é o pagamento da corrida com comprovantes analisados por administrador, junto ao perfil de reputação.

## Como funciona agora

1. O líder finaliza a viagem e registra quem realmente foi. Os integrantes confirmam esse registro; divergências continuam no fluxo de análise da viagem.
2. No grupo, o líder escolhe **Informar valor e comprovante da corrida**. Ele informa somente o total pago no Uber e anexa o recibo.
3. O sistema divide igualmente entre os presentes, incluindo o líder. Por exemplo, R$ 60,00 entre três pessoas dá R$ 20,00 para cada uma. O líder adiantou a corrida e tem R$ 40,00 a receber. A divisão usa centavos inteiros, sem perder dinheiro no arredondamento.
4. Um administrador não envolvido abre **Administração → Financeiro para analisar**, confere recibo, total e participantes e aprova ou recusa. Recusa precisa explicar o que corrigir. Só depois da aprovação os pagamentos são liberados.
5. Cada pessoa vê quanto precisa pagar e para quem. Ela faz o repasse fora do site e envia o comprovante. Enquanto o arquivo está em análise, o saldo continua em aberto.
6. O administrador confere o comprovante do repasse. Aprovar reduz a dívida; recusar informa o motivo e permite reenvio. O recebedor não substitui essa aprovação. Quando os saldos zeram e não há análise pendente, a corrida aparece como **Tudo pago**.

Aceita arquivos PDF, PNG e JPEG de até 5 MB. A extensão sozinha não basta: o conteúdo também passa por uma verificação de assinatura. O administrador precisa conferir visualmente o documento e o valor; não há validação automática junto ao Uber, ao banco nem processamento de pagamentos.

## Tela simplificada

A navegação agora chama a seção de **Pagamentos**. O resumo mostra valor positivo e uma mensagem direta: Você precisa pagar, Você tem a receber ou Você está em dia. Cada perfil vê a ação disponível para ele. Histórico de versões e correção de valor ficam recolhidos. O painel administrativo destaca recibos de corrida e comprovantes de repasse pendentes.

O azul, a hierarquia dos títulos, os cartões de valores e os estados vazios foram ajustados. As telas foram conferidas em desktop e em largura de 390 px. Prévia das telas reais em `previas-pagamentos-perfis/` e no protótipo `prototipos.html`, nas seções Pagamentos e Avaliações.

## Reputação e privacidade

Clique no nome do organizador na lista de grupos, no nome de um integrante dentro do grupo ou em **Ver meu perfil** na seção Avaliações. O perfil mostra nome, instituição, iniciais, média, quantidade de avaliações válidas e viagens realizadas com presença confirmada. Não expõe e-mail, matrícula nem documentos.

- **Ainda sem avaliações:** nenhuma nota elegível.
- **Primeiras avaliações:** uma ou duas notas; não receber selo de boa reputação com amostra pequena.
- **Bem avaliado:** pelo menos três avaliações e média de 4,5 ou mais.
- **Boa reputação:** pelo menos três avaliações e média de 4,0 até menos de 4,5.

A avaliação continua permitida somente entre pessoas presentes na mesma viagem realizada e encerrada. A média não usa contas de demonstração sem notas, ausentes ou avaliações que perderam a elegibilidade. Alteração e exclusão recalculam os números.

Na seção **O que disseram sobre você**, a tela recebe somente nota e comentário: sem nome do autor, link do grupo, data ou identificador da viagem. O perfil acessível aos outros usuários mostra apenas o resumo, sem comentários identificáveis. Autor e grupo continuam internos para impedir duplicação, verificar elegibilidade e permitir que o próprio autor edite ou exclua o que escreveu.

Isso oculta a autoria na interface; não é garantia de anonimato absoluto. Em grupos pequenos ou por detalhes do texto, ainda pode ser possível deduzir quem comentou. Não escrever dados pessoais no comentário.

## Histórico e compatibilidade

Este pacote não contém nem substitui a pasta `dados`. O Hibernate adiciona colunas opcionais para os novos campos. Demonstrações financeiras antigas conservam o modo anterior em uma seção recolhida, pois já podem ter votos, pagamentos e estornos. Os endpoints antigos são bloqueados para cobranças que adotaram o novo fluxo.

Para adotar a aprovação por comprovantes em um demonstrativo antigo, o líder envia um recibo e total. Pagamentos já confirmados são mantidos e considerados no novo saldo. Pagamentos antigos pendentes precisam ser resolvidos antes dessa troca. A revisão pode gerar dívida adicional ou devolução; os comprovantes dessas transferências também exigem análise.

Uma correção do valor cria nova versão e exige nova aprovação. Revisão do registro da viagem bloqueia novos pagamentos até atualizar a cobrança. Se já existir comprovante de pagamento em análise para uma versão antiga, o administrador pode recusá-lo com motivo para permitir a correção. Decisões anteriores não são apagadas.

Foi corrigida também a cópia de entidades JPA com associações lazy: antes da leitura dos campos públicos, o repositório remove o proxy Hibernate. Isso evita que uma atualização substitua o identificador por null e provoque erro 500.

## Roteiro para testar com três pessoas

Use janelas com sessões separadas. No banco de demonstração, a senha de todas as contas abaixo é `Demo@12345`.

| Conta | Papel no teste |
|---|---|
| joao@comparticar.local | Líder que organiza a viagem e envia o recibo |
| guilherme@comparticar.local | Passageiro que envia comprovante do repasse |
| gabriel@comparticar.local | Segundo passageiro |
| admin@comparticar.local | Confere valor e comprovantes |
| admin2@comparticar.local | Segundo administrador; analisa se o primeiro participou da viagem |

1. Crie e complete uma viagem com os três estudantes, confirme o plano, inicie e finalize, registrando os três como presentes. Todos precisam confirmar o registro final.
2. Como João, envie total R$ 60,00 e um recibo fictício em PDF. Confira a previsão de R$ 20,00 por pessoa e o aviso de espera. Guilherme ainda não pode comprovar pagamento.
3. Como administrador, abra a fila financeira, veja o PDF e recuse com um motivo. Confira que João vê esse motivo e consegue enviar outro recibo. Aprove o novo envio.
4. Como Guilherme, confira a dívida de R$ 20,00 para João e envie comprovante fictício. O saldo deve continuar aberto. João não pode aprovar esse pagamento.
5. Como administrador, recuse o pagamento com motivo. Guilherme pode reenviar. Aprove o novo comprovante e confira que a dívida dele zera. Faça o mesmo com Gabriel; a corrida deve ficar Tudo pago.
6. Volte a Avaliações e avalie um companheiro. Na conta de quem recebeu, confira que aparece Avaliação anônima, sem autor ou link da viagem. O próprio autor continua vendo quem está avaliando.
7. Abra o perfil do companheiro pelo grupo. Confira média e quantidade. Uma única nota cinco não deve produzir o selo Bem avaliado.
8. Recarregue as páginas e troque de conta. Não deve aparecer Whitelabel, dados financeiros de grupo alheio nem comprovantes de outra pessoa sem autorização.

## Evidências desta versão

- Maven: **32 testes, zero falhas, zero erros e zero ignorados; BUILD SUCCESS**.
- Cucumber: **36 cenários e 137 passos aprovados**, incluindo quatro cenários novos de comprovantes e reputação. Esse motor é um dos testes da contagem Maven, não uma soma de 68 testes independentes.
- `PagamentosEPerfisHttpTest`: cinco testes HTTP com autenticação, CSRF, uploads PDF multipart, JPA, recusa/reenvio, bloqueio dos endpoints antigos, dívida durante análise, decisão repetida, revisão, histórico legado e projeção anônima.
- Navegador: três estudantes e um administrador em sessões separadas; upload de PDF, análise, R$ 60/3, dois repasses e quitação; perfil com três notas e média 4,7; avaliações recebidas sem autores; largura 390 px sem transbordamento; sem erros JavaScript.
- O teste visual usa viagem encerrada e notas fictícias preparadas em banco H2 isolado; não usa seus dados reais. O percurso até o registro encerrado também é coberto pelo teste HTTP de endereços.
- Logs resumidos e relatórios JUnit em `auditoria/pagamentos-perfis-2026-12-08*`. As imagens são evidência de apresentação, não prova de todas as regras possíveis.
- O modelo CML foi atualizado com os campos de análise. Revalidar `docs/modelo.cml` na extensão Context Mapper após instalar; Maven não valida a gramática CML.
- A compilação no ambiente de verificação usou Java 21 com source/target 17 porque os símbolos de `--release 17` não estão disponíveis nele. O projeto e o pom continuam configurados para Java 17. Os ajustes locais de compilação não fazem parte do pacote.

As novas regras substituem votação entre participantes e confirmação pelo recebedor nas novas cobranças. Isso é uma alteração de escopo de produto; a documentação e a apresentação acadêmica devem usar o novo mapa em `MAPA_RN_ATUALIZADAS.md`.
