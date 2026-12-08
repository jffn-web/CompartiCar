$ErrorActionPreference = 'Stop'
$raizProjeto = (Resolve-Path (Join-Path $PSScriptRoot '..\..\..')).Path
$pastaValidador = Join-Path $raizProjeto 'target\validacao-cml'
New-Item -ItemType Directory -Path $pastaValidador -Force | Out-Null
$arquivoClasspath = Join-Path $pastaValidador 'classpath.txt'
& (Join-Path $raizProjeto 'mvnw.cmd') -f (Join-Path $PSScriptRoot 'pom.xml') org.apache.maven.plugins:maven-dependency-plugin:3.9.0:build-classpath "-Dmdep.outputFile=$arquivoClasspath"
if ($LASTEXITCODE -ne 0) { throw 'Não foi possível preparar o Context Mapper.' }
$dependenciasCml = (Get-Content -Raw $arquivoClasspath).Trim()
& java -cp $dependenciasCml (Join-Path $PSScriptRoot 'ValidarCml.java') (Join-Path $raizProjeto 'docs\modelo.cml')
if ($LASTEXITCODE -ne 0) { throw 'O modelo CML apresenta erros.' }
