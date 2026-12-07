package br.com.blocos.quebracabeca;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import br.com.blocos.quebracabeca.databinding.ActivityConfiguracoesBinding;

public class ConfiguracoesActivity extends AppCompatActivity {
    private ActivityConfiguracoesBinding binding;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConfiguracoesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.aplicar(binding.getRoot());

        prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);
        carregarValores();
        configurarAcoes();
    }

    private void carregarValores() {
        binding.edtApelido.setText(prefs.getString(Preferencias.CHAVE_APELIDO, ""));
        binding.swSons.setChecked(prefs.getBoolean(Preferencias.CHAVE_SONS, true));
        binding.swVibracao.setChecked(prefs.getBoolean(Preferencias.CHAVE_VIBRACAO, true));
    }

    private void configurarAcoes() {
        binding.btnVoltar.setOnClickListener(v -> finish());
        binding.btnSalvarApelido.setOnClickListener(v -> salvarApelido());

        // Os interruptores salvam na hora em que são tocados
        binding.swSons.setOnCheckedChangeListener((botao, ligado) ->
                prefs.edit().putBoolean(Preferencias.CHAVE_SONS, ligado).apply());
        binding.swVibracao.setOnCheckedChangeListener((botao, ligado) ->
                prefs.edit().putBoolean(Preferencias.CHAVE_VIBRACAO, ligado).apply());
    }

    private void salvarApelido() {
        String apelido = binding.edtApelido.getText().toString().trim();
        if (apelido.isEmpty()) {
            binding.edtApelido.setError(getString(R.string.apelido_vazio));
            binding.edtApelido.requestFocus();
            return;
        }
        prefs.edit().putString(Preferencias.CHAVE_APELIDO, apelido).apply();
        Toast.makeText(this, R.string.configuracoes_salvas, Toast.LENGTH_SHORT).show();
    }
}