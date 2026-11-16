package com.example;

public class Main {

    public static void main(String[] args) {
        // 1. Création de l'usager (le constructeur l'insère automatiquement dans la BDD)
        System.out.println("--- Création d'un nouvel usager ---");
        Usager nouvelUsager = new Usager(
            "2026-11-16",
            "Martin",
            "Sophie2",
            "sophie2.martin@email.com",
            "0698765432"
        );

        // 2. Lecture et affichage de la ligne depuis la BDD via la méthode Identifier()
        System.out.println("\n--- Lecture de l'usager depuis la BDD ---");
        Usager usagerTrouve = nouvelUsager.Identifier("Martin");

        if (usagerTrouve != null) {
            System.out.println("Ligne récupérée avec succès :");
            System.out.println("ID                  : " + usagerTrouve.getId());
            System.out.println("Date de cotisation  : " + usagerTrouve.getDate_de_Cotisation());
            System.out.println("Nom                 : " + usagerTrouve.getNom());
            System.out.println("Prénom              : " + usagerTrouve.getPrenom());
            System.out.println("Mail                : " + usagerTrouve.getMail());
            System.out.println("Téléphone           : " + usagerTrouve.getTelephone());
        } else {
            System.out.println("Aucun usager trouvé en base avec ce nom.");
        }
    }
}