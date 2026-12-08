#Requires -Version 5.1
[CmdletBinding()]
param([switch]$SomentePreparar)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

function Executar-Git {
    param([string[]]$Argumentos)
    & git @Argumentos
    if ($LASTEXITCODE -ne 0) { throw "O Git falhou. A copia local foi preservada; confira a mensagem acima." }
}

if (-not (Get-Command git -ErrorAction SilentlyContinue)) { throw 'Instale o Git antes de publicar.' }
if (-not (Get-Command java -ErrorAction SilentlyContinue) -or -not (Get-Command javac -ErrorAction SilentlyContinue)) {
    throw 'Configure o JDK 17 e reabra o PowerShell antes de publicar.'
}

$origemProjeto = $PSScriptRoot
if (-not (Test-Path -LiteralPath (Join-Path $origemProjeto 'pom.xml'))) { throw 'Execute o script na pasta do projeto.' }
$urlRepositorio = 'https://github.com/jffn-web/CompartiCar.git'
$pastaPublicacao = Join-Path (Split-Path -Parent $origemProjeto) ('CompartiCar_Publicacao_' + (Get-Date -Format 'yyyyMMdd_HHmmss') + '_' + [guid]::NewGuid().ToString('N').Substring(0,6))

Write-Host 'Criando uma copia de publicacao a partir da main existente. O projeto de origem e dados/ serao preservados.'
Executar-Git -Argumentos @('clone','--branch','main','--single-branch',$urlRepositorio,$pastaPublicacao)
$baseConferida = '84e22d283755c1b3724c51e20d4e3b811b73e167'
$baseAtual = (& git -C $pastaPublicacao rev-parse HEAD)
if ($LASTEXITCODE -ne 0 -or $baseAtual.Trim() -ne $baseConferida) {
    throw "A main remota mudou desde a preparacao deste pacote. Confira a copia $pastaPublicacao antes de integrar; o projeto original permanece preservado."
}

$entradasProjeto = @('src','docs','.mvn','.github','.gitignore','.gitattributes','pom.xml','mvnw','mvnw.cmd','README.md','verificar-nucleo.ps1','verificar-nucleo.sh','Publicar-GitHub.ps1')
function Copiar-ArquivoPublico {
    param([string]$Origem, [string]$Destino, [string]$Relativo)
    $rel = $Relativo.Replace('\','/')
    if ($rel -eq 'docs/apresentacao.md' -or $rel -match '(^|/)(material-privado|dados|target|__pycache__)(/|$)') { return }
    if ($rel.StartsWith('docs/interacoes-ia/') -and $rel -ne 'docs/interacoes-ia/README.md') { return }
    if (Test-Path -LiteralPath $Origem -PathType Container) {
        # ESPELHO_PUBLICACAO: limpa somente diretorios do clone novo.
        if ($rel -notmatch '/' -and (Test-Path -LiteralPath $Destino)) {
            Remove-Item -LiteralPath $Destino -Recurse -Force
        }
        New-Item -ItemType Directory -Path $Destino -Force | Out-Null
        foreach ($item in Get-ChildItem -LiteralPath $Origem -Force) {
            Copiar-ArquivoPublico -Origem $item.FullName -Destino (Join-Path $Destino $item.Name) -Relativo ($rel + '/' + $item.Name)
        }
    } else { Copy-Item -LiteralPath $Origem -Destination $Destino -Force }
}
foreach ($entrada in $entradasProjeto) {
    $caminhoOrigem = Join-Path $origemProjeto $entrada
    if (Test-Path -LiteralPath $caminhoOrigem) { Copiar-ArquivoPublico -Origem $caminhoOrigem -Destino (Join-Path $pastaPublicacao $entrada) -Relativo $entrada }
}

Push-Location $pastaPublicacao
try {
    $nomeAutor = (& git config user.name)
    $emailAutor = (& git config user.email)
    if ([string]::IsNullOrWhiteSpace($nomeAutor) -or [string]::IsNullOrWhiteSpace($emailAutor)) {
        throw 'Configure seu nome e e-mail reais no Git com git config --global user.name e git config --global user.email. Depois execute novamente o script.'
    }

    Write-Host 'Executando a suite na copia limpa de publicacao...'
    & .\mvnw.cmd --batch-mode --no-transfer-progress clean test
    if ($LASTEXITCODE -ne 0) { throw 'Os testes falharam. Nenhum commit ou push foi realizado nesta copia.' }

    $evidenciaModelo = Get-Content -Raw -LiteralPath '.\docs\auditoria\contextmapper-2026-12-08.txt'
    $hashModelo = (Get-FileHash -LiteralPath '.\docs\modelo.cml' -Algorithm SHA256).Hash
    if ($evidenciaModelo -notmatch [regex]::Escape($hashModelo)) {
        throw 'O CML difere do modelo validado. Execute o validador e atualize a evidencia antes de publicar.'
    }

    Executar-Git -Argumentos @('add','--all')
    $arquivosVersionados = @(& git ls-files)
    if ($LASTEXITCODE -ne 0) { throw 'Nao foi possivel conferir os arquivos versionados.' }
    $indevidos = @($arquivosVersionados | Where-Object { $_ -match '(^|/)(dados|target|__pycache__)(/|$)' -or $_ -match '(^|/)\.env($|\.)' -or $_ -match '\.pyc$' })
    $indevidos += @($arquivosVersionados | Where-Object { $_ -eq 'docs/apresentacao.md' -or $_ -match '(^|/)material-privado/' -or ($_ -like 'docs/interacoes-ia/*' -and $_ -ne 'docs/interacoes-ia/README.md') })
    if ($indevidos.Count -gt 0) { throw ('Arquivos locais encontrados no indice: ' + ($indevidos -join ', ')) }

    & git diff --cached --quiet
    $resultadoDiferenca = $LASTEXITCODE
    if ($resultadoDiferenca -eq 1) {
        Executar-Git -Argumentos @('commit','-m','Consolida CompartiCar: sistema, testes e documentacao de entrega')
    } elseif ($resultadoDiferenca -ne 0) { throw 'Nao foi possivel conferir as alteracoes para commit.' }

    if ($SomentePreparar) {
        Write-Host "Preparacao concluida, sem push. Copia: $pastaPublicacao"
        Write-Host 'Para publicar a copia, entre nela e execute: git push origin main'
        return
    }

    Write-Host 'Enviando para main. O Git pode abrir a autenticacao do GitHub no navegador.'
    Executar-Git -Argumentos @('push','origin','main')
    $commitLocal = (& git rev-parse HEAD).Trim()
    if ($LASTEXITCODE -ne 0) { throw 'Nao foi possivel obter o commit local.' }
    $referenciaRemota = (& git ls-remote origin refs/heads/main)
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($referenciaRemota)) { throw 'Push executado; nao foi possivel confirmar a referencia remota. Confira no GitHub.' }
    $commitRemoto = ($referenciaRemota -split '\s+')[0]
    if ($commitLocal -ne $commitRemoto) { throw 'A main remota mudou apos o envio. Confira os commits no GitHub antes de concluir.' }

    Write-Host "PUBLICACAO CONFIRMADA: $commitLocal"
    Write-Host "Repositorio: https://github.com/jffn-web/CompartiCar"
    Write-Host "Confira os testes remotos: https://github.com/jffn-web/CompartiCar/actions"
    Write-Host "Copia com Git: $pastaPublicacao"
    Write-Host 'O banco e os comprovantes do projeto original permaneceram na pasta original.'
} finally { Pop-Location }

