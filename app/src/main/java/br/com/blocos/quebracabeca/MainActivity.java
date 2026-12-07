package br.com.blocos.quebracabeca;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import br.com.blocos.quebracabeca.databinding.ActivityMainBinding;
import com.google.android.gms.ads.MobileAds;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);

        // Na primeira vez ainda não tem perfil: abre a tela de perfil no lugar da inicial
        if (lerApelido().isEmpty()) {
            Intent i = new Intent(this, PerfilActivity.class);
            i.putExtra(PerfilActivity.EXTRA_PRIMEIRA_VEZ, true);
            startActivity(i);
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        MobileAds.initialize(this, status -> { });
        UiInsets.aplicar(binding.getRoot());
        configurarAcoes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding == null) {
            return;
        }
        // Atualiza quando volta de outra tela (recorde novo, perfil alterado)
        mostrarPerfil();
        mostrarRecorde();
    }

    private void configurarAcoes() {
        binding.btnClassico.setOnClickListener(v -> abrir(JogoActivity.class));
        binding.btnAventura.setOnClickListener(v ->
                Toast.makeText(this, R.string.em_breve, Toast.LENGTH_SHORT).show());
        binding.btnHistorico.setOnClickListener(v -> abrir(HistoricoActivity.class));
        binding.btnConfiguracoes.setOnClickListener(v -> abrir(ConfiguracoesActivity.class));
        // Tocar na foto abre o perfil para editar
        binding.imgFoto.setOnClickListener(v -> abrir(PerfilActivity.class));
    }

    private void abrir(Class<?> activity) {
        Intent i = new Intent(this, activity);
        startActivity(i);
    }

    private String lerApelido() {
        return prefs.getString(Preferencias.CHAVE_APELIDO, "");
    }

    private void mostrarPerfil() {
        binding.txtApelido.setText(getString(R.string.ola_apelido, lerApelido()));
        FotoPerfil.mostrar(FotoPerfil.fotoSalva(this), binding.imgFoto);
    }

    private void mostrarRecorde() {
        int recorde = prefs.getInt(Preferencias.CHAVE_RECORDE, 0);
        binding.txtRecorde.setText(getString(R.string.recorde_inicio, recorde));
    }
}
