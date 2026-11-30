package br.com.maquina.model;

import java.text.NumberFormat;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class ResultadoCompra {
    private final boolean sucesso;
    private final String mensagem;
    private final int trocoCentavos;
    private final Map<Denominacao, Integer> quantidadeTroco;

    public ResultadoCompra(boolean sucesso, String mensagem, int trocoCentavos,
            Map<Denominacao, Integer> quantidadeTroco) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
        this.trocoCentavos = trocoCentavos;
        this.quantidadeTroco = new EnumMap<Denominacao, Integer>(Denominacao.class);
        if (quantidadeTroco != null) {
            this.quantidadeTroco.putAll(quantidadeTroco);
        }
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public String getMensagem() {
        return mensagem;
    }

    public int getTrocoCentavos() {
        return trocoCentavos;
    }

    public String getTrocoFormatado() {
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formato.format(trocoCentavos / 100.0);
    }

    public Map<Denominacao, Integer> getQuantidadeTroco() {
        return Collections.unmodifiableMap(quantidadeTroco);
    }
}
