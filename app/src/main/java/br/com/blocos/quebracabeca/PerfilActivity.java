package br.com.blocos.quebracabeca;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import br.com.blocos.quebracabeca.databinding.ActivityPerfilBinding;

// Tela de perfil: apelido + foto tirada com a câmera.
// Abre sozinha na primeira vez que o jogo é aberto e depois pelas Configurações.
public class PerfilActivity extends AppCompatActivity {
    public static final String EXTRA_PRIMEIRA_VEZ = "primeira_vez";
    private static final String ESTADO_FOTO_NOVA = "foto_nova";

    private ActivityPerfilBinding binding;
    private SharedPreferences prefs;
    private boolean primeiraVez;
    private boolean temFotoNova;

    // Abre o app de câmera, que grava a foto direto no arquivo que passamos
    private final ActivityResultLauncher<Uri> tirarFoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), deuCerto -> {
                // Alguns apps de câmera deixam o arquivo vazio quando o jogador cancela
                temFotoNova = FotoPerfil.fotoNova(this).length() > 0;
                mostrarFoto();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPerfilBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.aplicar(binding.getRoot());

        prefs = getSharedPreferences(Preferencias.ARQUIVO, MODE_PRIVATE);
        primeiraVez = getIntent().getBooleanExtra(EXTRA_PRIMEIRA_VEZ, false);

        if (savedInstanceState == null) {
            // Começa sem foto nova pendente
            FotoPerfil.descartarFotoNova(this);
            binding.edtApelido.setText(prefs.getString(Preferencias.CHAVE_APELIDO, ""));
        } else {
            // A tela pode ser recriada enquanto a câmera está aberta
            temFotoNova = savedInstanceState.getBoolean(ESTADO_FOTO_NOVA, false);
        }

        configurarTextos();
        configurarAcoes();
        mostrarFoto();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(ESTADO_FOTO_NOVA, temFotoNova);
    }

    private void configurarTextos() {
        if (primeiraVez) {
            binding.txtTituloPerfil.setText(R.string.perfil_titulo_novo);
            binding.txtSubtituloPerfil.setText(R.string.perfil_subtitulo_novo);
            binding.btnSalvarPerfil.setText(R.string.perfil_comecar);
            // Na primeira vez não tem para onde voltar
            binding.btnVoltar.setVisibility(View.INVISIBLE);
        } else {
            binding.txtTituloPerfil.setText(R.string.perfil_titulo_editar);
            binding.txtSubtituloPerfil.setText(R.string.apelido_mensagem);
            binding.btnSalvarPerfil.setText(R.string.salvar);
        }
    }

    private void configurarAcoes() {
        binding.btnVoltar.setOnClickListener(v -> finish());
        binding.btnTirarFoto.setOnClickListener(v -> abrirCamera());
        binding.imgFoto.setOnClickListener(v -> abrirCamera());
        binding.btnSalvarPerfil.setOnClickListener(v -> salvar());
    }

    private void abrirCamera() {
        Uri destino = FotoPerfil.uriParaCamera(this, FotoPerfil.fotoNova(this));
        try {
            tirarFoto.launch(destino);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.perfil_sem_camera, Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarFoto() {
        if (temFotoNova) {
            FotoPerfil.mostrar(FotoPerfil.fotoNova(this), binding.imgFoto);
            binding.btnTirarFoto.setText(R.string.perfil_trocar_foto);
        } else {
            FotoPerfil.mostrar(FotoPerfil.fotoSalva(this), binding.imgFoto);
            boolean temFoto = FotoPerfil.fotoSalva(this).exists();
            binding.btnTirarFoto.setText(temFoto ? R.string.perfil_trocar_foto : R.string.perfil_tirar_foto);
        }
    }

    private void salvar() {
        String apelido = binding.edtApelido.getText().toString().trim();
        if (apelido.isEmpty()) {
            binding.edtApelido.setError(getString(R.string.apelido_vazio));
            binding.edtApelido.requestFocus();
            return;
        }
        prefs.edit().putString(Preferencias.CHAVE_APELIDO, apelido).apply();
        if (temFotoNova) {
            FotoPerfil.confirmarFotoNova(this);
        }

        if (primeiraVez) {
            Toast.makeText(this, getString(R.string.perfil_bem_vindo, apelido), Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
        } else {
            Toast.makeText(this, R.string.perfil_salvo, Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
