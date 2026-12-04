package br.com.drakomanico.core.rpg;

public enum Specialization {
    NONE("Aventureiro", "Escolha seu caminho"),
    VANGUARD("Vanguarda", "+4 de vida máxima"),
    ARCANIST("Arcanista", "+20 de mana máxima com Iron's Spells"),
    WANDERER("Errante", "+3% de velocidade de movimento");
    public final String title, description;
    Specialization(String title, String description) { this.title=title; this.description=description; }
}
