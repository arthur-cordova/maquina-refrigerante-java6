package br.com.maquina.model;

import java.text.NumberFormat;
import java.util.Locale;

public class Produto {
    private final String codigo;
    private final String nome;
    private final int precoCentavos;
    private int estoque;

    public Produto(String codigo, String nome, int precoCentavos, int estoque) {
        if (codigo == null || codigo.trim().length() == 0) {
            throw new IllegalArgumentException("O codigo do produto e obrigatorio.");
        }
        if (nome == null || nome.trim().length() == 0) {
            throw new IllegalArgumentException("O nome do produto e obrigatorio.");
        }
        if (precoCentavos <= 0) {
            throw new IllegalArgumentException("O preco deve ser maior que zero.");
        }
        if (estoque < 0) {
            throw new IllegalArgumentException("O estoque nao pode ser negativo.");
        }
        this.codigo = codigo;
        this.nome = nome;
        this.precoCentavos = precoCentavos;
        this.estoque = estoque;
    }

    public Produto(Produto outro) {
        this(outro.codigo, outro.nome, outro.precoCentavos, outro.estoque);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public int getPrecoCentavos() {
        return precoCentavos;
    }

    public int getEstoque() {
        return estoque;
    }

    public String getPrecoFormatado() {
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formato.format(precoCentavos / 100.0);
    }

    public void adicionarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (estoque > Integer.MAX_VALUE - quantidade) {
            throw new IllegalArgumentException("O estoque excede o limite suportado.");
        }
        estoque += quantidade;
    }

    public void retirarUnidade() {
        if (estoque <= 0) {
            throw new IllegalStateException("Nao ha estoque disponivel.");
        }
        estoque--;
    }
}
