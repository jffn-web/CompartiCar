# Correção da tela de grupo

COMPARTICAR — CORREÇÃO DA TELA DE GRUPO
Aplicar à cópia de teste com o visual azul já instalado.

O QUE MUDA
- Quem visita um grupo não vê Aprovar nem Sair.
- Responsável já ocupa uma vaga e não vê Solicitar participação.
- Pedido pendente mostra orientação para aguardar aceite; pode ser retirado.
- Apenas participante confirmado pode aprovar; aprovação já feita é indicada.
- Intenções exibidas pertencem à conta e estão ativas com prazo válido.
- Sem intenção, aparece explicação e link para cadastrá-la, sem formulário vazio.
- Grupo expirado informa o motivo e aponta para planejar outra saída.
- Iniciar só aparece para responsável, com plano pronto, duas pessoas ou mais,
  aprovação de todos e horário de saída alcançado. Não exige lotação total.
- O registro da viagem aparece na etapa adequada; antes de iniciar, grupo pronto
  só permite que o responsável informe não realização.
- Rótulos amigáveis substituem estado técnico e Aprovação do plano: 0.

ARQUIVOS
WebController.java: acrescenta dados para a tela usando o Clock já configurado.
EstadoTelaGrupo.java: arquivo novo; determina quais ações exibir e a orientação.
grupo.html: aplica as condições e apresenta orientações.
EstadoTelaGrupoTest.java e VerificacaoTelaGrupo.java: testes de regressão.
O pacote não altera banco, credenciais, regras de negócio ou configuração.
A validação dos serviços continua sendo a autorização definitiva.

INSTALAÇÃO
1. Pare o servidor com Ctrl+C no terminal em que ele está rodando.
2. Faça backup da pasta src da sua cópia de teste, fora da pasta src.
3. Extraia este ZIP.
4. Copie a pasta src extraída para a pasta do projeto que contém pom.xml.
   Mescle as pastas e substitua os arquivos. Não apague a pasta src antiga.
5. No terminal do projeto:
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
6. Depois da inicialização, atualize o navegador com Ctrl+F5.

TESTE MANUAL
- João: crie intenção e grupo com uma janela de tempo suficientemente longa.
- Guilherme em janela anônima: grupo aberto sem intenção deve mostrar orientação.
- Cadastre intenção própria compatível, volte ao grupo e solicite vaga.
- Enquanto o pedido está pendente, Guilherme não aprova o plano.
- João aceita a solicitação; cada um aprova a versão atual na própria conta.
- Ao chegar o horário, só João vê Iniciar viagem.
- No grupo expirado antigo, nenhum dos dois vê Solicitar/Aprovar/Iniciar.

VERIFICAÇÃO
47 verificações de apresentação passaram com as entidades reais em Java.
Sintaxe Java e condições estruturais dos formulários conferidas.
O Maven completo não executou porque este ambiente não resolveu
repo.maven.apache.org. A renderização Thymeleaf precisa ser conferida localmente.
