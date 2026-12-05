package com.example;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Main {

    private static final String MAIL_EXEMPLE = "Lucas@bibliotheque.test";
    private static final String OEUVRE_NOM = "Le Petit Prince";
    private static final String OEUVRE_AUTEUR = "Saint-Exupéry";

    public static void main(String[] args) throws SQLException {
        Usager usager = Usager.IdentifierParMail(MAIL_EXEMPLE);
        if (usager == null) {
            usager = new Usager(
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                "Exemple",
                "Docker",
                MAIL_EXEMPLE,
                "0600000000"
            );
            System.out.println("Usager d'exemple créé.");
        } else {
            System.out.println("L'usager existe déjà.");
        }

        System.out.println("ID : " + usager.getId());
        System.out.println("Nom : " + usager.getNom());
        System.out.println("Prénom : " + usager.getPrenom());
        System.out.println("E-mail : " + usager.getMail());

        System.out.println();
        System.out.println("--- Ajouter Oeuvre ---");
        Oeuvre oeuvre = Oeuvre.Identifier(OEUVRE_NOM, OEUVRE_AUTEUR);
        if (oeuvre == null) {
            oeuvre = Oeuvre.AjouterOeuvre(OEUVRE_NOM, OEUVRE_AUTEUR, "Livre", null);
            System.out.println("Oeuvre créée avec l'ID : " + oeuvre.getId());
        } else {
            System.out.println("L'oeuvre existe déjà avec l'ID : " + oeuvre.getId());
        }

        System.out.println();
        System.out.println("--- Ajouter Exemplaire ---");
        Exemplaire exemplaire = new Exemplaire(oeuvre);
        System.out.println("Exemplaire créé avec l'ID : " + exemplaire.getId() + ", état : " + exemplaire.getEtat());

        System.out.println();
        System.out.println("--- Modifier Exemplaire ---");
        exemplaire.ModifierExemplaire("emprunté");
        Exemplaire exemplaireModifie = Exemplaire.IdentifierExemplaire(exemplaire.getId());
        System.out.println("Nouvel état en base : " + exemplaireModifie.getEtat());

        System.out.println();
        /**System.out.println("--- Supprimer Exemplaire ---");
        exemplaireModifie.SupprimerExemplaire();
        Exemplaire exemplaireApresSuppression = Exemplaire.IdentifierExemplaire(exemplaire.getId());
        System.out.println(exemplaireApresSuppression == null ? "Exemplaire supprimé." : "Échec de la suppression.");

        System.out.println();
        System.out.println("--- Retirer Oeuvre ---");
        Oeuvre.SupprimerOeuvre(oeuvre);
        Oeuvre oeuvreApresSuppression = Oeuvre.Identifier(OEUVRE_NOM, OEUVRE_AUTEUR);
        System.out.println(oeuvreApresSuppression == null ? "Oeuvre supprimée." : "Échec de la suppression.");*/
    }
}
