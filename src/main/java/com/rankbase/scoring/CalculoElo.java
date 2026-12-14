package com.rankbase.scoring;

public class CalculoElo implements EstrategiaPontuacao {

    private final int fatorK;

    public CalculoElo(int fatorK) {
        this.fatorK = fatorK;
    }

    @Override
    public ResultadoCalculo calcular(int pontosA, int pontosB, double placarA) {
        double placarB = 1.0 - placarA;
        double esperadoA = 1.0 / (1.0 + Math.pow(10.0, (pontosB - pontosA) / 400.0));
        double esperadoB = 1.0 - esperadoA;

        int novoA = Math.max(0, (int) Math.round(pontosA + fatorK * (placarA - esperadoA)));
        int novoB = Math.max(0, (int) Math.round(pontosB + fatorK * (placarB - esperadoB)));
        return new ResultadoCalculo(novoA, novoB);
    }
}
