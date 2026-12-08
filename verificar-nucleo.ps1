$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path "target/verificacao" | Out-Null
[string[]]$arquivos = Get-ChildItem "src/main/java/br/edu/cesar/comparticar/dominio", "src/main/java/br/edu/cesar/comparticar/aplicacao", "src/test/java/verificacao" -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines((Join-Path $PWD "target/fontes-nucleo.txt"), $arquivos, $utf8)
& javac -encoding UTF-8 --release 17 -d target/verificacao '@target/fontes-nucleo.txt'
if ($LASTEXITCODE -ne 0) { throw "Falha na compilação do núcleo." }
& java -cp target/verificacao verificacao.Verificacao
if ($LASTEXITCODE -ne 0) { throw "Falha na verificação." }

& java -cp target/verificacao verificacao.VerificacaoConversas
if ($LASTEXITCODE -ne 0) { throw "Falha nas verificações de conversa e telas de apoio." }
& java -cp target/verificacao verificacao.VerificacaoAtualizacao
if ($LASTEXITCODE -ne 0) { throw "Falha nos casos novos do núcleo." }
& java -cp target/verificacao verificacao.VerificacaoCorrecoes
if ($LASTEXITCODE -ne 0) { throw "Falha nas regressões dos quatro bugs." }
& java -cp target/verificacao verificacao.VerificacaoVinculo
& java -cp target/verificacao verificacao.VerificacaoEnderecos
if ($LASTEXITCODE -ne 0) { throw "Falha nas permissões do vínculo acadêmico." }
Write-Host "Núcleo verificado. Este comando não executa o motor Cucumber nem Spring/JPA."
