package com.example;

import java.sql.SQLException;
import java.time.LocalDate;

public class Main {

    private static final String MAIL_EXEMPLE = "Lucas@bibliotheque.test";

    public static void main(String[] args) throws SQLException {
        Usager usager = Usager.IdentifierParMail(MAIL_EXEMPLE);
        if (usager == null) {
            usager = new Usager(
                LocalDate.now().toString(),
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
    }
}