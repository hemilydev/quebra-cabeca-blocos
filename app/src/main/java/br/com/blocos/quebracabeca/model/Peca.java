package br.com.blocos.quebracabeca.model;

import java.util.Random;

public class Peca {
    private static final int[][][] FORMATOS = {
            {{1}},                          // quadradinho
            {{1, 1}},                       // dupla deitada
            {{1}, {1}},                     // dupla em pé
            {{1, 1, 1}},                    // linha de 3
            {{1}, {1}, {1}},                // coluna de 3
            {{1, 1, 1, 1}},                 // linha de 4
            {{1}, {1}, {1}, {1}},           // coluna de 4
            {{1, 1, 1, 1, 1}},              // linha de 5
            {{1}, {1}, {1}, {1}, {1}},      // coluna de 5
            {{1, 1}, {1, 1}},               // quadrado 2x2
            {{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, // quadrado 3x3
            {{1, 0}, {1, 0}, {1, 1}},       // L
            {{0, 1}, {0, 1}, {1, 1}},       // L invertido
            {{1, 1, 1}, {1, 0, 0}},         // L deitado
            {{1, 1}, {1, 0}},               // cantinho
            {{1, 1}, {0, 1}},               // cantinho invertido
            {{1, 1, 1}, {0, 1, 0}},         // T
            {{0, 1, 1}, {1, 1, 0}},         // S
            {{1, 1, 0}, {0, 1, 1}}          // Z
    };

    private static final Random random = new Random();

    private final int[][] formato;

    public Peca(int[][] formato) {
        this.formato = formato;
    }

    public static Peca sortear() {
        return new Peca(FORMATOS[random.nextInt(FORMATOS.length)]);
    }

    public int getLinhas() {
        return formato.length;
    }

    public int getColunas() {
        return formato[0].length;
    }

    public boolean temBloco(int linha, int coluna) {
        return formato[linha][coluna] == 1;
    }

    public int getQuantidadeBlocos() {
        int total = 0;
        for (int[] linha : formato) {
            for (int valor : linha) {
                total += valor;
            }
        }
        return total;
    }
}