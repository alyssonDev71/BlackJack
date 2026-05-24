package blackjack;
import java.util.Random;
import java.util.Scanner;

public class BlackJack {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String[] valoresCartas = {"A","2","3","4","5","6","7","8","9","10","J","Q","K"};
        int[]    pontosCartas  = { 1,  2,  3,  4,  5,  6,  7,  8,  9,  10, 10, 10, 10};
        String[] valoresNaipes = {"Copas","Espadas","Ouros","Paus"};

        String[][] pilhaCompra = new String[52][2];
        String[][] usuario     = new String[13][2];
        String[][] computador  = new String[13][2];

        int somaUsuario    = 0;
        int somaComputador = 0;
        int placarUsuario    = 0;
        int placarComputador = 0;

        System.out.println("Digite o numero de rodadas: ");
        int rodadas = input.nextInt();

        Random rand = new Random();

        for (int i = 0; i < rodadas; i++) {
            System.out.println("\n----------//----------");
            System.out.println("Rodada " + (i + 1));

            somaUsuario    = 0;
            somaComputador = 0;

            // conta quantas cartas cada jogador tem na mão
            int qtdUsuario    = 0;
            int qtdComputador = 0;

            // monta as 52 cartas na pilha
            int posicaoPilha = 0;
            for (int c = 0; c < 13; c++) {
                for (int n = 0; n < 4; n++) {
                    pilhaCompra[posicaoPilha][0] = valoresCartas[c];
                    pilhaCompra[posicaoPilha][1] = valoresNaipes[n];
                    posicaoPilha++;
                }
            }

            // embaralha (Fisher-Yates)
            for (int k = 51; k > 0; k--) {
                int j = rand.nextInt(k + 1);
                String[] temp  = pilhaCompra[k];
                pilhaCompra[k] = pilhaCompra[j];
                pilhaCompra[j] = temp;
            }

            // exibe a pilha após embaralhar
            System.out.println("\nPilha de compra:");
            for (int x = 0; x < 52; x++) {
                System.out.println("  " + (x+1) + ". " + pilhaCompra[x][0] + " de " + pilhaCompra[x][1]);
            }

            // topo controla qual é a próxima carta da pilha
            int topo = 0;

            // distribui 2 cartas ao usuario
            for (int j = 0; j < 2; j++) {
                usuario[j][0] = pilhaCompra[topo][0];
                usuario[j][1] = pilhaCompra[topo][1];
                topo++;
                qtdUsuario++;
            }

            // distribui 2 cartas ao computador
            for (int j = 0; j < 2; j++) {
                computador[j][0] = pilhaCompra[topo][0];
                computador[j][1] = pilhaCompra[topo][1];
                topo++;
                qtdComputador++;
            }

            // exibe as 2 cartas do usuario (ambas visíveis)
            System.out.println("\nCartas do Usuario:");
            for (int j = 0; j < qtdUsuario; j++) {
                String carta = usuario[j][0];
                String naipe = usuario[j][1];
                int pontos = buscarPontos(carta, valoresCartas, pontosCartas);
                somaUsuario += pontos;
                System.out.println("  " + carta + " de " + naipe + " (vale " + pontos + ")");
            }
            System.out.println("  Total: " + somaUsuario);

            // exibe cartas do computador: primeira visível, segunda com X
            System.out.println("\nCartas da Maquina:");
            String cartaVis  = computador[0][0];
            String naipeVis  = computador[0][1];
            int pontosVis = buscarPontos(cartaVis, valoresCartas, pontosCartas);
            somaComputador += pontosVis;
            System.out.println("  " + cartaVis + " de " + naipeVis + " (vale " + pontosVis + ")");
            System.out.println("  X  (carta oculta)"); // segunda carta escondida

            System.out.println("========================================="); 
            System.out.println("       TURNO DO USUARIO — pedir ou parar     ");    
            System.out.println("========================================="); 
            String escolha = "";
            while (somaUsuario < 21) {
                System.out.println("\nDeseja comprar uma carta? (s/n): ");
                escolha = input.next();

                if (escolha.equals("n")) {
                    break; // usuario decidiu parar
                }

                // compra carta do topo da pilha
                usuario[qtdUsuario][0] = pilhaCompra[topo][0];
                usuario[qtdUsuario][1] = pilhaCompra[topo][1];
                topo++;

                String novaCarta = usuario[qtdUsuario][0];
                String novoNaipe = usuario[qtdUsuario][1];
                int novosPontos  = buscarPontos(novaCarta, valoresCartas, pontosCartas);

                qtdUsuario++;
                somaUsuario += novosPontos; // atualiza soma do usuario

                System.out.println("  Carta comprada: " + novaCarta + " de " + novoNaipe + " (vale " + novosPontos + ")");
                System.out.println("  Total: " + somaUsuario);

                if (somaUsuario > 21) {
                    System.out.println("  Passou de 21! Voce perdeu a rodada.");
                    break;
                }
            }

            // =========================================
            // VERIFICA SE USUARIO ESTOUROU
            // =========================================
            if (somaUsuario > 21) {
                // computador vence direto, sem jogar
                System.out.println("\nMaquina venceu a rodada!");
                placarComputador++;

            } else {
                // Revela a carta oculta do computador
                String cartaOculta  = computador[1][0];
                String naipeOculto  = computador[1][1];
                int pontosOcultos   = buscarPontos(cartaOculta, valoresCartas, pontosCartas);
                somaComputador += pontosOcultos;

                System.out.println("\nCarta oculta da Maquina revelada:");
                System.out.println("  " + cartaOculta + " de " + naipeOculto + " (vale " + pontosOcultos + ")");
                System.out.println("  Total Maquina: " + somaComputador);

                // =========================================
                // TURNO DO COMPUTADOR — compra se <= 16
                // =========================================
                System.out.println("\nTurno da Maquina:");
                while (somaComputador <= 16) {
                    computador[qtdComputador][0] = pilhaCompra[topo][0];
                    computador[qtdComputador][1] = pilhaCompra[topo][1];
                    topo++;

                    String novaCarta = computador[qtdComputador][0];
                    String novoNaipe = computador[qtdComputador][1];
                    int novosPontos  = buscarPontos(novaCarta, valoresCartas, pontosCartas);

                    qtdComputador++;
                    somaComputador += novosPontos;

                    System.out.println("  Maquina comprou: " + novaCarta + " de " + novoNaipe + " (vale " + novosPontos + ")");
                    System.out.println("  Total Maquina: " + somaComputador);
                }

                // =========================================
                // RESULTADO FINAL DA RODADA
                // =========================================
                System.out.println("\nResultado da rodada:");
                System.out.println("  Usuario: " + somaUsuario + " | Maquina: " + somaComputador);

                boolean computadorEstourou = somaComputador > 21;
                boolean usuarioMaisПерто   = somaUsuario > somaComputador;

                if (computadorEstourou || usuarioMaisПерто) {
                    System.out.println("  Usuario venceu!");
                    placarUsuario++;
                } else if (somaComputador > somaUsuario) {
                    System.out.println("  Maquina venceu!");
                    placarComputador++;
                } else {
                    System.out.println("  Empate! Nenhum ponto assinalado.");
                }
            }
        }

        // Placar final
        System.out.println("\n========== FIM ==========");
        System.out.println("  Usuario:  " + placarUsuario + " vitoria(s)");
        System.out.println("  Maquina:  " + placarComputador + " vitoria(s)");

        if (placarUsuario > placarComputador)
            System.out.println("VENCEDOR GERAL: Usuario!");
        else if (placarComputador > placarUsuario)
            System.out.println("VENCEDOR GERAL: Maquina!");
        else
            System.out.println("EMPATE GERAL!");
    }

    static int buscarPontos(String carta, String[] valoresCartas, int[] pontosCartas) {
        for (int i = 0; i < valoresCartas.length; i++) {
            if (valoresCartas[i].equals(carta)) {
                return pontosCartas[i];
            }
        }
        return 0;
    }
}