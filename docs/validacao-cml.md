# Context Mapper — validação de 08/12/2026

O arquivo modelo.cml foi executado no parser e no validador semântico oficial do **Context Mapper DSL 6.12.0**, com CheckMode.ALL: **zero erros e zero avisos**.

A evidência em auditoria/contextmapper-2026-12-08.txt inclui o SHA-256 do arquivo validado. Alterações posteriores no CML exigem nova execução, pois o resultado se refere àqueles bytes.

## Reproduzir

No PowerShell, na raiz do projeto:

```powershell
powershell -ExecutionPolicy Bypass -File .\docs\ferramentas\cml\validar.ps1
```

No Linux/macOS:

```sh
sh docs/ferramentas/cml/validar.sh
```

É necessário JDK 17 e internet na primeira execução para baixar o Context Mapper e suas dependências. O POM do validador é separado do POM da aplicação: não acrescenta o framework de modelagem à aplicação web. Os artefatos de execução ficam em target/validacao-cml.

Também é possível abrir e salvar docs/modelo.cml na extensão oficial Context Mapper do VS Code e conferir os diagnósticos. A validação executada aqui foi pela biblioteca Java oficial; não foi fabricada uma captura da extensão do computador do estudante.

## Correspondência e limites

- Seis contextos lógicos do monólito: Contas, Viagens, Despesas, Reputacao, Apoio e Conversas.
- ApresentacaoPessoal é uma entidade persistida própria em Reputacao; média e quantidade são projeções calculadas, não dados editáveis do perfil.
- Campos de recibos, decisões e comprovantes das novas cobranças correspondem às entidades e aos adaptadores JPA.
- Dinheiro e IntervaloSaida são conceitos de valor representados no código por centavos inteiros e campos temporais validados; não se afirma que existam classes Java homônimas.
- RegistroRevisado é o evento conceitual implementado pelo callback do Observer.
- Relações usam IDs entre contextos; o ORM mapeia associações de persistência. Não há seis microsserviços nem isolamento completo por pacotes de módulos.
- Aprovação do parser não comprova todas as regras de negócio nem substitui a correspondência entre documentação e código.

Referências oficiais: https://contextmapper.org/docs/library/ e https://github.com/ContextMapper/context-mapper-dsl. A API usada é a biblioteca oficial, não um verificador textual inventado.
