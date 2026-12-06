package br.com.blocos.quebracabeca;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import br.com.blocos.quebracabeca.databinding.ActivityJogoBinding;
import br.com.blocos.quebracabeca.model.Peca;

public class JogoActivity extends AppCompatActivity {
    private static final int TAMANHO = 8;
    private static final int VAZIO = 0;
    private static final int BLOCO = 1;
    private static final int TAMANHO_BLOCO_PECA = 18; // em dp, tamanho do quadradinho na faixa de baixo
    private static final int MARGEM_BLOCO_PECA = 1;   // em dp

    private ActivityJogoBinding binding;
    private final int[][] tabuleiro = new int[TAMANHO][TAMANHO];
    private final View[][] casas = new View[TAMANHO][TAMANHO];
    private final Peca[] pecas = new Peca[3];
    private int pecaSelecionada = -1;
    private int previaLinha = -1;
    private int previaColuna = -1;
    private int pontos = 0;
    private int recorde = 0;

    // Posição do dedo e do centro da peça quando o arraste começou
    private float toqueInicialX;
    private float toqueInicialY;
    private float centroInicialX;
    private float centroInicialY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityJogoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.aplicar(binding.getRoot());

        // Deixa a peça aparecer fora da faixa de baixo enquanto é arrastada
        binding.getRoot().setClipChildren(false);
        binding.layoutPecas.setClipChildren(false);

