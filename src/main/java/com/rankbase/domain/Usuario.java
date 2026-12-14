package com.rankbase.domain;

import com.rankbase.domain.Enums.PapelUsuario;
import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario extends EntidadeBase implements Competidor {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PapelUsuario papel = PapelUsuario.USUARIO;

    @Column(nullable = false)
    private boolean perfilPrivado = false;

    public Usuario() {}

    public Usuario(String nome, String email, String senha, PapelUsuario papel) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.papel = papel;
    }

    public boolean podeModerar() {
        return papel == PapelUsuario.STAFF || papel == PapelUsuario.ADMIN;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public PapelUsuario getPapel() { return papel; }
    public void setPapel(PapelUsuario papel) { this.papel = papel; }
    public boolean isPerfilPrivado() { return perfilPrivado; }
    public void setPerfilPrivado(boolean perfilPrivado) { this.perfilPrivado = perfilPrivado; }

    @Override
    public String getNomeExibicao() {
        return nome;
    }

    @Override
    public String getTipoCompetidor() {
        return "SOLO";
    }
}
