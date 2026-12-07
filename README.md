# Maquina de Refrigerante

Aplicacao de console em memoria, compativel com Java 6 (JDK 1.6), Eclipse 3.5
e JUnit 4. Nao utiliza banco de dados, Maven ou Gradle.

## Funcionalidades

- Cadastro inicial de cinco produtos e controle de estoque.
- Pagamento com moedas de R$ 0,50 e R$ 1,00 e cedulas de R$ 2,00, R$ 5,00
  e R$ 10,00.
- Calculo de troco exato usando o fundo de troco disponivel.
- Separacao entre fundo de troco e dinheiro recebido nas vendas.
- Relatorio das vendas e do saldo do fundo de troco.

## Estrutura do projeto

```text
src/       Codigo da aplicacao
test/      Testes JUnit 4
lib/       JUnit 4 e Hamcrest
docs/images/ Capturas dos testes e metricas antes/depois
```

## Importar e executar no Eclipse

1. Importe a pasta raiz como projeto Java existente. Os arquivos `.project` e
   `.classpath` configuram as pastas de codigo-fonte e as bibliotecas.
2. Configure o JRE do projeto como JavaSE-1.6.
3. Para executar a aplicacao, rode `br.com.maquina.app.Main` como **Java
   Application**.
4. Para executar os testes, rode
   `br.com.maquina.service.MaquinaRefrigeranteServiceTest` como **JUnit Test**.

## Refatoracao

`MaquinaRefrigeranteServiceOld` e uma copia de referencia da implementacao
anterior a refatoracao. Ela existe para demonstrar e medir a versao original;
`MaquinaRefrigeranteService`, usada pela aplicacao, permanece como a versao
refatorada.

Antes da refatoracao, `efetuarCompra` concentrava validacao do pagamento,
busca combinatoria do troco, verificacao de limite e atualizacao dos saldos,
estoque e vendas.

Depois da refatoracao:

- `efetuarCompra` coordena as etapas e delega cada responsabilidade.
- `validarPagamento` valida as denominacoes e quantidades e calcula o valor
  pago. `ResultadoPagamento` transporta o valor ou a mensagem de falha.
- `calcularTroco` e `buscarTroco` encontram uma combinacao exata, respeitando
  as quantidades disponiveis no fundo e a ordem decrescente das denominacoes.
- `podeRegistrarPagamento` verifica o limite do compartimento de vendas antes
  de alterar o estado.
- `registrarCompra` atualiza o fundo, o dinheiro de vendas, o estoque, o total
  arrecadado e o historico de vendas somente depois das validacoes.

Uma compra recusada continua sem alterar estoque, fundo de troco, receita ou
historico de vendas.

A classe de referencia tambem possui testes dedicados em
`MaquinaRefrigeranteServiceOldTest`.

No estado atual do projeto, a suite da implementacao refatorada tem cinco
testes e a suite de referencia antiga tem tres, totalizando oito testes. As
capturas e os resultados historicos abaixo mostram os cinco testes da suite
principal, registrados antes da inclusao da suite de referencia.

## Resultados dos testes JUnit

Antes e depois da refatoracao, os cinco testes passaram, sem erros ou falhas.

| Momento | Executados | Erros | Falhas |
| --- | ---: | ---: | ---: |
| Antes da refatoracao | 5 | 0 | 0 |
| Depois da refatoracao | 5 | 0 | 0 |

### Capturas dos testes

| Antes da refatoracao | Depois da refatoracao |
| --- | --- |
| ![JUnit antes da refatoracao](docs/images/junitTestPreRefatoracao.png) | ![JUnit depois da refatoracao](docs/images/junitTestPosRefatoracao.png) |

## Comparacao das metricas

As metricas foram calculadas pelo plugin Metrics do Eclipse para
`MaquinaRefrigeranteService.java`.

| Metrica | Antes | Depois | Variacao |
| --- | ---: | ---: | ---: |
| VG - McCabe de `efetuarCompra` | 19 | 8 | -11 (-57,9%) |
| MLOC de `efetuarCompra` | 107 | 37 | -70 (-65,4%) |
| NBD de `efetuarCompra` | 8 | 2 | -6 (-75%) |
| NOM de `MaquinaRefrigeranteService` | 18 | 23 | +5 |
| TLOC da unidade de compilacao | 245 | 266 | +21 |

O limite de VG configurado no plugin e 10: `efetuarCompra` passou de 19, acima
do limite, para 8, dentro do limite. O numero de metodos aumentou porque a
logica foi extraida para metodos auxiliares. Depois da refatoracao, o Metrics
tambem contabiliza a classe interna `ResultadoPagamento` (1 metodo), totalizando
24 metodos em dois tipos. O TLOC maior reflete essa estrutura adicional.

O MLOC total da unidade permaneceu em 186; as linhas foram redistribuidas entre
os metodos. A profundidade maxima de blocos aninhados da unidade caiu de 8 para
3.

### McCabe (complexidade ciclomática)

Antes:

![McCabe antes da refatoracao](docs/images/McCabePreRefatoracao.png)

Depois:

![McCabe depois da refatoracao](docs/images/McCabePosRefatoracao.png)

### MLOC (linhas de codigo por metodo)

Antes:

![MLOC antes da refatoracao](docs/images/MLOCPreRefatoracao.png)

Depois:

![MLOC depois da refatoracao](docs/images/MLOCPosRefatoracao.png)

### NOM (numero de metodos)

Antes:

![NOM antes da refatoracao](docs/images/NOMPreRefatoracao.png)

Depois:

![NOM depois da refatoracao](docs/images/NOMPosRefatoracao.png)
