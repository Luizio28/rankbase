package com.rankbase.domain;

public class Enums {
    public enum PapelUsuario { USUARIO, STAFF, ADMIN }
    public enum VisibilidadeLiga { PUBLICA, PRIVADA }
    public enum ModoParticipante { SOLO, EQUIPE }
    public enum ModoPromocaoRank { AUTOMATICA, TEMPORADA }
    public enum StatusEquipe { PENDENTE, APROVADA, REJEITADA }
    public enum StatusPartida { PENDENTE, FINALIZADA, ANULADA }
    public enum TipoCalculoPontos { ELO, PONTOS_FIXOS }
}
