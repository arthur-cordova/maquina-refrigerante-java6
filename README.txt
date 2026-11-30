Maquina de Refrigerante - Java 6 / Eclipse 3.5

O projeto nao usa Maven, Gradle, arquivos de dados ou banco de dados.

O fundo de troco registra somente o dinheiro carregado pela manutencao e o saldo
disponivel para devolver troco. O compartimento de dinheiro recebido em vendas
registra as denominacoes inseridas pelos clientes. O total das vendas no relatorio
e calculado pelos precos dos produtos vendidos, independentemente do valor pago
e do troco devolvido.

Resultados de testes e metricas
--------------------------------

JUnit 4.12, executado com JDK 1.6:
- 5 testes executados
- 0 falhas e 0 erros

Metricas do plugin Metrics para MaquinaRefrigeranteService.java
(resultado-base antes da refatoracao):
- VG - Complexidade ciclomática de McCabe: 19 no metodo efetuarCompra.
  O plugin sinalizou o valor como fora da faixa configurada (maximo 10).
- MLOC - Linhas de codigo do metodo: 107 em efetuarCompra.
- NOM - Numero de metodos: 18 na classe MaquinaRefrigeranteService.
- TLOC - Total de linhas de codigo: 245 na unidade de compilacao.

Para reproduzir as metricas no Eclipse, habilite Metrics no projeto e execute
Project > Clean. Os valores podem variar se o codigo ou a configuracao de
limites do plugin forem alterados.

Resultado apos a refatoracao
----------------------------

JUnit 4.12, executado com JDK 1.6:
- 5 testes executados
- 0 falhas e 0 erros

Comparacao da implementacao antes e depois:

1. Fluxo principal da compra
   Antes: efetuarCompra concentrava validacoes, soma do pagamento, busca do
   troco, verificacao de limite e alteracoes dos saldos e do estoque.
   Depois: efetuarCompra coordena essas etapas e delega cada responsabilidade
   aos metodos auxiliares abaixo.

2. Validacao e soma do pagamento
   Antes: efetuarCompra percorria as denominacoes, validava quantidade e
   denominacao e somava o valor recebido no proprio metodo.
   Depois: validarPagamento faz essas verificacoes e calcula o total. A classe
   ResultadoPagamento transporta o valor calculado ou a mensagem de falha.

3. Calculo do troco
   Antes: efetuarCompra continha quatro lacos aninhados para testar combinacoes
   de cedulas e moedas.
   Depois: calcularTroco organiza o resultado e buscarTroco procura a
   combinacao exata por recursao, respeitando os limites do fundo e testando
   primeiro as denominacoes de maior valor.

4. Verificacao do compartimento de vendas
   Antes: o proprio efetuarCompra percorria o pagamento para verificar se as
   quantidades recebidas excederiam o limite suportado.
   Depois: podeRegistrarPagamento executa essa verificacao antes de qualquer
   alteracao de estado.

5. Registro da compra
   Antes: efetuarCompra descontava o troco do fundo, registrava o dinheiro
   recebido, reduzia o estoque, atualizava a receita e adicionava a venda.
   Depois: registrarCompra aplica essas mesmas atualizacoes depois que todas
   as validacoes e o calculo do troco terminam com sucesso.

O comportamento transacional foi preservado: uma compra recusada nao altera
estoque, fundo de troco, receita ou lista de vendas.

Comparacao das metricas do Metrics para o mesmo escopo
(MaquinaRefrigeranteService.java):

Metrica                         Antes   Depois   Variacao
VG de efetuarCompra             19      8        -11 (-57,9%)
MLOC de efetuarCompra           107     37       -70 (-65,4%)
NBD de efetuarCompra            8       2        -6 (-75%)
NOM de MaquinaRefrigeranteService 18    23       +5
TLOC da unidade de compilacao   245     266      +21

O VG de efetuarCompra ficou abaixo do limite 10 configurado no plugin. O NOM
aumentou porque a logica foi dividida em metodos auxiliares; o XML posterior
tambem contabiliza a classe interna ResultadoPagamento, com 1 metodo, para um
total de 24 metodos e 2 tipos na unidade de compilacao. O aumento de TLOC
reflete a estrutura explicita dos auxiliares e da classe interna.

O XML posterior informa ainda MLOC total 186, igual ao valor anterior; o maior
MLOC individual passou de 107 (efetuarCompra) para 37 (efetuarCompra). A
profundidade maxima de blocos aninhados da unidade passou de 8 para 3.