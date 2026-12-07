package br.com.blocos.quebracabeca;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONException;
import org.json.JSONObject;

import br.com.blocos.quebracabeca.databinding.ActivityJogoBinding;
import br.com.blocos.quebracabeca.model.Peca;
import br.com.blocos.quebracabeca.rede.ApiClient;

import androidx.annotation.NonNull;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class JogoActivity extends AppCompatActivity {
    private static final String ID_ANUNCIO_TELA_CHEIA = "ca-app-pub-3940256099942544/1033173712";
    private static final String TAG = "JogoActivity";
    private static final int TAMANHO = 8;
    private static final int VAZIO = 0;
    private static final int BLOCO = 1;
    private static final int TAMANHO_BLOCO_PECA = 18; // em dp, tamanho do quadradinho na faixa de baixo
    private static final int MARGEM_BLOCO_PECA = 1;   // em dp
    private static final int PONTOS_POR_LINHA = 10;
    private ActivityJogoBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int[][] tabuleiro = new int[TAMANHO][TAMANHO];
    private final View[][] casas = new View[TAMANHO][TAMANHO];
    private final Peca[] pecas = new Peca[3];
    private int pecaSelecionada = -1;
    private int previaLinha = -1;
    private int previaColuna = -1;
    private int pontos = 0;
    private int recorde = 0;
    private long inicioPartida;
    private boolean partidaEncerrada = false;
    private InterstitialAd anuncioTelaCheia;

    // Sons e vibração
    private SoundPool efeitos;                     // sons curtos
    private int somEncaixe, somLinha, somCombo;
    private MediaPlayer somFim, somRecorde;        // sons longos
    private Vibrator vibrador;
    private boolean sonsLigados;
    private boolean vibracaoLigada;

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

        carregarRecorde();
        carregarConfiguracoes();
        criarSons();
        montarTabuleiro();
        gerarPecas();
        atualizarPlacar();
        configurarAcoes();
        carregarAnuncio();
        inicioPartida = System.currentTimeMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Relê as opções ao voltar da tela de Configurações
        carregarConfiguracoes();
    }

    private void configurarAcoes() {
        binding.btnVoltar.setOnClickListener(v -> confirmarDesistencia());
        binding.btnConfiguracoesJogo.setOnClickListener(v ->
                startActivity(new Intent(this, ConfiguracoesActivity.class)));

        // O botão "voltar" do próprio celular também pergunta antes de sair
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarDesistencia();
            }
        });
    }

    private void carregarRecorde() {
        SharedPreferences prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);
        recorde = prefs.getInt(Preferencias.CHAVE_RECORDE, 0);
    }

    private void salvarRecorde() {
        SharedPreferences prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);
        prefs.edit().putInt(Preferencias.CHAVE_RECORDE, recorde).apply();
    }

    // Lê as opções da tela de Configurações
    private void carregarConfiguracoes() {
        SharedPreferences prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);
        sonsLigados = prefs.getBoolean(Preferencias.CHAVE_SONS, true);
        vibracaoLigada = prefs.getBoolean(Preferencias.CHAVE_VIBRACAO, true);
        vibrador = getSystemService(Vibrator.class);
    }

    private void criarSons() {
        // Efeitos curtos: SoundPool carrega na memória e toca na hora
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        efeitos = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(atributos)
                .build();
        somEncaixe = efeitos.load(this, R.raw.som_encaixe, 1);
        somLinha = efeitos.load(this, R.raw.som_linha, 1);
        somCombo = efeitos.load(this, R.raw.som_combo, 1);

        // Sons longos: MediaPlayer, como na aula
        somFim = MediaPlayer.create(this, R.raw.som_fim);
        somRecorde = MediaPlayer.create(this, R.raw.som_recorde);
    }

    private void tocarEfeito(int som) {
        if (!sonsLigados || efeitos == null) {
            return;
        }
        efeitos.play(som, 1f, 1f, 1, 0, 1f);
    }

    private void tocar(MediaPlayer som) {
        Log.d(TAG, "tocar: sonsLigados=" + sonsLigados + ", somExiste=" + (som != null));
        if (!sonsLigados || som == null) {
            return;
        }
        if (som.isPlaying()) {
            som.pause();
        }
        som.seekTo(0);
        som.start();
    }

    private void vibrar(long milissegundos) {
        if (!vibracaoLigada || vibrador == null || !vibrador.hasVibrator()) {
            return;
        }
        VibrationEffect efeito = VibrationEffect.createOneShot(milissegundos, 255);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 ou mais novo: avisa que é vibração de mídia (jogo)
            vibrador.vibrate(efeito,
                    VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA));
        } else {
            // Android 9 a 12: avisa que é vibração de jogo
            vibrador.vibrate(efeito, new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .build());
        }
    }

    private void liberarSons() {
        if (efeitos != null) {
            efeitos.release();
            efeitos = null;
        }
        if (somFim != null) {
            somFim.release();
        }
        if (somRecorde != null) {
            somRecorde.release();
        }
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
        if (partidaEncerrada || pecas[indice] == null) {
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

        int removidas = limparLinhasEColunas();
        if (removidas > 0) {
            pontos += PONTOS_POR_LINHA * removidas * removidas;
            mostrarMensagemCombo(removidas);
            tocarEfeito(removidas >= 2 ? somCombo : somLinha);
            vibrar(removidas >= 2 ? 250 : 120);
        } else {
            tocarEfeito(somEncaixe);
            vibrar(40);
        }

        pecas[pecaSelecionada] = null;
        pecaSelecionada = -1;

        if (todasUsadas()) {
            gerarPecas();
        } else {
            desenharPecas();
        }
        atualizarPlacar();

        // Se nenhuma peça cabe mais, a partida acaba (espera 1 s para o jogador ver o tabuleiro)
        if (!algumaPecaCabe()) {
            partidaEncerrada = true;
            handler.postDelayed(() -> encerrarPartida(false), 1000);
        }
    }

    // Procura linhas e colunas cheias, apaga todas e devolve quantas foram
    private int limparLinhasEColunas() {
        boolean[] linhaCheia = new boolean[TAMANHO];
        boolean[] colunaCheia = new boolean[TAMANHO];
        int total = 0;

        for (int linha = 0; linha < TAMANHO; linha++) {
            boolean cheia = true;
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                if (tabuleiro[linha][coluna] == VAZIO) {
                    cheia = false;
                }
            }
            linhaCheia[linha] = cheia;
            if (cheia) {
                total++;
            }
        }

        for (int coluna = 0; coluna < TAMANHO; coluna++) {
            boolean cheia = true;
            for (int linha = 0; linha < TAMANHO; linha++) {
                if (tabuleiro[linha][coluna] == VAZIO) {
                    cheia = false;
                }
            }
            colunaCheia[coluna] = cheia;
            if (cheia) {
                total++;
            }
        }

        // Apaga depois de conferir tudo, para uma linha e uma coluna que se cruzam contarem as duas
        for (int linha = 0; linha < TAMANHO; linha++) {
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                if (linhaCheia[linha] || colunaCheia[coluna]) {
                    tabuleiro[linha][coluna] = VAZIO;
                    atualizarCasa(linha, coluna);
                }
            }
        }
        return total;
    }

    private void mostrarMensagemCombo(int removidas) {
        if (removidas < 2) {
            return;
        }
        int mensagem;
        if (removidas == 2) {
            mensagem = R.string.combo_otimo;
        } else if (removidas == 3) {
            mensagem = R.string.combo_excelente;
        } else if (removidas == 4) {
            mensagem = R.string.combo_incrivel;
        } else {
            mensagem = R.string.combo_espetacular;
        }

        binding.txtMensagem.setText(mensagem);
        binding.txtMensagem.setVisibility(View.VISIBLE);
        binding.txtMensagem.startAnimation(AnimationUtils.loadAnimation(this, R.anim.zoom_in));
        handler.postDelayed(this::esconderMensagem, 1500);
    }

    private void esconderMensagem() {
        Animation saida = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        saida.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) { }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.txtMensagem.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) { }
        });
        binding.txtMensagem.startAnimation(saida);
    }

    private boolean todasUsadas() {
        for (Peca peca : pecas) {
            if (peca != null) {
                return false;
            }
        }
        return true;
    }

    // Testa cada peça restante em cada casa do tabuleiro
    private boolean algumaPecaCabe() {
        for (Peca peca : pecas) {
            if (peca == null) {
                continue;
            }
            for (int linha = 0; linha < TAMANHO; linha++) {
                for (int coluna = 0; coluna < TAMANHO; coluna++) {
                    if (cabe(peca, linha, coluna)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void confirmarDesistencia() {
        if (partidaEncerrada) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.desistir_titulo)
                .setMessage(R.string.desistir_mensagem)
                .setPositiveButton(R.string.desistir, (dialog, botao) -> {
                    partidaEncerrada = true;
                    encerrarPartida(true);
                })
                .setNegativeButton(R.string.continuar_jogando, null)
                .show();
    }

    // desistiu = true quando o jogador saiu pela seta ou pelo voltar do celular
    private void encerrarPartida(boolean desistiu) {
        int duracao = (int) ((System.currentTimeMillis() - inicioPartida) / 1000);
        boolean novoRecorde = pontos > recorde;
        Log.d(TAG, "encerrarPartida chamado. novoRecorde=" + novoRecorde + ", desistiu=" + desistiu);
        if (!desistiu) {
            tocar(novoRecorde ? somRecorde : somFim);
            vibrar(500);
        }

        if (novoRecorde) {
            recorde = pontos;
            salvarRecorde();
            atualizarPlacar();
        }

        Log.d(TAG, "Fim de partida: pontos=" + pontos + ", duracao=" + duracao
                + "s, novoRecorde=" + novoRecorde);
        enviarPartida(duracao, novoRecorde);

        if (desistiu) {
            // Desistiu: registra a partida e volta para a tela inicial
            Toast.makeText(this, getString(R.string.partida_encerrada, pontos),
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            mostrarFimDeJogo(novoRecorde);
        }
    }

    // Manda a partida para o WebService (POST com JSON)
    private void enviarPartida(int duracao, boolean novoRecorde) {
        String apelido = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE)
                .getString(Preferencias.CHAVE_APELIDO, "");
        if (apelido.isEmpty()) {
            apelido = "Jogador";
        }

        try {
            JSONObject json = new JSONObject();
            json.put("jogador", apelido);
            json.put("grupo", ApiClient.GRUPO);
            json.put("pontuacao", pontos);
            json.put("duracao", duracao);
            json.put("novoRecorde", novoRecorde);

            ApiClient.post("jogadas.php", json.toString(), new ApiClient.Callback() {
                @Override
                public void onSuccess(String resposta) {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(JogoActivity.this, R.string.partida_enviada,
                            Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String mensagem) {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(JogoActivity.this, R.string.partida_nao_enviada,
                            Toast.LENGTH_LONG).show();
                }
            });
        } catch (JSONException erro) {
            Log.e(TAG, "Erro ao montar o JSON: " + erro.getMessage());
        }
    }

    private void mostrarFimDeJogo(boolean novoRecorde) {
        String mensagem = getString(R.string.fim_pontos, pontos);
        if (novoRecorde) {
            mensagem += "\n\n" + getString(R.string.fim_novo_recorde);
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.fim_titulo)
                .setMessage(mensagem)
                .setCancelable(false)
                .setPositiveButton(R.string.jogar_novamente, (dialog, botao) -> jogarNovamente())
                .setNegativeButton(R.string.voltar_inicio, (dialog, botao) -> finish())
                .show();
    }

    // Abre uma partida nova e fecha a atual, como no jogo da memória da Aula 13
    private void carregarAnuncio() {
        InterstitialAd.load(this, ID_ANUNCIO_TELA_CHEIA, new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd anuncio) {
                        anuncioTelaCheia = anuncio;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError erro) {
                        anuncioTelaCheia = null;
                    }
                });
    }

    private void jogarNovamente() {
        if (anuncioTelaCheia == null) {
            reiniciarPartida();
            return;
        }
        anuncioTelaCheia.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                reiniciarPartida();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError erro) {
                reiniciarPartida();
            }
        });
        anuncioTelaCheia.show(this);
    }

    private void reiniciarPartida() {
        startActivity(new Intent(this, JogoActivity.class));
        finish();
    }

    private void atualizarCasa(int linha, int coluna) {
        int cor = tabuleiro[linha][coluna] == VAZIO ? R.color.casa_vazia : R.color.bloco;
        casas[linha][coluna].setBackgroundColor(ContextCompat.getColor(this, cor));
    }

    private void atualizarPlacar() {
        binding.txtPontos.setText(getString(R.string.pontos, pontos));
        binding.txtRecorde.setText(getString(R.string.recorde, recorde));
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        liberarSons();
        super.onDestroy();
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }
}