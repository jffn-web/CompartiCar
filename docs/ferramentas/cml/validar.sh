#!/usr/bin/env sh
set -eu
pasta_script=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
raiz_projeto=$(CDPATH= cd -- "$pasta_script/../../.." && pwd)
mkdir -p "$raiz_projeto/target/validacao-cml"
arquivo_classpath="$raiz_projeto/target/validacao-cml/classpath.txt"
sh "$raiz_projeto/mvnw" -f "$pasta_script/pom.xml" org.apache.maven.plugins:maven-dependency-plugin:3.9.0:build-classpath "-Dmdep.outputFile=$arquivo_classpath"
java -cp "$(cat "$arquivo_classpath")" "$pasta_script/ValidarCml.java" "$raiz_projeto/docs/modelo.cml"
