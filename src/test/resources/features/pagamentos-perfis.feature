# language: pt
Funcionalidade: Comprovantes administrativos e reputação dos companheiros
  Contexto:
    Dado uma corrida encerrada com líder e passageiro presentes

  Cenário: O recibo é dividido igualmente e só o administrador aprova
    Quando o líder envia recibo de sessenta reais
    Então a divisão prevê trinta reais por pessoa e aguarda o administrador

  Cenário: Enviar comprovante não equivale a quitar a dívida
    Quando o líder envia recibo de sessenta reais
    E o administrador aprova o recibo da corrida
    E o passageiro envia seu comprovante de trinta reais
    Então a dívida continua em trinta reais enquanto o pagamento está em análise
    Quando o administrador aprova o comprovante do passageiro
    Então a corrida fica quitada e conserva quem aprovou o comprovante

  Cenário: Recusa precisa de orientação para corrigir
    Quando o líder envia recibo de sessenta reais
    E o administrador tenta recusar o recibo sem motivo
    Então o recibo continua aguardando uma decisão válida

  Cenário: Reputação agrega notas sem identificar autores na avaliação recebida
    Quando o passageiro avalia o líder com cinco estrelas
    Então o perfil mostra a nota real e a avaliação recebida não contém autor nem viagem
