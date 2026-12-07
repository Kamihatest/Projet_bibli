package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class UsagerTest {

    private Usager usagerCree;
    private String mailCree;

    @Test
    void creationEnregistreEtRendUsagerLisible() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        String nom = "JUnit" + suffixe;
        mailCree = suffixe + "@example.test";

        usagerCree = new Usager(
            "2026-11-16",
            nom,
            "Test",
            mailCree,
            "0698765432"
        );

        assertTrue(usagerCree.getId() > 0, "L'insertion doit fournir l'identifiant généré en base");

        assertEquals(nom.toLowerCase(Locale.ROOT), usagerCree.getNom());
        Usager retrouve = usagerCree.Identifier(nom.toUpperCase(Locale.ROOT), "TEST");
        assertNotNull(retrouve, "L'usager créé doit pouvoir être relu depuis la base");
        assertEquals(usagerCree.getId(), retrouve.getId());
        assertEquals(mailCree, retrouve.getMail());
        assertNull(usagerCree.Identifier(nom, "Autre"));

        Usager retrouveParMail = Usager.IdentifierParMail(mailCree.toUpperCase(Locale.ROOT));
        assertNotNull(retrouveParMail);
        assertEquals(usagerCree.getId(), retrouveParMail.getId());

        String sql = "SELECT nom, prenom, mail FROM usager WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, usagerCree.getId());
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals(nom.toLowerCase(Locale.ROOT), result.getString("nom"));
                assertEquals("test", result.getString("prenom"));
                assertEquals(mailCree, result.getString("mail"));
            }
        }
    }

    @Test
    void creationRefuseUnMailDejaUtiliseSansTenirCompteDeLaCasse() throws SQLException {
        Usager existant = creerUsager();

        assertThrows(IllegalStateException.class, () -> new Usager(
            "2026-12-05",
            "Autre",
            "Usager",
            mailCree.toUpperCase(Locale.ROOT),
            "0612345678"
        ));
        assertNotNull(Usager.IdentifierParMail(mailCree));
        assertEquals(existant.getId(), Usager.IdentifierParMail(mailCree).getId());
    }

    @Test
    void modificationMetAJourLaBaseEtLObjet() throws SQLException {
        creerUsager();
        Usager usager = Usager.IdentifierParMail(mailCree);
        assertNotNull(usager);

        String nouveauMail = UUID.randomUUID().toString().substring(0, 8) + "@example.test";
        usager.ModifierUsager("2026-12-01", usager.getNom(), "Modifie", nouveauMail, "0612345678");
        mailCree = nouveauMail;
        usagerCree = usager;

        Usager relu = Usager.IdentifierParMail(nouveauMail);
        assertNotNull(relu);
        assertEquals("2026-12-01", relu.getDate_de_Cotisation());
        assertEquals("modifie", relu.getPrenom());
        assertEquals("0612345678", relu.getTelephone());
        assertEquals(usager.getId(), relu.getId());
        assertEquals(nouveauMail, usager.getMail());
    }

    @Test
    void modificationIgnoreLesChampsVides() throws SQLException {
        Usager original = creerUsager();
        String dateOriginale = original.getDate_de_Cotisation();
        String prenomOriginal = original.getPrenom();
        String mailOriginal = original.getMail();
        String telephoneOriginal = original.getTelephone();

        original.ModifierUsager("", "NouveauNom", "", "", "");

        Usager relu = Usager.IdentifierParMail(mailOriginal);
        assertNotNull(relu);
        assertEquals(dateOriginale, relu.getDate_de_Cotisation());
        assertEquals("nouveaunom", relu.getNom());
        assertEquals("nouveaunom", original.getNom());
        assertEquals(dateOriginale, original.getDate_de_Cotisation());
        assertEquals(prenomOriginal, relu.getPrenom());
        assertEquals(mailOriginal, relu.getMail());
        assertEquals(telephoneOriginal, relu.getTelephone());
    }

    @Test
    void mainCreeUsagerSiAbsentEtEviteLesDoublons() throws SQLException {
        String mailExemple = "Lucas@bibliotheque.test";
        Usager avant = Usager.IdentifierParMail(mailExemple);

        Main.main(new String[0]);
        Usager apresCreation = Usager.IdentifierParMail(mailExemple);
        assertNotNull(apresCreation);
        if (avant == null) {
            usagerCree = apresCreation;
            mailCree = mailExemple;
        }

        Main.main(new String[0]);
        Usager retrouve = Usager.IdentifierParMail(mailExemple);
        assertNotNull(retrouve);
        assertEquals(apresCreation.getId(), retrouve.getId());
    }

    @Test
    void suppressionUtiliseLeMailQuandIlEstFourni() throws SQLException {
        Usager usager = creerUsager();

        usager.SupprimerUsager(usager.getNom(), usager.getPrenom(), mailCree);

        assertNull(usager.Identifier(usager.getNom(), usager.getPrenom()));
        usagerCree = null;
        mailCree = null;
    }

    @Test
    void suppressionAccepteNomEtPrenomSansMail() throws SQLException {
        Usager usager = creerUsager();

        usager.SupprimerUsager(usager.getNom(), usager.getPrenom(), null);

        assertNull(usager.Identifier(usager.getNom(), usager.getPrenom()));
        usagerCree = null;
        mailCree = null;
    }

    @AfterEach
    void supprimerUsagerCree() throws SQLException {
        if (usagerCree != null) {
            usagerCree.SupprimerUsager(null, null, mailCree);
        }
    }

    private Usager creerUsager() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        String nom = "JUnit" + suffixe;
        mailCree = suffixe + "@example.test";
        usagerCree = new Usager("2026-11-16", nom, "Test", mailCree, "0698765432");
        assertTrue(usagerCree.getId() > 0, "L'insertion de l'usager de test doit réussir");
        return usagerCree;
    }
}
