package br.com.maquina.model;

public class Venda {
    private final String codigoProduto;
    private final String nomeProduto;
    private final int valorCentavos;

    public Venda(String codigoProduto, String nomeProduto, int valorCentavos) {
        this.codigoProduto = codigoProduto;
        this.nomeProduto = nomeProduto;
        this.valorCentavos = valorCentavos;
    }

    public String getCodigoProduto() {
        return codigoProduto;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public int getValorCentavos() {
        return valorCentavos;
    }
}
