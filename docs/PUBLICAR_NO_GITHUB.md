# Publicar a versao final

Repositorio de destino: https://github.com/jffn-web/CompartiCar, branch main. A publicacao precisa usar uma conta com permissao de escrita nesse repositorio. A copia de trabalho deste atendimento tem leitura, mas a tentativa de envio informou falta de autenticacao; nenhum push desta revisao foi anunciado como concluido.

## Publicacao pelo computador do grupo

Depois de instalar a atualizacao, execute na pasta que contem pom.xml:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Publicar-GitHub.ps1
```

O script cria uma pasta irma CompartiCar_Publicacao com data e identificador. Clona a main atual, copia codigo/documentacao/wrappers, executa os testes na copia, confere o hash do CML validado e exclui banco, anexos e arquivos gerados do versionamento. Faz um commit com a identidade ja configurada no Git do proprio computador e envia sem force-push. Confere se o SHA remoto corresponde ao enviado.

O projeto usado para testar o site e sua pasta dados/ permanecem na origem. Continue executando o site nessa pasta para ver os mesmos cadastros. A nova copia de publicacao tem historico Git; um novo uso do site a partir dela cria outro banco.

O script confere a main em relacao ao commit observado durante a preparacao. Se o repositorio receber outra alteracao nesse intervalo, interrompe antes de copiar os arquivos, para que a integracao seja revisada. Nao redefine a main nem apaga commits remotos.

O Git pode abrir uma janela para autenticacao. Se nome/e-mail nao estiverem configurados, o script interrompe com orientacao. Configure sua propria identidade; nao use nomes de colegas para simular autoria de commits.

Para apenas preparar a copia e testar, sem enviar:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Publicar-GitHub.ps1 -SomentePreparar
```

Se o push falhar, a copia fica salva. A mensagem mostra seu caminho. Entre nela para conferir git status e git remote -v; depois de resolver a autenticacao, git push origin main conclui o envio. Se o remoto recebeu outros commits, integre essas alteracoes antes de enviar; nao use force-push para contornar a divergencia.

## Conferencia depois do envio

1. Abrir o repositorio e conferir README, src, docs, modelo.cml, features, wrappers e o workflow.
2. Conferir que dados/, comprovantes de usuarios e target/ nao estao publicados.
3. Na aba Actions, aguardar os testes com JDK 17 em Linux e Windows. O workflow foi preparado; so a execucao remota confirma seu resultado.
4. Testar Code → Download ZIP ou git clone em outra pasta, seguir o README e iniciar com banco novo.
5. Conferir o acesso do professor. O enunciado permite repositorio publico ou privado acessivel a @profsauloaraujo; nao e necessario alterar a visibilidade de um repositorio ja acessivel.
6. Depois de gravar o video, adicionar o link real em README.md e publicar esse ultimo ajuste.

O processo gera um commit de consolidacao. Ele conserva o historico existente e nao cria uma sequencia ficticia de commits por integrante. As responsabilidades e a forma de trabalho em chamadas estao no registro de contribuicoes. O roteiro e as conversas sao materiais separados; o script nao copia nem versiona esses arquivos.
