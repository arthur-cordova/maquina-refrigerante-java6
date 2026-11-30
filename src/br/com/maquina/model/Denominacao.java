package br.com.maquina.model;

public enum Denominacao {
    DEZ_REAIS(1000),
    CINCO_REAIS(500),
    DOIS_REAIS(200),
    UM_REAL(100),
    CINQUENTA_CENTAVOS(50);

    private final int valorCentavos;

    private Denominacao(int valorCentavos) {
        this.valorCentavos = valorCentavos;
    }

    public int getValorCentavos() {
        return valorCentavos;
    }
}
