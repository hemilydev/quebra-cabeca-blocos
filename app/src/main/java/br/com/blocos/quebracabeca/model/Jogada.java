package br.com.blocos.quebracabeca.model;

public class Jogada {
    private final int id;
    private final String jogador;
    private final String data;
    private final int pontuacao;
    private final int duracao;

    public Jogada(int id, String jogador, String data, int pontuacao, int duracao) {
        this.id = id;
        this.jogador = jogador;
        this.data = data;
        this.pontuacao = pontuacao;
        this.duracao = duracao;
    }

    public int getId() {
        return id;
    }

    public String getJogador() {
        return jogador;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getDuracao() {
        return duracao;
    }

    // O servidor manda "2026-12-06"; aqui vira "06/12/2026"
    public String getDataFormatada() {
        String[] partes = data.split("-");
        if (partes.length != 3) {
            return data;
        }
        return partes[2] + "/" + partes[1] + "/" + partes[0];
    }
}