package com.rankbase.domain;

import com.rankbase.domain.Enums.StatusPartida;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "partidas")
public class Partida extends EntidadeBase {

    @ManyToOne(optional = false)
    private Liga liga;

    @ManyToOne(optional = false)
    private InscricaoLiga competidorA;

    @ManyToOne(optional = false)
    private InscricaoLiga competidorB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPartida status = StatusPartida.PENDENTE;

    private Long vencedorInscricaoId;
    private String origemResolucao;
    private String resumo;
    private LocalDateTime finalizadaEm;

    private Integer pontosAntesA;
    private Integer pontosAntesB;
    private String rankAntesA;
    private String rankAntesB;
    private String resultadoAnteriorA; // VITORIA, DERROTA, EMPATE
    private String motivoAnulacao;
    private LocalDateTime anuladaEm;

    public Liga getLiga() { return liga; }
    public void setLiga(Liga liga) { this.liga = liga; }
    public InscricaoLiga getCompetidorA() { return competidorA; }
    public void setCompetidorA(InscricaoLiga competidorA) { this.competidorA = competidorA; }
    public InscricaoLiga getCompetidorB() { return competidorB; }
    public void setCompetidorB(InscricaoLiga competidorB) { this.competidorB = competidorB; }
    public StatusPartida getStatus() { return status; }
    public void setStatus(StatusPartida status) { this.status = status; }
    public Long getVencedorInscricaoId() { return vencedorInscricaoId; }
    public void setVencedorInscricaoId(Long vencedorInscricaoId) { this.vencedorInscricaoId = vencedorInscricaoId; }
    public String getOrigemResolucao() { return origemResolucao; }
    public void setOrigemResolucao(String origemResolucao) { this.origemResolucao = origemResolucao; }
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public LocalDateTime getFinalizadaEm() { return finalizadaEm; }
    public void setFinalizadaEm(LocalDateTime finalizadaEm) { this.finalizadaEm = finalizadaEm; }
    public Integer getPontosAntesA() { return pontosAntesA; }
    public void setPontosAntesA(Integer pontosAntesA) { this.pontosAntesA = pontosAntesA; }
    public Integer getPontosAntesB() { return pontosAntesB; }
    public void setPontosAntesB(Integer pontosAntesB) { this.pontosAntesB = pontosAntesB; }
    public String getRankAntesA() { return rankAntesA; }
    public void setRankAntesA(String rankAntesA) { this.rankAntesA = rankAntesA; }
    public String getRankAntesB() { return rankAntesB; }
    public void setRankAntesB(String rankAntesB) { this.rankAntesB = rankAntesB; }
    public String getResultadoAnteriorA() { return resultadoAnteriorA; }
    public void setResultadoAnteriorA(String resultadoAnteriorA) { this.resultadoAnteriorA = resultadoAnteriorA; }
    public String getMotivoAnulacao() { return motivoAnulacao; }
    public void setMotivoAnulacao(String motivoAnulacao) { this.motivoAnulacao = motivoAnulacao; }
    public LocalDateTime getAnuladaEm() { return anuladaEm; }
    public void setAnuladaEm(LocalDateTime anuladaEm) { this.anuladaEm = anuladaEm; }
}
