# Correção da gravação após reinício — 08/12/2026

## Problema e mudança

O teste DurabilidadeTest passou no ambiente Linux original, mas falhou no Windows após encerrar e reabrir o processo. A chamada Java Process.destroy() pode encerrar normalmente ou de forma imediata, conforme a plataforma. O H2 usa escrita adiada de transações por padrão (500 ms); terminar o processo imediatamente após salvar podia perder os últimos dados.

A investigação reproduziu a perda ao encerrar à força um servidor real com banco temporário. Na repetição com WRITE_DELAY=0, o curso e a apresentação do perfil permaneceram salvos após reiniciar. A aplicação agora inclui essa opção em spring.datasource.url. O custo é realizar a gravação a cada confirmação de transação, adequado ao uso acadêmico local deste projeto.

O teste usa os parâmetros da configuração real da aplicação e troca apenas o caminho do banco por uma pasta temporária. Encerra o processo à força em todas as plataformas e verifica novamente o endereço do perfil, o curso e a apresentação. Assim, a verificação deixa de depender da diferença entre os sinais de encerramento dos sistemas operacionais. As verificações não foram retiradas nem substituídas por esperas.

## Escopo e responsabilidade

Correção técnica de persistência, sem nova funcionalidade de negócio ou mudança da divisão de valores. Protege, entre outros dados, a apresentação pessoal GA-PER atribuída a Gabriel Tabosa para revisão/apresentação. A configuração do banco é infraestrutura compartilhada da equipe; a atribuição no documento não comprova autoria individual.

Não altera o esquema do banco, não apaga dados/ e não reconstrói cadastros existentes. O teste usa outro arquivo isolado. Esta correção protege novas gravações; não recupera conteúdo que já tenha sido perdido antes dela.

## Validação

- Reprodução anterior: após encerramento imediato, curso e apresentação não permaneceram acessíveis.
- Reprodução com WRITE_DELAY=0: os dois campos foram preservados.
- Teste DurabilidadeTest corrigido: aprovado no ambiente local Linux, encerrando realmente o processo à força.
- Suíte completa recompilada após remover os arquivos gerados: 37 testes, zero falhas, zero erros e zero ignorados; BUILD SUCCESS. Evidência em auditoria/correcao-persistencia-2026-12-08.txt.
- A integração no Windows deve ser confirmada executando .\mvnw.cmd clean test. O pacote preserva a configuração Java 17 do projeto; a verificação local usa Java 21 com source/target 17, conforme verificacao.md.

## Referências técnicas

- H2, SET WRITE_DELAY: https://www.h2database.com/html/commands.html#set_write_delay
- Java 17, Process.supportsNormalTermination(): https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Process.html#supportsNormalTermination()

O arquivo de teste é src/test/java/br/edu/cesar/comparticar/DurabilidadeTest.java e a configuração está em src/main/resources/application.properties.
