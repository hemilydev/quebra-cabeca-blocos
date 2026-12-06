package br.com.blocos.quebracabeca;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import br.com.blocos.quebracabeca.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiInsets.aplicar(binding.getRoot());
    }
}
