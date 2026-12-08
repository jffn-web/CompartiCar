# Cadastro: comprovante de matrícula por arquivo ou link

Revisão de 08/12/2026. Função GU-CON (Contas, vínculo e acesso administrativo), responsabilidade funcional e revisão atribuídas a Guilherme Melo. Detalha GU-CON-RN1 e GU-CON-RN3; não é uma nova função contada separadamente.

Vínculo acadêmico significa que a pessoa estuda na instituição informada. O comprovante de matrícula demonstra esse vínculo; não são documentos diferentes.

## Comportamento

- Nome, e-mail, senha (8 a 72 caracteres), instituição e matrícula são obrigatórios, com validação no navegador e no servidor.
- O estudante envia **um arquivo PDF, PNG ou JPEG de até 5 MB**, ou informa **um link HTTP(S) para o documento**. Não é necessário enviar os dois.
- O campo de texto livre “referência do documento” foi retirado dos formulários de cadastro e atualização. Um texto qualquer não substitui o documento no cadastro novo.
- Se um arquivo e um link forem enviados juntos, o arquivo é utilizado. A interface desabilita o link quando há arquivo selecionado.
- Sem arquivo nem link, a mensagem explica o que falta. Após erro no servidor, o cadastro conserva nome, e-mail, instituição, matrícula e link; a senha deve ser digitada novamente e o arquivo precisa ser selecionado outra vez.
- Em Minha conta, o comprovante já enviado é mantido quando os campos de substituição estão vazios. Referências antigas permanecem válidas para as contas existentes; não é preciso recadastrar.
- O administrador pode abrir o PDF enviado ou o link para conferir o documento. A validade do vínculo depende da análise humana; o site não consulta a matrícula na faculdade nem garante que um link externo esteja acessível.
- O cadastro continua PENDENTE até aprovação; envio do documento não libera as funções de viagem. Rejeição exige motivo e permite substituição para nova análise.

## Como verificar

1. Preencher os cinco dados obrigatórios e tentar criar conta sem arquivo nem link: deve pedir a comprovação e não criar conta.
2. Anexar somente um PDF fictício, sem preencher link: deve criar conta pendente.
3. Fazer outro cadastro usando somente link do documento: deve criar conta pendente.
4. Tentar enviar só uma frase no lugar do link, ou deixar um dado obrigatório vazio por requisição direta: o servidor deve rejeitar sem criar conta.
5. Tentar usar e-mail já cadastrado: deve manter os dados preenchidos e informar a duplicidade; não conservar a senha no formulário.
6. Entrar como administrador e abrir o comprovante. Aprovar e conferir a liberação da conta estudantil.
7. Salvar somente uma correção no nome em Minha conta, sem documento novo: comprovante e aprovação atuais devem ser mantidos.
8. Substituir comprovante: deve voltar para análise, respeitando as restrições de participação em viagens.

## Evidências

VinculoHttpTest possui cinco testes HTTP; quatro novos cobrem os caminhos de arquivo/link, obrigatoriedade e conservação do formulário. A suíte completa possui 41 testes Maven. Cucumber mantém 40 cenários e 150 passos. Evidências executadas em auditoria/cadastro-arquivo-ou-link-2026-12-08.txt; capturas em previas-cadastro/. A confirmação desta integração no Windows é feita com .\mvnw.cmd clean test.

Arquivos principais: Arquivos.java, WebController.java, Configuracao.java, cadastro.html, painel.html, admin.html, fragmentos/comprovante-vinculo.html e static/js/vinculo.js.

Este complemento também conserva a correção WRITE_DELAY=0 de persistência já entregue. Não contém a pasta dados/ nem altera o esquema do banco.
