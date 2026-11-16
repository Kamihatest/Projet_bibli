package com.example;
public class Magazine extends Oeuvre {

	private String Nom;
	private String Auteur;
	private String Numero;
	private int  Delai_de_rendu = 10;

    public Magazine(String Nom, String Auteur, int nbResa) {
        super(Nom, Auteur, nbResa);
    }

}