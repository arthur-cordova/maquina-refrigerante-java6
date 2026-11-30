package br.com.maquina.service;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.com.maquina.model.Denominacao;
import br.com.maquina.model.Produto;
import br.com.maquina.model.ResultadoCompra;
import br.com.maquina.model.Venda;

public class MaquinaRefrigeranteService {
    private static class ResultadoPagamento {
        private final int valorCentavos;
        private final String mensagemErro;

        private ResultadoPagamento(int valorCentavos, String mensagemErro) {
            this.valorCentavos = valorCentavos;
            this.mensagemErro = mensagemErro;
        }
    }

    private final Map<String, Produto> produtos;
    private final Map<Denominacao, Integer> fundoTroco;
    private final Map<Denominacao, Integer> dinheiroVendas;
    private final List<Venda> vendas;
    private long totalVendasCentavos;

    public MaquinaRefrigeranteService() {
        produtos = new HashMap<String, Produto>();
        fundoTroco = new EnumMap<Denominacao, Integer>(Denominacao.class);
        dinheiroVendas = new EnumMap<Denominacao, Integer>(Denominacao.class);
        vendas = new ArrayList<Venda>();
        inicializarProdutosPadrao();
    }

    private void inicializarProdutosPadrao() {
        adicionarProduto(new Produto("1", "Agua mineral", 150, 10));
        adicionarProduto(new Produto("2", "Refrigerante", 250, 10));
        adicionarProduto(new Produto("3", "Suco", 350, 10));
        adicionarProduto(new Produto("4", "Cha gelado", 450, 10));
        adicionarProduto(new Produto("5", "Energetico", 600, 10));
    }

    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto e obrigatorio.");
        }
        if (produtos.containsKey(produto.getCodigo())) {
            throw new IllegalArgumentException("Ja existe um produto com esse codigo.");
        }
        produtos.put(produto.getCodigo(), new Produto(produto));
    }

    public void reabastecerEstoque(String codigoProduto, int quantidade) {
        Produto produto = produtos.get(codigoProduto);
        if (produto == null) {
            throw new IllegalArgumentException("Produto nao encontrado.");
        }
        produto.adicionarEstoque(quantidade);
    }

    public void adicionarDinheiroFundo(Denominacao denominacao, int quantidade) {
        if (denominacao == null) {
            throw new IllegalArgumentException("Denominacao invalida.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        int atual = obterQuantidade(fundoTroco, denominacao);
        if (atual > Integer.MAX_VALUE - quantidade) {
            throw new IllegalArgumentException("A quantidade excede o limite suportado.");
        }
        fundoTroco.put(denominacao, Integer.valueOf(atual + quantidade));
    }

    public ResultadoCompra efetuarCompra(String codigoProduto,
            Map<Denominacao, Integer> pagamento) {
        Produto produto = produtos.get(codigoProduto);
        if (produto == null) {
            return falha("Produto nao encontrado.");
        }
        if (produto.getEstoque() <= 0) {
            return falha("Produto sem estoque.");
        }
        if (pagamento == null) {
            return falha("Pagamento invalido.");
        }

        ResultadoPagamento resultadoPagamento = validarPagamento(pagamento);
        if (resultadoPagamento.mensagemErro != null) {
            return falha(resultadoPagamento.mensagemErro);
        }

        int valorPago = resultadoPagamento.valorCentavos;
        if (valorPago < produto.getPrecoCentavos()) {
            return falha("Valor pago insuficiente.");
        }

        int trocoCentavos = valorPago - produto.getPrecoCentavos();
        Denominacao[] denominacoes = new Denominacao[] {
                Denominacao.DEZ_REAIS,
                Denominacao.CINCO_REAIS,
                Denominacao.DOIS_REAIS,
                Denominacao.UM_REAL,
                Denominacao.CINQUENTA_CENTAVOS
        };
        Map<Denominacao, Integer> quantidadeTroco =
                new EnumMap<Denominacao, Integer>(Denominacao.class);
        if (!calcularTroco(trocoCentavos, denominacoes, quantidadeTroco)) {
            return falha("Nao ha denominacoes suficientes para o troco exato.");
        }

        if (!podeRegistrarPagamento(pagamento)) {
            return falha("Saldo de vendas excede o limite suportado.");
        }

        registrarCompra(produto, pagamento, quantidadeTroco);
        return new ResultadoCompra(true, "Compra realizada com sucesso.",
                trocoCentavos, quantidadeTroco);
    }

    private ResultadoPagamento validarPagamento(
            Map<Denominacao, Integer> pagamento) {
        long valorPagoLong = 0L;
        for (Map.Entry<Denominacao, Integer> item : pagamento.entrySet()) {
            Denominacao denominacao = item.getKey();
            Integer quantidade = item.getValue();
            if (denominacao == null || quantidade == null || quantidade.intValue() < 0) {
                return new ResultadoPagamento(0,
                        "Pagamento contem denominacao ou quantidade invalida.");
            }
            valorPagoLong += (long) denominacao.getValorCentavos() * quantidade.intValue();
            if (valorPagoLong > Integer.MAX_VALUE) {
                return new ResultadoPagamento(0,
                        "Valor pago excede o limite suportado.");
            }
        }
        return new ResultadoPagamento((int) valorPagoLong, null);
    }

    private boolean calcularTroco(int trocoCentavos, Denominacao[] denominacoes,
            Map<Denominacao, Integer> quantidadeTroco) {
        if (trocoCentavos == 0) {
            return true;
        }

        int[] quantidadeSelecionada = new int[denominacoes.length];
        if (!buscarTroco(0, trocoCentavos, denominacoes, quantidadeSelecionada)) {
            return false;
        }

        for (int i = 0; i < denominacoes.length; i++) {
            if (quantidadeSelecionada[i] > 0) {
                quantidadeTroco.put(denominacoes[i],
                        Integer.valueOf(quantidadeSelecionada[i]));
            }
        }
        return true;
    }

    private boolean buscarTroco(int indice, int restante,
            Denominacao[] denominacoes, int[] quantidadeSelecionada) {
        if (indice == denominacoes.length) {
            return restante == 0;
        }

        Denominacao denominacao = denominacoes[indice];
        int valorCentavos = denominacao.getValorCentavos();
        int maximo = Math.min(obterQuantidade(fundoTroco, denominacao),
                restante / valorCentavos);
        for (int quantidade = maximo; quantidade >= 0; quantidade--) {
            quantidadeSelecionada[indice] = quantidade;
            if (buscarTroco(indice + 1,
                    restante - quantidade * valorCentavos,
                    denominacoes, quantidadeSelecionada)) {
                return true;
            }
        }
        return false;
    }

    private boolean podeRegistrarPagamento(Map<Denominacao, Integer> pagamento) {
        for (Map.Entry<Denominacao, Integer> item : pagamento.entrySet()) {
            int atual = obterQuantidade(dinheiroVendas, item.getKey());
            if (atual > Integer.MAX_VALUE - item.getValue().intValue()) {
                return false;
            }
        }
        return true;
    }

    private void registrarCompra(Produto produto,
            Map<Denominacao, Integer> pagamento,
            Map<Denominacao, Integer> quantidadeTroco) {
        for (Map.Entry<Denominacao, Integer> item : quantidadeTroco.entrySet()) {
            int saldoAtual = obterQuantidade(fundoTroco, item.getKey());
            fundoTroco.put(item.getKey(),
                    Integer.valueOf(saldoAtual - item.getValue().intValue()));
        }
        for (Map.Entry<Denominacao, Integer> item : pagamento.entrySet()) {
            int quantidade = item.getValue().intValue();
            if (quantidade > 0) {
                int atual = obterQuantidade(dinheiroVendas, item.getKey());
                dinheiroVendas.put(item.getKey(), Integer.valueOf(atual + quantidade));
            }
        }
        produto.retirarUnidade();
        totalVendasCentavos += produto.getPrecoCentavos();
        vendas.add(new Venda(produto.getCodigo(), produto.getNome(),
                produto.getPrecoCentavos()));
    }

    public List<Produto> listarProdutos() {
        List<Produto> resultado = new ArrayList<Produto>();
        for (Produto produto : produtos.values()) {
            resultado.add(new Produto(produto));
        }
        Collections.sort(resultado, new java.util.Comparator<Produto>() {
            public int compare(Produto primeiro, Produto segundo) {
                return primeiro.getCodigo().compareTo(segundo.getCodigo());
            }
        });
        return resultado;
    }

    public Map<Denominacao, Integer> getFundoTrocoPorDenominacao() {
        return copiarSaldos(fundoTroco);
    }

    public Map<Denominacao, Integer> getDinheiroVendasPorDenominacao() {
        return copiarSaldos(dinheiroVendas);
    }

    public long getSaldoFundoTrocoCentavos() {
        return calcularSaldo(fundoTroco);
    }

    public long getSaldoDinheiroVendasCentavos() {
        return calcularSaldo(dinheiroVendas);
    }

    public long getTotalVendasCentavos() {
        return totalVendasCentavos;
    }

    public List<Venda> getVendas() {
        return new ArrayList<Venda>(vendas);
    }

    public String gerarRelatorioRenda() {
        StringBuilder relatorio = new StringBuilder();
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        relatorio.append("Relatorio da renda\n");
        relatorio.append("Vendas realizadas:\n");
        for (Venda venda : vendas) {
            relatorio.append(venda.getCodigoProduto()).append(" - ")
                    .append(venda.getNomeProduto()).append(": ")
                    .append(formato.format(venda.getValorCentavos() / 100.0))
                    .append('\n');
        }
        relatorio.append("Total das vendas: ")
                .append(formato.format(totalVendasCentavos / 100.0)).append('\n');
        relatorio.append("Dinheiro recebido em vendas: ")
                .append(formato.format(getSaldoDinheiroVendasCentavos() / 100.0))
                .append('\n');
        relatorio.append("Fundo de troco atual: ")
                .append(formato.format(getSaldoFundoTrocoCentavos() / 100.0));
        return relatorio.toString();
    }

    private ResultadoCompra falha(String mensagem) {
        return new ResultadoCompra(false, mensagem, 0,
                new EnumMap<Denominacao, Integer>(Denominacao.class));
    }

    private int obterQuantidade(Map<Denominacao, Integer> saldos,
            Denominacao denominacao) {
        Integer quantidade = saldos.get(denominacao);
        return quantidade == null ? 0 : quantidade.intValue();
    }

    private Map<Denominacao, Integer> copiarSaldos(
            Map<Denominacao, Integer> saldos) {
        return Collections.unmodifiableMap(
                new EnumMap<Denominacao, Integer>(saldos));
    }

    private long calcularSaldo(Map<Denominacao, Integer> saldos) {
        long total = 0L;
        for (Map.Entry<Denominacao, Integer> item : saldos.entrySet()) {
            total += (long) item.getKey().getValorCentavos()
                    * item.getValue().intValue();
        }
        return total;
    }
}
