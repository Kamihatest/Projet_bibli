package com.example;

public class Livre extends Oeuvre {

	private String Nom;
	private String Auteur;
	private int Delai_de_rendu=30;

    public Livre(String Nom, String Auteur, int nbResa) {
        super(Nom, Auteur, nbResa);
    }

}