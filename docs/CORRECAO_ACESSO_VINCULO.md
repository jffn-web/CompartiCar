# Aprovação do vínculo e acesso limitado

Atualização de 07/12/2026, sobre a cópia de teste que já recebeu CompartiCar_Correcoes_Quatro_Bugs.

## Problema e resultado

O cadastro novo era salvo como PENDENTE e as operações principais de viagem já exigiam aprovação, mas a navegação oferecia o painel normal, grupos e cadastros pessoais. Isso dava a impressão de que a análise administrativa não tinha efeito.

Agora o login é permitido para acompanhamento. A conta nova pendente vê “Aguardando aprovação do vínculo”, com acesso a Minha conta e comprovante, atualização da situação e logout. Conta rejeitada vê o motivo e pode corrigir o cadastro ou reenviar o comprovante. Não aparecem os atalhos para planejar viagem, grupos, favoritos, listas ou avaliações.

A restrição também existe no servidor: páginas e detalhes por URL redirecionam para a situação do cadastro; envios diretos de formulários são recusados antes de alterar dados ou salvar anexos. O chat exige conta ativa, vínculo aprovado e participação confirmada. Administradores ativos continuam podendo analisar cadastros.

Depois da aprovação, a próxima atualização da página libera o painel na mesma sessão. Alterar dados acadêmicos ou comprovante e voltar à análise restringe novamente as funcionalidades, inclusive em sessões/formulários antigos.

Uma conta que já participou de viagens pode precisar resolver obrigações depois de reenviar seu comprovante. Nesse caso, os registros, acertos e avaliações anteriores permanecem acessíveis; cada serviço continua conferindo a participação no registro específico. Não há liberação de novas viagens, grupos, chat ou cadastros pessoais durante a reanálise.

## Arquivos principais

- AcessoCadastro.java: autorização para páginas e alterações conforme vínculo, atividade e histórico.
- WebController.java: aplica a autorização na leitura e dentro da transação de escrita; informa o estado às telas.
- Conversas.java: exige vínculo aprovado em leitura e envio.
- painel.html, grupo.html, despesas.html: navegação restrita e tela de acompanhamento.
- VinculoTest, VerificacaoVinculo e VinculoHttpTest: regressões de permissão e fluxo real preparado com Spring/H2.

Não há mudanças de banco, senhas, dados, comprovantes ou modelo.cml. A atualização preserva as quatro correções anteriores e o visual azul/chat do projeto.

## Verificação

Execução isolada nesta máquina, com compilador JDK 21 e linguagem/bytecode 17:

| Verificação | Resultado |
| --- | --- |
| Acesso por vínculo (nova) | 79 verificações passaram |
| Núcleo original | 73 passaram |
| Conversas e apoio | 51 passaram |
| Atualização de funcionalidades | 21 passaram |
| Quatro bugs anteriores | 48 passaram |
| Estados da tela de grupo | 57 passaram |

Total: 329 verificações do núcleo/estado de interface, incluindo 79 novas. Isso não é execução de navegador nem validação completa de integração.

O teste HTTP preparado registra uma conta pela rota de cadastro, faz login pendente, tenta URLs e POSTs bloqueados, verifica que dados não foram criados, testa rejeição e reenvio, aprova pelo administrador e confirma liberação na mesma sessão. Depois, verifica restrição após nova análise.

`./mvnw -o -B test` não pôde carregar o projeto porque o parent Spring Boot 4.2.0 não está no cache desta máquina. O acesso ao Maven Central já havia falhado por resolução de nome. Portanto, os testes Spring/HTTP desta atualização ainda não foram executados com sucesso aqui. Os 16 testes aprovados pelo usuário em 06/12 pertencem à versão anterior.

## Aplicação e teste no Windows

1. Parar o servidor e fazer backup da pasta src e dos documentos/scripts alterados.
2. Extrair o ZIP em outra pasta.
3. Mesclar o conteúdo da pasta CompartiCar do ZIP na cópia de teste, na raiz com pom.xml. Não apagar src/docs e não substituir dados.
4. Executar `.\mvnw.cmd clean test` e guardar o resultado.
5. Iniciar na porta 8081 e usar uma conta nova PENDENTE. Ela pode acompanhar o cadastro e corrigir o comprovante, mas não deve ver o painel normal. Tentar abrir /intencoes e /pessoais diretamente deve voltar à tela de situação.
6. Em outro navegador, acessar como administrador e aprovar esse cadastro. Na sessão do estudante, clicar em Atualizar situação: o painel deve ser liberado.
7. Para rejeição, usar outro cadastro de teste: a tela deve mostrar a justificativa e permitir reenvio.

Não é necessário recriar uma conta que já esteja pendente no banco. Não foram feitos commit ou push por esta atualização.
