package com.rankbase.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "inscricoes_liga")
public class InscricaoLiga extends EntidadeBase {

    @ManyToOne(optional = false)
    private Liga liga;

    @ManyToOne
    private Usuario usuario;

    @ManyToOne
    private Equipe equipe;

    private int pontos;
    private String rankAtual;
    private int partidasJogadas;
    private int vitorias;
    private int derrotas;
    private int empates;

    public Competidor obterCompetidor() {
        return usuario != null ? (Competidor) usuario : (Competidor) equipe;
    }

    public String getNomeCompetidor() {
        Competidor c = obterCompetidor();
        return c != null ? c.getNomeExibicao() : "Desconhecido";
    }

    public Liga getLiga() { return liga; }
    public void setLiga(Liga liga) { this.liga = liga; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Equipe getEquipe() { return equipe; }
    public void setEquipe(Equipe equipe) { this.equipe = equipe; }
    public int getPontos() { return pontos; }
    public void setPontos(int pontos) { this.pontos = pontos; }
    public String getRankAtual() { return rankAtual; }
    public void setRankAtual(String rankAtual) { this.rankAtual = rankAtual; }
    public int getPartidasJogadas() { return partidasJogadas; }
    public void setPartidasJogadas(int partidasJogadas) { this.partidasJogadas = partidasJogadas; }
    public int getVitorias() { return vitorias; }
    public void setVitorias(int vitorias) { this.vitorias = vitorias; }
    public int getDerrotas() { return derrotas; }
    public void setDerrotas(int derrotas) { this.derrotas = derrotas; }
    public int getEmpates() { return empates; }
    public void setEmpates(int empates) { this.empates = empates; }
}
