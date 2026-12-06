package br.com.blocos.quebracabeca.rede;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiClient {
    public static final String BASE_URL = "https://ferdinandizdoom.com/trabalho_final/api/";
    public static final String GRUPO = "GHS-blocks";
    private static final String TAG = "WebService";

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler handler = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(String resposta);
        void onError(String mensagem);
    }

    private ApiClient() { }

    public static void get(String arquivoPhp, Map<String, String> parametros, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                StringBuilder endereco = new StringBuilder(BASE_URL).append(arquivoPhp);
                if (parametros != null && !parametros.isEmpty()) {
                    endereco.append('?');
                    boolean primeiro = true;
                    for (Map.Entry<String, String> item : parametros.entrySet()) {
                        if (!primeiro) endereco.append('&');
                        primeiro = false;
                        endereco.append(URLEncoder.encode(item.getKey(), "UTF-8"));
                        endereco.append('=');
                        endereco.append(URLEncoder.encode(item.getValue(), "UTF-8"));
                    }
                }
                Log.d(TAG, "GET " + endereco);

                URL url = new URL(endereco.toString());
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/json, text/plain");

                responder(conn, callback);
            } catch (Exception erro) {
                falhar(erro, callback);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // Envia um JSON no corpo da requisição
    public static void post(String arquivoPhp, String json, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String endereco = BASE_URL + arquivoPhp;
                Log.d(TAG, "POST " + endereco);
                Log.d(TAG, "JSON enviado: " + json);

                URL url = new URL(endereco);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json, text/plain");

                try (OutputStream saida = conn.getOutputStream()) {
                    saida.write(json.getBytes(StandardCharsets.UTF_8));
                }

                responder(conn, callback);
            } catch (Exception erro) {
                falhar(erro, callback);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static void responder(HttpURLConnection conn, Callback callback) throws IOException {
        int codigo = conn.getResponseCode();
        InputStream stream = codigo >= 200 && codigo < 300
                ? conn.getInputStream() : conn.getErrorStream();
        String resposta = lerTexto(stream);
        Log.d(TAG, "Resposta HTTP " + codigo + ": " + resposta.trim());

        if (codigo < 200 || codigo >= 300) {
            throw new IOException("HTTP " + codigo + " — " + resposta);
        }
        handler.post(() -> callback.onSuccess(resposta.trim()));
    }

    private static void falhar(Exception erro, Callback callback) {
        String mensagem = erro.getMessage() == null ? erro.toString() : erro.getMessage();
        Log.e(TAG, "Erro: " + mensagem);
        handler.post(() -> callback.onError(mensagem));
    }

    private static String lerTexto(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder texto = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) texto.append(linha).append('\n');
        }
        return texto.toString();
    }
}