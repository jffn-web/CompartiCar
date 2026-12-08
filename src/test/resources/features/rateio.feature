# language: pt
Funcionalidade: Rateio com valores exatos
  Como participante de uma corrida
  Quero dividir despesas em centavos
  Para que nenhuma diferença seja perdida no arredondamento

  Cenário: Centavo excedente no rateio igualitário
    Dado uma despesa de 1001 centavos para os passageiros 1 e 2
    Quando calculo o rateio igualitário
    Então o passageiro 1 recebe parcela de 501 centavos
    E o passageiro 2 recebe parcela de 500 centavos
    E a soma das parcelas é 1001 centavos

  Cenário: Cada pessoa paga somente os trechos em que permaneceu
    Dado uma despesa de 900 centavos em três trechos iguais
    E os passageiros desembarcam na ordem 1, 2 e 3
    Quando calculo o rateio por trechos
    Então o passageiro 1 recebe parcela de 100 centavos
    E o passageiro 2 recebe parcela de 250 centavos
    E o passageiro 3 recebe parcela de 550 centavos
    E a soma das parcelas é 900 centavos

  Cenário: Rejeitar trecho sem passageiros
    Dado uma despesa com um trecho sem passageiros
    Quando tento calcular o rateio por trechos
    Então o cálculo é recusado
