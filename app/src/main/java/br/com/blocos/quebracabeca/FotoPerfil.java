package br.com.blocos.quebracabeca;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.widget.ImageView;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

// Guarda e mostra a foto do perfil, que fica na pasta interna do app
public final class FotoPerfil {
    // Precisa ser o mesmo nome usado no AndroidManifest (provider)
    private static final String SUFIXO_PROVIDER = ".fileprovider";
    // Precisa ser a mesma pasta de res/xml/caminhos_arquivos.xml
    private static final String PASTA = "fotos";
    private static final String NOME_FOTO = "perfil.jpg";
    private static final String NOME_FOTO_NOVA = "perfil_nova.jpg";
    private static final int TAMANHO_MAXIMO = 512;

    private FotoPerfil() { }

    private static File arquivo(Context context, String nome) {
        File pasta = new File(context.getFilesDir(), PASTA);
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
        return new File(pasta, nome);
    }

    // Foto que já está salva no perfil
    public static File fotoSalva(Context context) {
        return arquivo(context, NOME_FOTO);
    }

    // Foto recém-tirada, que só vira a foto do perfil quando o jogador salva
    public static File fotoNova(Context context) {
        return arquivo(context, NOME_FOTO_NOVA);
    }

    // Endereço (content://) que a câmera usa para gravar a foto no arquivo
    public static Uri uriParaCamera(Context context, File arquivo) {
        return FileProvider.getUriForFile(context,
                context.getPackageName() + SUFIXO_PROVIDER, arquivo);
    }

    // Troca a foto do perfil pela foto nova
    public static void confirmarFotoNova(Context context) {
        File nova = fotoNova(context);
        if (!nova.exists()) {
            return;
        }
        File salva = fotoSalva(context);
        salva.delete();
        nova.renameTo(salva);
    }

    public static void descartarFotoNova(Context context) {
        fotoNova(context).delete();
    }

    // Mostra a foto no ImageView, ou o bonequinho padrão se não houver foto
    public static void mostrar(File arquivo, ImageView imagem) {
        Bitmap foto = carregar(arquivo);
        if (foto != null) {
            imagem.setImageBitmap(foto);
        } else {
            imagem.setImageResource(R.drawable.ic_perfil);
        }
    }

    private static Bitmap carregar(File arquivo) {
        if (!arquivo.exists() || arquivo.length() == 0) {
            return null;
        }
        String caminho = arquivo.getAbsolutePath();

        // Lê só o tamanho primeiro, para abrir a foto já reduzida e não gastar memória
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(caminho, opcoes);
        int reducao = 1;
        while (opcoes.outWidth / (reducao * 2) >= TAMANHO_MAXIMO
                && opcoes.outHeight / (reducao * 2) >= TAMANHO_MAXIMO) {
            reducao *= 2;
        }
        opcoes = new BitmapFactory.Options();
        opcoes.inSampleSize = reducao;
        Bitmap foto = BitmapFactory.decodeFile(caminho, opcoes);
        if (foto == null) {
            return null;
        }
        return girarSeNecessario(foto, caminho);
    }

    // Muitas câmeras salvam a foto deitada e só anotam o giro no arquivo (EXIF)
    private static Bitmap girarSeNecessario(Bitmap foto, String caminho) {
        int graus;
        try {
            ExifInterface exif = new ExifInterface(caminho);
            int orientacao = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
            if (orientacao == ExifInterface.ORIENTATION_ROTATE_90) {
                graus = 90;
            } else if (orientacao == ExifInterface.ORIENTATION_ROTATE_180) {
                graus = 180;
            } else if (orientacao == ExifInterface.ORIENTATION_ROTATE_270) {
                graus = 270;
            } else {
                return foto;
            }
        } catch (IOException e) {
            return foto;
        }
        Matrix giro = new Matrix();
        giro.postRotate(graus);
        return Bitmap.createBitmap(foto, 0, 0, foto.getWidth(), foto.getHeight(), giro, true);
    }
}
