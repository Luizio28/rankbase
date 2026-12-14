package com.rankbase.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "faixas_rank")
public class FaixaRank extends EntidadeBase {

    @ManyToOne(optional = false)
    private Liga liga;

    @Column(nullable = false)
    private String nomeRank;

    @Column(nullable = false)
    private int pontosMinimos;

    @Column(nullable = false)
    private int ordem;

    public FaixaRank() {}

    public FaixaRank(Liga liga, String nomeRank, int pontosMinimos, int ordem) {
        this.liga = liga;
        this.nomeRank = nomeRank;
        this.pontosMinimos = pontosMinimos;
        this.ordem = ordem;
    }

    public Liga getLiga() { return liga; }
    public void setLiga(Liga liga) { this.liga = liga; }
    public String getNomeRank() { return nomeRank; }
    public void setNomeRank(String nomeRank) { this.nomeRank = nomeRank; }
    public int getPontosMinimos() { return pontosMinimos; }
    public void setPontosMinimos(int pontosMinimos) { this.pontosMinimos = pontosMinimos; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
}
