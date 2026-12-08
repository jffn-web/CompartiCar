# CompartiCar

Sistema web acadêmico da CESAR School para organizar estudantes que compartilham uma corrida solicitada em aplicativo externo. O grupo combina os embarques, conversa pelo chat, registra quem participou e divide o valor igualmente, com análise administrativa dos comprovantes.

**O site organiza a viagem e os acertos. Transporte e transferência do dinheiro acontecem fora da plataforma.**

![Planejamento no CompartiCar](docs/previas-entrega/planejar.png)

## Baixar o projeto

Repositório: **https://github.com/jffn-web/CompartiCar**.

- **Sem Git:** clique em **Code → Download ZIP**, extraia o arquivo e abra a pasta que contém **pom.xml**, **mvnw.cmd**, **src** e **docs**. [Download da branch main](https://github.com/jffn-web/CompartiCar/archive/refs/heads/main.zip).
- **Com Git:** use os comandos abaixo. O clone inclui o histórico do repositório.

~~~sh
git clone https://github.com/jffn-web/CompartiCar.git
cd CompartiCar
~~~

O download reflete os arquivos efetivamente publicados na branch main. Se o repositório estiver privado, o leitor precisa ter acesso pelo GitHub.

## Pré-requisitos

- **JDK 17**, com Java e Javac no PATH. Confira com **java -version** e **javac -version**.
- Navegador atual.
- Internet na primeira execução, para baixar as dependências, e ao pesquisar endereços/carregar mapas/calcular rotas.
- Git apenas para clonar, atualizar por Git ou publicar.

Não é necessário instalar Maven, Node.js, MySQL, PostgreSQL ou uma chave paga do Google Maps. O Maven Wrapper e o banco H2 estão configurados no projeto.

## Executar no Windows

Abra o PowerShell **na pasta que contém pom.xml**:

~~~powershell
.\mvnw.cmd clean test
~~~

Depois de aparecer **BUILD SUCCESS**, inicie:

~~~powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
~~~

Abra **http://localhost:8081**. Mantenha o terminal aberto enquanto usa o site. Para parar, pressione **Ctrl+C** e aguarde o prompt reaparecer.

## Executar no Linux ou macOS

Na pasta do projeto:

~~~sh
sh mvnw clean test
sh mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
~~~

Abra **http://localhost:8081**. Usar sh dispensa alterar a permissão de execução do wrapper.

## Contas de demonstração

Em um **banco novo**, o modo demo cria estas contas. Senha de todas: **Demo@12345**.

| E-mail | Papel |
|---|---|
| admin@comparticar.local | Administrador |
| admin2@comparticar.local | Segundo administrador |
| joao@comparticar.local | Estudante |
| guilherme@comparticar.local | Estudante |
| gabriel@comparticar.local | Estudante |

São contas fictícias para demonstração local. Em banco que já contém contas, a carga não recria nem altera senhas existentes. **COMPARTICAR_DEMO=false** desliga a carga em bancos novos; não apaga usuários existentes.

### Cadastrar outro estudante

Informe nome, e-mail, senha de 8 a 72 caracteres, instituição e matrícula. Envie **um comprovante de matrícula: PDF/PNG/JPEG até 5 MB ou link HTTP(S)**. Basta uma das opções.

O cadastro começa **PENDENTE**. A pessoa pode entrar para acompanhar a situação e corrigir os dados, mas os recursos de viagem ficam bloqueados até aprovação. Em **Cadastros e vínculos**, o administrador abre o documento e aprova ou recusa com motivo. Uma recusa permite corrigir e reenviar. E-mail repetido e matrícula repetida na mesma instituição são recusados.

## Como usar

### Estudantes

1. **Planejar:** informe partida/destino, localize os endereços e calcule a rota. Escolha **Sair agora** ou **Agendar**, prazo para reunir o grupo e capacidade de duas a quatro pessoas, incluindo o líder. Publique.
2. **Pedir vaga:** outro estudante abre **Grupos de viagem**, informa seu embarque e envia o pedido diretamente. Não precisa criar intenção antes. O embarque deve ficar a até **3 km em linha reta da saída do líder**.
3. **Combinar:** o líder aceita os pedidos e organiza as paradas. Todos os confirmados aprovam a mesma versão do plano. Mudanças relevantes exigem nova confirmação.
4. **Conversar:** participantes confirmados usam o chat do grupo. Solicitantes ainda não aceitos, visitantes e administradores não têm acesso.
5. **Realizar e registrar:** o líder inicia no horário permitido e depois informa quem participou. Os integrantes confirmam ou contestam o registro. Aprovar o plano não finaliza a viagem.
6. **Dividir a corrida:** após encerrar o registro, o líder envia total e recibo. O sistema divide igualmente entre os presentes, incluindo o líder: **R$ 60 com três presentes = R$ 20 por pessoa**.
7. **Comprovar repasses:** o administrador aprova o recibo; passageiros pagam fora do site e enviam comprovantes. A dívida só diminui após aprovação administrativa do pagamento. O líder participa do custo, mas não transfere dinheiro para si.
8. **Avaliar:** companheiros presentes em viagem encerrada podem avaliar uns aos outros. Quem recebe vê nota/comentário sem autor ou link da viagem. O perfil mostra média, quantidade e reputação calculadas.

**Meu espaço:** criar, editar, reutilizar e excluir favoritos; manter listas pessoais, concluir itens e reiniciar. **Perfil:** criar, editar e remover a própria apresentação pessoal.

### Administradores

Ambiente com menu próprio: **cadastros e vínculos, usuários, viagens e análises, financeiro, avisos, histórico e conta administrativa**. As duas contas conferem documentos, decidem análises e mantêm avisos, respeitando a regra que impede decisão por administrador envolvido.

Administradores não planejam viagens, pedem vagas, participam do chat ou avaliam estudantes.

### Várias pessoas no mesmo computador

Use sessões independentes: **Chrome normal**, **Chrome anônimo**, **Edge normal** e **Edge InPrivate**, por exemplo. Abas do mesmo perfil compartilham login; várias janelas anônimas de um mesmo navegador também podem compartilhar sessão.

Siga o [roteiro completo de 15 testes](docs/ROTEIRO_VALIDACAO_POR_INTEGRANTE.md). Use documentos fictícios.

## Dados e backup

Banco: **dados/comparticar.mv.db**. Anexos: **dados/comprovantes/**. São caminhos relativos à pasta de execução; inicie sempre da mesma pasta para reutilizar o banco.

Esses arquivos são locais e **não são enviados ao GitHub**. Quem baixa começa com banco novo e contas demo, sem os cadastros ou documentos de outro computador.

Com o servidor parado:

~~~powershell
Compress-Archive -Path .\dados -DestinationPath ("..\Backup_Dados_" + (Get-Date -Format "yyyyMMdd_HHmmss") + ".zip") -ErrorAction Stop
~~~

Preserve dados/ ao atualizar. A configuração H2 **WRITE_DELAY=0** confirma a gravação sem a janela padrão de escrita adiada; o teste de persistência reinicia o servidor após encerramento imediato.

## Testes e relatórios

~~~powershell
.\mvnw.cmd clean test
Start-Process .\target\cucumber.html
~~~

Na revisão local de **08/12/2026**, passaram **41 testes Maven**, sem falhas, erros ou ignorados, incluindo **40 cenários e 150 passos Cucumber**. O motor Cucumber é um dos testes Maven; não se somam essas contagens como suítes independentes.

[Evidência mais recente](docs/auditoria/cadastro-arquivo-ou-link-2026-12-08.txt). A verificação deste ambiente usou Java 21 com source/target 17; o projeto continua configurado para JDK 17. João também relatou funcionamento no computador Windows do grupo durante a validação guiada.

O [workflow de verificação](.github/workflows/verificacao.yml) está configurado para **JDK 17 em Windows e Linux** após publicação. Confira o resultado efetivo na aba **Actions**; não se antecipa aprovação de execução remota.

O [Context Mapper DSL 6.12.0](docs/validacao-cml.md) validou o modelo com zero erros e zero avisos. A documentação explica como reproduzir a validação.

## Organização e tecnologias

| Parte | Local |
|---|---|
| Regras, entidades e algoritmos | src/main/java/br/edu/cesar/comparticar/dominio |
| Casos de uso e portas | src/main/java/br/edu/cesar/comparticar/aplicacao |
| Controllers e modelos de tela | src/main/java/br/edu/cesar/comparticar/apresentacao/web |
| Segurança, mapas, arquivos e ORM | src/main/java/br/edu/cesar/comparticar/infraestrutura |
| Telas, CSS e JavaScript | src/main/resources/templates e static |
| Testes e BDD | src/test/java e src/test/resources/features |
| Documentação e evidências | docs |

Java 17, Spring Boot 4.2.0, Thymeleaf, Spring Security, JPA/Hibernate, H2, Maven Wrapper, JUnit e Cucumber. Mapas: Leaflet; endereços: Photon; estimativas de carro: OSRM.

Os serviços públicos de mapas podem oscilar; as estimativas não representam acompanhamento ao vivo de um motorista. O GPS, quando autorizado, mostra a localização do próprio dispositivo.

Quatro padrões da lista do professor: **Strategy, Template Method, Observer e Proxy**. Os níveis de DDD e a separação de camadas estão em [arquitetura.md](docs/arquitetura.md).

## Equipe

| Integrante | Funções |
|---|---|
| João Falcão Ferraz Neto | Viagens/grupos (alta); cobrança e acertos (alta). |
| Guilherme Melo | Contas/vínculo (média); favoritos (baixa); checklists (baixa). |
| Gabriel Tabosa | Avaliações (média); apresentação pessoal (baixa); avisos (baixa); chat privado (média adicional). |

Segundo a declaração de João em **08/12/2026**, cada integrante trabalhou nas funções atribuídas, em conjunto por chamadas. Houve apoio substancial do ChatGPT nesta única conversa. O [registro de contribuições](docs/REGISTRO_CONTRIBUICOES.md) descreve o trabalho; o Git mantém os commits realmente realizados.

O professor autorizou três integrantes, conforme informado pelo grupo. A complexidade foi justificada na especificação e está sujeita à avaliação acadêmica.

## Documentação e apresentação

- [Especificação: nove funções e 45 RN](docs/ESPECIFICACAO_FUNCIONAL_ATUALIZADA.md) e [PDF](docs/CompartiCar_Funcionalidades_e_Requisitos.pdf).
- [Mapa das regras](docs/MAPA_RN_ATUALIZADAS.md), [domínio](docs/dominio.md) e [histórias](docs/mapa-historias.md).
- [Modelo Context Mapper](docs/modelo.cml), [arquitetura](docs/arquitetura.md) e [rastreabilidade](docs/rastreabilidade.md).
- [Protótipos](docs/prototipos.html) e [capturas atualizadas](docs/PROTOTIPOS.md).
- [Conferência do enunciado](docs/CONFERENCIA_ENTREGA.md).
- [Declaração de uso de IA](docs/uso-ia.md) ([PDF](docs/Declaracao_Uso_IA.pdf)). As interações técnicas são preparadas em arquivo separado para entrega ao professor, sem publicação das conversas neste repositório.
- [Publicação no GitHub](docs/PUBLICAR_NO_GITHUB.md). O roteiro de gravação é material privado do grupo e não integra o repositório.

**O link do vídeo será adicionado após a gravação.** O roteiro não significa que o vídeo já foi produzido ou entregue.

## Problemas comuns

| Situação | Conferir |
|---|---|
| Java/Javac não encontrados | JDK 17 e PATH; reabra o terminal após configurar. |
| Maven Wrapper não encontrado | Entre na pasta com pom.xml; no PowerShell use .\mvnw.cmd. |
| Porta 8081 ocupada | Pare a outra instância antes de iniciar. |
| Conta demo não entra | Confira senha e se o banco já tinha contas; a carga não redefine senhas. |
| Cadastro pendente/recusado | Entre para acompanhar; confira o motivo e reenvie em Minha conta. |
| Sem rota | Conexão, confirmação dos endereços e disponibilidade dos serviços públicos. |
| Grupo expirado | Remarque com horário válido e reconfirme. No teste, escolha até uma hora para reunir o grupo. |
| Iniciar bloqueado | Todos precisam confirmar a mesma versão; o horário de saída deve ter chegado. |
| Pagamento ainda pendente | Envio de arquivo não quita dívida; aguarde aprovação administrativa. |

Referências: [download pelo GitHub](https://docs.github.com/en/repositories/working-with-files/using-files/downloading-source-code-archives), [Maven Wrapper](https://maven.apache.org/wrapper/) e [Context Mapper](https://contextmapper.org/docs/library/). As versões estão no pom.xml.
