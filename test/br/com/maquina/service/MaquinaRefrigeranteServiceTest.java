package br.com.maquina.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.EnumMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import br.com.maquina.model.Denominacao;
import br.com.maquina.model.ResultadoCompra;

public class MaquinaRefrigeranteServiceTest {
    private MaquinaRefrigeranteService maquina;

    @Before
    public void setUp() {
        maquina = new MaquinaRefrigeranteService();
    }

    @Test
    public void compraComTrocoAtualizaSeparadamenteOsCompartimentos() {
        maquina.adicionarDinheiroFundo(Denominacao.UM_REAL, 1);
        maquina.adicionarDinheiroFundo(Denominacao.CINQUENTA_CENTAVOS, 1);
        Map<Denominacao, Integer> pagamento = pagamento(Denominacao.DOIS_REAIS, 1);

        ResultadoCompra resultado = maquina.efetuarCompra("1", pagamento);

        assertTrue(resultado.isSucesso());
        assertEquals(50, resultado.getTrocoCentavos());
        assertEquals(Integer.valueOf(1),
                resultado.getQuantidadeTroco().get(Denominacao.CINQUENTA_CENTAVOS));
        assertEquals(100, maquina.getSaldoFundoTrocoCentavos());
        assertEquals(200, maquina.getSaldoDinheiroVendasCentavos());
        assertEquals(150, maquina.getTotalVendasCentavos());
        assertEquals(9, maquina.listarProdutos().get(0).getEstoque());
    }

    @Test
    public void compraFalhaSemAlterarEstadoQuandoTrocoExatoNaoExiste() {
        maquina.adicionarDinheiroFundo(Denominacao.DOIS_REAIS, 1);
        Map<Denominacao, Integer> pagamento = pagamento(Denominacao.CINCO_REAIS, 1);

        ResultadoCompra resultado = maquina.efetuarCompra("1", pagamento);

        assertFalse(resultado.isSucesso());
        assertEquals(200, maquina.getSaldoFundoTrocoCentavos());
        assertEquals(0, maquina.getSaldoDinheiroVendasCentavos());
        assertEquals(0, maquina.getTotalVendasCentavos());
        assertEquals(10, maquina.listarProdutos().get(0).getEstoque());
    }

    @Test
    public void encontraTrocoMesmoQuandoEscolhaGulosaNaoFuncionaria() {
        maquina.adicionarDinheiroFundo(Denominacao.CINCO_REAIS, 1);
        maquina.adicionarDinheiroFundo(Denominacao.DOIS_REAIS, 3);
        maquina.adicionarDinheiroFundo(Denominacao.CINQUENTA_CENTAVOS, 1);
        Map<Denominacao, Integer> pagamento = pagamento(Denominacao.DEZ_REAIS, 1);

        ResultadoCompra resultado = maquina.efetuarCompra("3", pagamento);

        assertTrue(resultado.isSucesso());
        assertEquals(650, resultado.getTrocoCentavos());
        assertEquals(Integer.valueOf(3),
                resultado.getQuantidadeTroco().get(Denominacao.DOIS_REAIS));
        assertEquals(Integer.valueOf(1),
                resultado.getQuantidadeTroco().get(Denominacao.CINQUENTA_CENTAVOS));
    }

    @Test
    public void rejeitaProdutoInexistenteEPagamentoInsuficiente() {
        Map<Denominacao, Integer> pagamento = pagamento(Denominacao.UM_REAL, 1);

        assertFalse(maquina.efetuarCompra("nao-existe", pagamento).isSucesso());
        assertFalse(maquina.efetuarCompra("1", pagamento).isSucesso());
        assertEquals(10, maquina.listarProdutos().get(0).getEstoque());
        assertEquals(0, maquina.getTotalVendasCentavos());
    }

    @Test
    public void relatorioMostraVendaEFundoDeTrocoSeparados() {
        maquina.adicionarDinheiroFundo(Denominacao.UM_REAL, 1);
        maquina.adicionarDinheiroFundo(Denominacao.CINQUENTA_CENTAVOS, 1);
        maquina.efetuarCompra("1", pagamento(Denominacao.DOIS_REAIS, 1));

        String relatorio = maquina.gerarRelatorioRenda();

        assertTrue(relatorio.indexOf("Total das vendas:") >= 0);
        assertTrue(relatorio.indexOf("Fundo de troco atual:") >= 0);
        assertEquals(150, maquina.getTotalVendasCentavos());
        assertEquals(100, maquina.getSaldoFundoTrocoCentavos());
    }

    private Map<Denominacao, Integer> pagamento(Denominacao denominacao,
            int quantidade) {
        Map<Denominacao, Integer> pagamento =
                new EnumMap<Denominacao, Integer>(Denominacao.class);
        pagamento.put(denominacao, Integer.valueOf(quantidade));
        return pagamento;
    }
}
