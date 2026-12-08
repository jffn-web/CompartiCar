# language: pt
Funcionalidade: Planejamento válido de viagens
  Esquema do Cenário: Recusar intervalo inválido
    Dado que agora são 09:00
    Quando publico uma intenção com início às "<inicio>" e fim às "<fim>"
    Então a publicação é recusada
    Exemplos:
      | inicio | fim   |
      | 10:00  | 09:30 |
      | 08:00  | 10:00 |
      | 09:00  | 10:00 |

  Cenário: Distância desconhecida impede sugestão
    Dado duas intenções com destinos sem trechos cadastrados
    Quando solicito um planejamento de percurso
    Então o planejamento é recusado
