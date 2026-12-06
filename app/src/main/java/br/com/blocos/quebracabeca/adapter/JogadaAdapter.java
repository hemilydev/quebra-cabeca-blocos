package br.com.blocos.quebracabeca.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import br.com.blocos.quebracabeca.R;
import br.com.blocos.quebracabeca.model.Jogada;

public class JogadaAdapter extends RecyclerView.Adapter<JogadaAdapter.ViewHolder> {
    private final List<Jogada> lista;
    private boolean destacarTop3 = false;

    public JogadaAdapter(List<Jogada> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_jogada, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Jogada jogada = lista.get(position);
        View item = holder.itemView;

        holder.txtPosicao.setText(String.valueOf(position + 1));
        holder.txtJogador.setText(jogada.getJogador());
        holder.txtDetalhes.setText(item.getContext().getString(R.string.item_detalhes,
                jogada.getDataFormatada(), jogada.getDuracao()));
        holder.txtPontuacao.setText(item.getContext().getString(R.string.item_pontos,
                jogada.getPontuacao()));

        // Ouro, prata e bronze só no Top 10
        int cor = R.color.area_pecas;
        if (destacarTop3) {
            if (position == 0) {
                cor = R.color.ouro;
            } else if (position == 1) {
                cor = R.color.prata;
            } else if (position == 2) {
                cor = R.color.bronze;
            }
        }
        holder.txtPosicao.setBackgroundTintList(
                ContextCompat.getColorStateList(item.getContext(), cor));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void atualizarLista(List<Jogada> novaLista, boolean destacarTop3) {
        this.destacarTop3 = destacarTop3;
        lista.clear();
        lista.addAll(novaLista);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView txtPosicao, txtJogador, txtDetalhes, txtPontuacao;

        ViewHolder(View itemView) {
            super(itemView);
            txtPosicao = itemView.findViewById(R.id.txtPosicao);
            txtJogador = itemView.findViewById(R.id.txtJogador);
            txtDetalhes = itemView.findViewById(R.id.txtDetalhes);
            txtPontuacao = itemView.findViewById(R.id.txtPontuacao);
        }
    }
}