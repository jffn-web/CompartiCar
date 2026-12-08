# language: pt
@atualizacao
Funcionalidade: Comunicação privada e telas da versão atual
  O chat depende da participação confirmada, e os cadastros pessoais preservam sua titularidade.

  @GA-CHAT-RN1
  Esquema do Cenário: Permissão para consultar mensagens
    Dado um chat com usuário na condição "<condicao>"
    Quando o usuário consulta as mensagens
    Então a consulta do chat é "<resultado>"
    Exemplos:
      | condicao      | resultado |
      | confirmado    | permitida |
      | responsavel   | permitida |
      | solicitante   | recusada  |
      | visitante     | recusada  |
      | administrador | recusada  |
      | saiu          | recusada  |
      | inativo       | recusada  |

  @GA-CHAT-RN1
  Cenário: Confirmação habilita o chat e saída revoga acesso
    Dado um chat com usuário na condição "solicitante"
    Quando a participação passa para confirmada
    Então o usuário consegue ler e enviar mensagens
    Quando a participação passa para saiu
    Então o usuário não consegue ler nem enviar mensagens
    E o histórico anterior permanece armazenado

  @GA-CHAT-RN2
  Esquema do Cenário: Limites de conteúdo
    Dado um chat com usuário na condição "confirmado"
    Quando o usuário envia conteúdo do tipo "<tipo>"
    Então o envio do chat é "<resultado>"
    Exemplos:
      | tipo          | resultado |
      | so espacos    | recusado  |
      | mil letras    | permitido |
      | mil e uma     | recusado  |

  @GA-CHAT-RN3
  Cenário: Texto literal, autor e horário definidos pelo sistema
    Dado um chat com usuário na condição "confirmado"
    Quando o usuário envia conteúdo do tipo "texto literal"
    Então o envio do chat é "permitido"
    E a mensagem conserva o texto literal e registra autor e horário corretos

  @GA-CHAT-RN4
  Cenário: Repetição da tentativa não duplica mensagem
    Dado um chat com usuário na condição "confirmado"
    Quando o usuário repete a mesma tentativa de envio
    Então existe apenas uma mensagem dessa tentativa
    Quando o usuário reutiliza a chave com outro conteúdo
    Então o envio do chat é "recusado"

  @GA-CHAT-RN5
  Esquema do Cenário: Situação do grupo determina novos envios
    Dado um chat com usuário na condição "confirmado"
    E o grupo está na situação "<situacao>"
    Quando o usuário envia conteúdo do tipo "normal"
    Então o envio do chat é "<resultado>"
    E o histórico continua acessível ao participante
    Exemplos:
      | situacao        | resultado |
      | CANCELADO       | recusado  |
      | EXPIRADO        | recusado  |
      | PRAZO_ESGOTADO  | recusado  |
      | ENCERRADO       | permitido |

  @GU-FAV-RN2
  Cenário: Favorito com ponto cadastrado preenche a intenção
    Dado um favorito pessoal associado a ponto cadastrado
    Quando o titular usa o favorito como origem
    Então o ponto retornado corresponde ao ponto do favorito
    E outro usuário não pode usar esse favorito

  @GU-FAV-RN2
  Cenário: Endereço livre permanece salvo sem criar ponto de viagem
    Dado um favorito pessoal sem ponto associado
    Quando o titular tenta usar o favorito no planejamento
    Então o uso como ponto é recusado e o endereço continua salvo

  @GA-AVA-RN1
  Cenário: Avaliações consideram presenças reais
    Dado uma viagem encerrada com dois presentes e um ausente
    Quando consulto os companheiros avaliáveis do primeiro presente
    Então somente o outro presente aparece para avaliação

  @GU-CON-RN3
  Cenário: Troca de comprovante pede nova análise
    Dado uma conta aprovada sem viagem ativa
    Quando o titular substitui o comprovante acadêmico
    Então o vínculo fica pendente com o novo comprovante
