package br.com.blocos.quebracabeca;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import br.com.blocos.quebracabeca.databinding.ActivityMainBinding;
import com.google.android.gms.ads.MobileAds;

public class MainActivity extends AppCompatActivity {
    private static final int TAMANHO_MAXIMO_APELIDO = 15;

    private ActivityMainBinding binding;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        MobileAds.initialize(this, status -> { });
        UiInsets.aplicar(binding.getRoot());

        prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);
        configurarAcoes();
        verificarApelido();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Atualiza quando volta de uma partida, para mostrar o recorde novo
        mostrarApelido();
        mostrarRecorde();
    }

    private void configurarAcoes() {
        binding.btnClassico.setOnClickListener(v -> abrir(JogoActivity.class));
        binding.btnAventura.setOnClickListener(v ->
                Toast.makeText(this, R.string.em_breve, Toast.LENGTH_SHORT).show());
        binding.btnHistorico.setOnClickListener(v -> abrir(HistoricoActivity.class));
        binding.btnConfiguracoes.setOnClickListener(v -> abrir(ConfiguracoesActivity.class));
    }

    private void abrir(Class<?> activity) {
        Intent i = new Intent(this, activity);
        startActivity(i);
    }

    // Na primeira vez, ainda não tem apelido salvo
    private void verificarApelido() {
        if (lerApelido().isEmpty()) {
            pedirApelido();
        }
    }

    private void pedirApelido() {
        EditText campo = new EditText(this);
        campo.setHint(R.string.apelido_dica);
        campo.setSingleLine(true);
        campo.setFilters(new InputFilter[]{new InputFilter.LengthFilter(TAMANHO_MAXIMO_APELIDO)});
        campo.setText(lerApelido());

        // Margem em volta do campo dentro da janela
        FrameLayout container = new FrameLayout(this);
        int margem = (int) (24 * getResources().getDisplayMetrics().density);
        container.setPadding(margem, 0, margem, 0);
        container.addView(campo);

        new AlertDialog.Builder(this)
                .setTitle(R.string.apelido_titulo)
                .setMessage(R.string.apelido_mensagem)
                .setView(container)
                .setCancelable(false)
                .setPositiveButton(R.string.salvar, (dialog, botao) -> {
                    String apelido = campo.getText().toString().trim();
                    if (apelido.isEmpty()) {
                        Toast.makeText(this, R.string.apelido_vazio, Toast.LENGTH_SHORT).show();
                        pedirApelido();
                        return;
                    }
                    prefs.edit().putString(Preferencias.CHAVE_APELIDO, apelido).apply();
                    mostrarApelido();
                })
                .show();
    }

    private String lerApelido() {
        return prefs.getString(Preferencias.CHAVE_APELIDO, "");
    }

    private void mostrarApelido() {
        String apelido = lerApelido();
        if (!apelido.isEmpty()) {
            binding.txtApelido.setText(getString(R.string.ola_apelido, apelido));
        }
    }

    private void mostrarRecorde() {
        int recorde = prefs.getInt(Preferencias.CHAVE_RECORDE, 0);
        binding.txtRecorde.setText(getString(R.string.recorde_inicio, recorde));
    }
}