#!/usr/bin/env sh
set -eu
mkdir -p target/verificacao
find src/main/java/br/edu/cesar/comparticar/dominio src/main/java/br/edu/cesar/comparticar/aplicacao src/test/java/verificacao -name '*.java' > target/fontes-nucleo.txt
javac -encoding UTF-8 --release 17 -d target/verificacao @target/fontes-nucleo.txt
java -cp target/verificacao verificacao.Verificacao
java -cp target/verificacao verificacao.VerificacaoConversas
java -cp target/verificacao verificacao.VerificacaoAtualizacao
java -cp target/verificacao verificacao.VerificacaoCorrecoes
java -cp target/verificacao verificacao.VerificacaoVinculo
java -cp target/verificacao verificacao.VerificacaoEnderecos
printf '%s\n' 'Núcleo verificado. O motor Cucumber e Spring/JPA não foram executados por este script.'
