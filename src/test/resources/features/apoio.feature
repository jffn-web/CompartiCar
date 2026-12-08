# language: pt
Funcionalidade: Proteção de dados e cadastros de apoio
  Cenário: Um estudante não consulta o comprovante de outro
    Dado dois estudantes cadastrados
    Quando o segundo tenta consultar o comprovante do primeiro
    Então a consulta é recusada

  Cenário: Um favorito pertence somente ao titular
    Dado dois estudantes cadastrados
    E o primeiro possui um favorito
    Quando o segundo tenta excluir esse favorito
    Então a exclusão é recusada
    E o favorito continua cadastrado

  Cenário: Reiniciar checklist preserva os itens
    Dado um checklist com um item concluído
    Quando o titular reinicia a lista
    Então o item continua cadastrado e fica pendente

  Cenário: Aviso publicado precisa ser retirado antes de editar
    Dado um aviso publicado pelo administrador
    Quando o administrador tenta editar o aviso publicado
    Então a edição é recusada
    E o aviso mantém o texto original
