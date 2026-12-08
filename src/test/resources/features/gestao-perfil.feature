# language: pt
Funcionalidade: Separação administrativa e apresentação pessoal do estudante
  Cenário: Conta administrativa executa somente ações de gestão
    Dado uma conta administrativa ativa para gestão
    Então ela pode analisar vínculos e publicar avisos mas não criar grupos nem favoritos

  Cenário: Perfil pessoal possui gravação sem inventar reputação
    Dado um estudante aprovado com apresentação pessoal vazia
    Quando o estudante salva curso turno e apresentação
    Então seu perfil guarda a apresentação sem criar uma avaliação

  Cenário: Somente o titular altera a apresentação
    Dado um estudante aprovado com apresentação pessoal vazia
    Quando o estudante salva curso turno e apresentação
    E outro estudante tenta editar essa apresentação
    Então os dados do titular continuam preservados

  Cenário: Excluir a apresentação não exclui a conta
    Dado um estudante aprovado com apresentação pessoal vazia
    Quando o estudante salva curso turno e apresentação
    E o titular remove sua apresentação
    Então somente a apresentação é removida e a conta continua ativa
