# Instalar a atualização Administração e Entrega

Este pacote é cumulativo e contém os ajustes anteriores. Primeiro baixe o ZIP e pare o servidor no terminal com Ctrl+C; aguarde o prompt PowerShell reaparecer. Os comandos abaixo usam a pasta do projeto informada nesta conversa.

```powershell
cd "$env:USERPROFILE\Downloads\CompartiCar_Implementacao\CompartiCar"

Compress-Archive -Path .\src,.\docs,.\dados,.\pom.xml,.\README.md -DestinationPath ("..\Backup_Antes_Gestao_" + (Get-Date -Format "yyyyMMdd_HHmmss") + ".zip") -ErrorAction Stop

$zipGestao = Get-ChildItem "$env:USERPROFILE\Downloads" -Filter "CompartiCar_Administracao_e_Entrega*.zip" | Sort-Object LastWriteTime -Descending | Select-Object -First 1

$pastaGestao = Join-Path $env:USERPROFILE ("Downloads\Atualizacao_Gestao_" + (Get-Date -Format "yyyyMMdd_HHmmss"))

Expand-Archive -Path $zipGestao.FullName -DestinationPath $pastaGestao -ErrorAction Stop

Copy-Item "$pastaGestao\CompartiCar\*" -Destination . -Recurse -Force -ErrorAction Stop

.\mvnw.cmd clean test
```

Somente após BUILD SUCCESS:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

Abra http://localhost:8081 e atualize com Ctrl+F5. Administrador entra no painel de gestão; estudantes mantêm suas páginas próprias. O pacote não contém dados/; o banco e os anexos do projeto local são preservados.

Confira docs/ROTEIRO_VALIDACAO_POR_INTEGRANTE.md. A especificação e a conferência do enunciado estão no PDF e nos arquivos Markdown. Pendências externas: históricos originais de IA, contribuições reais do grupo e publicação no GitHub com acesso do professor.
