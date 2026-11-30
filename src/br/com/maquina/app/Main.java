package br.com.maquina.app;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import br.com.maquina.model.Denominacao;
import br.com.maquina.model.Produto;
import br.com.maquina.model.ResultadoCompra;
import br.com.maquina.service.MaquinaRefrigeranteService;

public class Main {
    public static void main(String[] args) {
        MaquinaRefrigeranteService maquina = new MaquinaRefrigeranteService();
        Scanner scanner = new Scanner(System.in);
        boolean executando = true;

        while (executando) {
            System.out.println("\n1 - Listar produtos");
            System.out.println("2 - Comprar");
            System.out.println("3 - Adicionar dinheiro ao fundo de troco");
            System.out.println("4 - Reabastecer produto");
            System.out.println("5 - Relatorio de renda");
            System.out.println("0 - Sair");
            System.out.print("Opcao: ");
            int opcao = lerInteiro(scanner);

            if (opcao == 1) {
                List<Produto> produtos = maquina.listarProdutos();
                for (Produto produto : produtos) {
                    System.out.println(produto.getCodigo() + " - " + produto.getNome()
                            + " - " + produto.getPrecoFormatado() + " - estoque: "
                            + produto.getEstoque());
                }
            } else if (opcao == 2) {
                System.out.print("Codigo do produto: ");
                String codigo = scanner.nextLine();
                Map<Denominacao, Integer> pagamento =
                        new EnumMap<Denominacao, Integer>(Denominacao.class);
                for (Denominacao denominacao : Denominacao.values()) {
                    System.out.print("Quantidade de " + tipoDinheiro(denominacao)
                            + " de " + formatarDenominacao(denominacao) + ": ");
                    int quantidade = lerInteiro(scanner);
                    if (quantidade > 0) {
                        pagamento.put(denominacao, Integer.valueOf(quantidade));
                    }
                }
                ResultadoCompra resultado = maquina.efetuarCompra(codigo, pagamento);
                System.out.println(resultado.getMensagem());
                if (resultado.isSucesso()) {
                    System.out.println("Troco: " + resultado.getTrocoFormatado());
                    System.out.println("Moedas/cedulas devolvidas: "
                            + resultado.getQuantidadeTroco());
                }
            } else if (opcao == 3) {
                Denominacao denominacao = escolherDenominacao(scanner);
                System.out.print("Quantidade: ");
                maquina.adicionarDinheiroFundo(denominacao, lerInteiro(scanner));
            } else if (opcao == 4) {
                System.out.print("Codigo do produto: ");
                String codigo = scanner.nextLine();
                System.out.print("Quantidade: ");
                maquina.reabastecerEstoque(codigo, lerInteiro(scanner));
            } else if (opcao == 5) {
                System.out.println(maquina.gerarRelatorioRenda());
            } else if (opcao == 0) {
                executando = false;
            } else {
                System.out.println("Opcao invalida.");
            }
        }
        scanner.close();
    }

    private static Denominacao escolherDenominacao(Scanner scanner) {
        Denominacao[] denominacoes = Denominacao.values();
        for (int i = 0; i < denominacoes.length; i++) {
            System.out.println((i + 1) + " - " + tipoDinheiro(denominacoes[i])
                    + " de " + formatarDenominacao(denominacoes[i]));
        }
        System.out.print("Tipo de moeda/cedula: ");
        int opcao = lerInteiro(scanner);
        if (opcao < 1 || opcao > denominacoes.length) {
            throw new IllegalArgumentException("Opcao de denominacao invalida.");
        }
        return denominacoes[opcao - 1];
    }

    private static String tipoDinheiro(Denominacao denominacao) {
        if (denominacao.getValorCentavos() >= 200) {
            return "cedula";
        }
        return "moeda";
    }

    private static String formatarDenominacao(Denominacao denominacao) {
        int valorCentavos = denominacao.getValorCentavos();
        int reais = valorCentavos / 100;
        int centavos = valorCentavos % 100;
        return "R$ " + reais + "," + (centavos < 10 ? "0" : "") + centavos;
    }

    private static int lerInteiro(Scanner scanner) {
        String entrada = scanner.nextLine();
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException erro) {
            return -1;
        }
    }
}
