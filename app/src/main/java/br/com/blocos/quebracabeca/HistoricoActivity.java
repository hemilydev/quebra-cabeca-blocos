package br.com.blocos.quebracabeca;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.com.blocos.quebracabeca.adapter.JogadaAdapter;
import br.com.blocos.quebracabeca.databinding.ActivityHistoricoBinding;
import br.com.blocos.quebracabeca.model.Jogada;
import br.com.blocos.quebracabeca.rede.ApiClient;
import com.google.android.gms.ads.AdRequest;

public class HistoricoActivity extends AppCompatActivity {
    private static final int QUANTIDADE = 10;
    private static final int LIMITE_PARA_RANKING = 500; // busca várias para achar as maiores

    private ActivityHistoricoBinding binding;
    private JogadaAdapter adapter;
    private boolean mostrandoTop = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoricoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.aplicar(binding.getRoot());
        binding.adBanner.loadAd(new AdRequest.Builder().build());

        configurarLista();
        configurarAcoes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void configurarLista() {
        adapter = new JogadaAdapter(new ArrayList<>());
        binding.listaJogadas.setLayoutManager(new LinearLayoutManager(this));
        binding.listaJogadas.setAdapter(adapter);
    }

    private void configurarAcoes() {
        binding.btnVoltar.setOnClickListener(v -> finish());
        binding.btnUltimas.setOnClickListener(v -> {
            mostrandoTop = false;
            carregar();
        });
        binding.btnTop.setOnClickListener(v -> {
            mostrandoTop = true;
            carregar();
        });
        binding.btnTentarNovamente.setOnClickListener(v -> carregar());
    }

    private void carregar() {
        marcarBotoes();
        ocupado(true);

        Map<String, String> parametros = new LinkedHashMap<>();
        parametros.put("grupo", ApiClient.GRUPO);
        parametros.put("limite", String.valueOf(mostrandoTop ? LIMITE_PARA_RANKING : QUANTIDADE));

        ApiClient.get("jogadas.php", parametros, new ApiClient.Callback() {
            @Override
            public void onSuccess(String resposta) {
                if (isFinishing() || isDestroyed()) return;
                ocupado(false);
                try {
                    mostrarJogadas(lerJogadas(resposta));
                } catch (JSONException erro) {
                    mostrarErro();
                }
            }

            @Override
            public void onError(String mensagem) {
                if (isFinishing() || isDestroyed()) return;
                ocupado(false);
                mostrarErro();
            }
        });
    }

    // Transforma o JSON do servidor em uma lista de Jogada
    private List<Jogada> lerJogadas(String resposta) throws JSONException {
        JSONObject json = new JSONObject(resposta);
        if (!json.optBoolean("sucesso", false)) {
            throw new JSONException("Resposta sem sucesso");
        }

        JSONArray array = json.getJSONArray("jogadas");
        List<Jogada> jogadas = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.getJSONObject(i);
            jogadas.add(new Jogada(
                    item.optInt("id"),
                    item.optString("jogador"),
                    item.optString("data"),
                    item.optInt("pontuacao"),
                    item.optInt("duracao")));
        }
        return jogadas;
    }

    private void mostrarJogadas(List<Jogada> jogadas) {
        if (mostrandoTop) {
            // O servidor não ordena por pontos: ordena aqui, da maior para a menor
            Collections.sort(jogadas, (a, b) -> Integer.compare(b.getPontuacao(), a.getPontuacao()));
            if (jogadas.size() > QUANTIDADE) {
                jogadas = new ArrayList<>(jogadas.subList(0, QUANTIDADE));
            }
        }

        adapter.atualizarLista(jogadas, mostrandoTop);

        if (jogadas.isEmpty()) {
            binding.txtMensagem.setText(R.string.historico_vazio);
            binding.btnTentarNovamente.setVisibility(View.GONE);
            binding.layoutMensagem.setVisibility(View.VISIBLE);
        } else {
            binding.layoutMensagem.setVisibility(View.GONE);
        }
    }

    private void mostrarErro() {
        adapter.atualizarLista(new ArrayList<>(), false);
        binding.txtMensagem.setText(R.string.historico_erro);
        binding.btnTentarNovamente.setVisibility(View.VISIBLE);
        binding.layoutMensagem.setVisibility(View.VISIBLE);
    }

    // Mostra o carregando e trava os botões enquanto espera o servidor
    private void ocupado(boolean ocupado) {
        binding.progresso.setVisibility(ocupado ? View.VISIBLE : View.GONE);
        binding.btnUltimas.setEnabled(!ocupado);
        binding.btnTop.setEnabled(!ocupado);
        if (ocupado) {
            binding.layoutMensagem.setVisibility(View.GONE);
        }
    }

    // Destaca o botão do modo que está aparecendo
    private void marcarBotoes() {
        pintarBotao(binding.btnUltimas, !mostrandoTop);
        pintarBotao(binding.btnTop, mostrandoTop);
    }

    private void pintarBotao(Button botao, boolean ativo) {
        int fundo = ativo ? R.color.tabuleiro : R.color.area_pecas;
        int texto = ativo ? R.color.white : R.color.ink;
        botao.setBackgroundTintList(ContextCompat.getColorStateList(this, fundo));
        botao.setTextColor(ContextCompat.getColor(this, texto));
    }
}