        montarTabuleiro();
        gerarPecas();
        atualizarPlacar();
    }

    private void montarTabuleiro() {
        int margem = dp(2);

        for (int linha = 0; linha < TAMANHO; linha++) {
            LinearLayout layoutLinha = new LinearLayout(this);
            layoutLinha.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams paramsLinha = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            binding.layoutTabuleiro.addView(layoutLinha, paramsLinha);

            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                View casa = new View(this);
                LinearLayout.LayoutParams paramsCasa = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                paramsCasa.setMargins(margem, margem, margem, margem);

                layoutLinha.addView(casa, paramsCasa);
                casas[linha][coluna] = casa;
                atualizarCasa(linha, coluna);
            }
        }
    }

    private void gerarPecas() {
        for (int i = 0; i < pecas.length; i++) {
            pecas[i] = Peca.sortear();
        }
        pecaSelecionada = -1;
        desenharPecas();
    }

    private void desenharPecas() {
        binding.layoutPecas.removeAllViews();
        int tamanhoBloco = dp(TAMANHO_BLOCO_PECA);
        int margem = dp(MARGEM_BLOCO_PECA);

        for (int i = 0; i < pecas.length; i++) {
            LinearLayout espaco = new LinearLayout(this);
            espaco.setOrientation(LinearLayout.VERTICAL);
            espaco.setGravity(Gravity.CENTER);
            espaco.setClipChildren(false);
            final int indice = i;
            espaco.setOnTouchListener((v, evento) -> arrastarPeca(v, indice, evento));

            LinearLayout.LayoutParams paramsEspaco = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            binding.layoutPecas.addView(espaco, paramsEspaco);

            Peca peca = pecas[i];
            if (peca == null) {
                continue;
            }

            for (int l = 0; l < peca.getLinhas(); l++) {
                LinearLayout linhaPeca = new LinearLayout(this);
                linhaPeca.setOrientation(LinearLayout.HORIZONTAL);

                for (int c = 0; c < peca.getColunas(); c++) {
                    View bloco = new View(this);
                    LinearLayout.LayoutParams paramsBloco =
                            new LinearLayout.LayoutParams(tamanhoBloco, tamanhoBloco);
                    paramsBloco.setMargins(margem, margem, margem, margem);
                    if (peca.temBloco(l, c)) {
                        bloco.setBackgroundColor(ContextCompat.getColor(this, R.color.bloco));
                    } else {
                        bloco.setBackgroundColor(Color.TRANSPARENT);
                    }
                    linhaPeca.addView(bloco, paramsBloco);
                }
                LinearLayout.LayoutParams paramsLinhaPeca = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                espaco.addView(linhaPeca, paramsLinhaPeca);
            }
        }
    }

    // Recebe os eventos do dedo sobre uma das 3 peças
    private boolean arrastarPeca(View espaco, int indice, MotionEvent evento) {
        if (pecas[indice] == null) {
            return false;
        }

        int acao = evento.getActionMasked();

        // Movimento e soltura só valem para a peça que está sendo arrastada
        if (acao != MotionEvent.ACTION_DOWN && pecaSelecionada != indice) {
            return false;
        }

        switch (acao) {
            case MotionEvent.ACTION_DOWN:
                // Encostou: guarda onde o dedo e a peça estavam
                pecaSelecionada = indice;
                toqueInicialX = evento.getRawX();
                toqueInicialY = evento.getRawY();

                int[] posicao = new int[2];
                espaco.getLocationOnScreen(posicao);
                centroInicialX = posicao[0] + espaco.getWidth() / 2f;
                centroInicialY = posicao[1] + espaco.getHeight() / 2f;

                // Aumenta a peça até o tamanho das casas do tabuleiro
                float tamanhoCasa = (float) binding.layoutTabuleiro.getWidth() / TAMANHO;
                float escala = tamanhoCasa / dp(TAMANHO_BLOCO_PECA + 2 * MARGEM_BLOCO_PECA);
                espaco.setScaleX(escala);
                espaco.setScaleY(escala);
                espaco.setAlpha(0.7f);
                return true;

            case MotionEvent.ACTION_MOVE:
                // Movendo: a peça acompanha o dedo
                float deslocamentoX = evento.getRawX() - toqueInicialX;
                float deslocamentoY = evento.getRawY() - toqueInicialY;
                espaco.setTranslationX(deslocamentoX);
                espaco.setTranslationY(deslocamentoY);

                // A prévia aparece embaixo do centro da peça
                atualizarPrevia(centroInicialX + deslocamentoX, centroInicialY + deslocamentoY);
                return true;

            case MotionEvent.ACTION_UP:
                // Soltou: coloca a peça se houver prévia, senão ela volta
                espaco.performClick();
                if (previaLinha != -1) {
                    Peca peca = pecas[pecaSelecionada];
                    int linha = previaLinha;
                    int coluna = previaColuna;
                    // post: espera o toque terminar antes de redesenhar as peças
                    espaco.post(() -> colocarPeca(peca, linha, coluna));
                } else {
                    espaco.post(this::cancelarArraste);
                }
                return true;

            case MotionEvent.ACTION_CANCEL:
                espaco.post(this::cancelarArraste);
                return true;
        }
        return false;
    }

    // Descobre sobre qual casa do tabuleiro está o centro da peça
    private void atualizarPrevia(float centroX, float centroY) {
        int[] posicaoTabuleiro = new int[2];
        binding.layoutTabuleiro.getLocationOnScreen(posicaoTabuleiro);

        float x = centroX - posicaoTabuleiro[0];
        float y = centroY - posicaoTabuleiro[1];
        float tamanhoCasa = (float) binding.layoutTabuleiro.getWidth() / TAMANHO;

        Peca peca = pecas[pecaSelecionada];
        // Canto de cima, à esquerda, da peça a partir do centro dela
        int inicioColuna = Math.round(x / tamanhoCasa - peca.getColunas() / 2f);
        int inicioLinha = Math.round(y / tamanhoCasa - peca.getLinhas() / 2f);

        if (inicioLinha == previaLinha && inicioColuna == previaColuna) {
            return; // continua no mesmo lugar, não precisa repintar
        }

        if (cabe(peca, inicioLinha, inicioColuna)) {
            mostrarPrevia(peca, inicioLinha, inicioColuna);
        } else {
            limparPrevia();
        }
    }

    // Confere se todos os quadradinhos da peça caem em casas vazias dentro do tabuleiro
    private boolean cabe(Peca peca, int linha, int coluna) {
        for (int l = 0; l < peca.getLinhas(); l++) {
            for (int c = 0; c < peca.getColunas(); c++) {
                if (!peca.temBloco(l, c)) {
                    continue;
                }
                int linhaTabuleiro = linha + l;
                int colunaTabuleiro = coluna + c;
                if (linhaTabuleiro < 0 || colunaTabuleiro < 0
                        || linhaTabuleiro >= TAMANHO || colunaTabuleiro >= TAMANHO) {
                    return false;
                }
                if (tabuleiro[linhaTabuleiro][colunaTabuleiro] != VAZIO) {
                    return false;
                }
            }
        }
        return true;
    }

    // Pinta onde a peça vai ficar, sem colocar ainda
    private void mostrarPrevia(Peca peca, int linha, int coluna) {
        limparPrevia();
        for (int l = 0; l < peca.getLinhas(); l++) {
            for (int c = 0; c < peca.getColunas(); c++) {
                if (peca.temBloco(l, c)) {
                    casas[linha + l][coluna + c].setBackgroundColor(
                            ContextCompat.getColor(this, R.color.previa));
                }
            }
        }
        previaLinha = linha;
        previaColuna = coluna;
    }

    // Volta todas as casas para a cor real
    private void limparPrevia() {
        for (int linha = 0; linha < TAMANHO; linha++) {
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                atualizarCasa(linha, coluna);
            }
        }
        previaLinha = -1;
        previaColuna = -1;
    }

    private void cancelarArraste() {
        limparPrevia();
        pecaSelecionada = -1;
        desenharPecas();
    }

    private void colocarPeca(Peca peca, int linha, int coluna) {
        limparPrevia();
        for (int l = 0; l < peca.getLinhas(); l++) {
            for (int c = 0; c < peca.getColunas(); c++) {
                if (peca.temBloco(l, c)) {
                    tabuleiro[linha + l][coluna + c] = BLOCO;
                    atualizarCasa(linha + l, coluna + c);
                }
            }
        }

        pontos += peca.getQuantidadeBlocos();
        pecas[pecaSelecionada] = null;
        pecaSelecionada = -1;

        if (todasUsadas()) {
            gerarPecas();
        } else {
            desenharPecas();
        }
        atualizarPlacar();
    }

    private boolean todasUsadas() {
        for (Peca peca : pecas) {
            if (peca != null) {
                return false;
            }
        }
        return true;
    }

    private void atualizarCasa(int linha, int coluna) {
        int cor = tabuleiro[linha][coluna] == VAZIO ? R.color.casa_vazia : R.color.bloco;
        casas[linha][coluna].setBackgroundColor(ContextCompat.getColor(this, cor));
    }

    private void atualizarPlacar() {
        binding.txtPontos.setText(getString(R.string.pontos, pontos));
        binding.txtRecorde.setText(getString(R.string.recorde, recorde));
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }
}