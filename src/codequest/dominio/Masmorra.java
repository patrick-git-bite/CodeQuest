package codequest.dominio;

import java.util.ArrayList;
import java.util.List;

public class Masmorra {
    private final String nome;
    private final String dificuldade;
    private final int nivelMinimo;
    private final int energiaMinima;
    private final List<Desafio> desafios;

    public Masmorra(String nome, String dificuldade, int nivelMinimo, int energiaMinima, List<Desafio> desafios) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da masmorra é obrigatório");
        }

        if (dificuldade == null || dificuldade.isBlank()) {
            throw new IllegalArgumentException("A dificuldade da masmorra é obrigatória");
        }

        if (nivelMinimo < 1) {
            throw new IllegalArgumentException("O nível deve ser pelo menos 1");
        }

        if (energiaMinima < 0 || energiaMinima > 100) {
            throw new IllegalArgumentException("A energia deve estar entre 0 e 100");
        }

        this.nome = nome;
        this.dificuldade = dificuldade;
        this.nivelMinimo = nivelMinimo;
        this.energiaMinima = energiaMinima;
        this.desafios = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public int getNivelMinimo() {
        return nivelMinimo;
    }

    public int getEnergiaMinima() {
        return energiaMinima;
    }

    public List<Desafio> getDesafios() {
        return List.copyOf(desafios);
    }

    public void adicionarDesafio(Desafio desafio) {
        if (desafio == null) {
            throw new IllegalArgumentException("o desafio é obrigatório");
        }

        if (desafios.contains(desafio)) {
            throw new IllegalArgumentException("o desafio ja foi adicionado");
        }

        desafios.add(desafio);
    }

    public boolean permissaoEntrada(Personagem personagem) {
        if(personagem == null) {
            throw new IllegalArgumentException("o personagem é obrigatório");
        }

        return personagem.getNivel() >= nivelMinimo && personagem.getEnergia() >= energiaMinima;
    }

    public int getQtdDesafiosConcluidos() {
        return (int) desafios.stream().filter(Desafio::isConcluido).count();
    }

    public boolean isConcluida() {
        return !desafios.isEmpty() && desafios.stream().allMatch(Desafio::isConcluido);
    }
}