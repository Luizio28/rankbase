package com.rankbase.domain;

import com.rankbase.domain.Enums.StatusEquipe;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipes")
public class Equipe extends EntidadeBase implements Competidor {

    @Column(nullable = false, unique = true)
    private String nome;

    @ManyToOne
    private Usuario capitao;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "equipe_membros",
        joinColumns = @JoinColumn(name = "equipe_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private List<Usuario> membros = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEquipe status = StatusEquipe.PENDENTE;

    private boolean criadaPorStaff = false;

    @Override
    public String getNomeExibicao() {
        return nome;
    }

    @Override
    public String getTipoCompetidor() {
        return "EQUIPE";
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Usuario getCapitao() { return capitao; }
    public void setCapitao(Usuario capitao) { this.capitao = capitao; }
    public List<Usuario> getMembros() { return membros; }
    public void setMembros(List<Usuario> membros) { this.membros = membros; }
    public StatusEquipe getStatus() { return status; }
    public void setStatus(StatusEquipe status) { this.status = status; }
    public boolean isCriadaPorStaff() { return criadaPorStaff; }
    public void setCriadaPorStaff(boolean criadaPorStaff) { this.criadaPorStaff = criadaPorStaff; }
}
