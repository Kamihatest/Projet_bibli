package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class ReservationTest {

    private Usager usager;
    private String usagerEnregistre;
    private String oeuvreEnregistree;
    private final List<Oeuvre> oeuvresCreees = new ArrayList<>();
    private final List<Exemplaire> exemplairesCrees = new ArrayList<>();

    @Test
    void creationEnregistreUsagerOeuvreEtDateEnBase() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("2026-12-05", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        oeuvreEnregistree = "Oeuvre " + suffixe;
        usagerEnregistre = usager.getNom() + " " + usager.getPrenom();
        Oeuvre oeuvre = creerOeuvre(oeuvreEnregistree);
        String dateReservation = "05-12-2026";

        Reservation creee = new Reservation(usager, oeuvre, dateReservation);
        assertEquals(1, Oeuvre.Identifier(oeuvreEnregistree, "Auteur Test").getNbResa());
        Reservation retrouvee = creee.Identifier(usager, dateReservation);
        assertNotNull(retrouvee, "La réservation doit pouvoir être relue depuis la base");
        assertEquals(creee.getId(), retrouvee.getId());
        assertEquals(usagerEnregistre, retrouvee.getUsager());
        assertEquals(oeuvreEnregistree.toLowerCase(Locale.ROOT), retrouvee.getOeuvre());
        assertEquals(dateReservation, retrouvee.getDate_de_reservation());

        String sql = "SELECT usager, oeuvre, date_de_reservation FROM reservation "
                   + "WHERE usager = ? AND oeuvre = ? AND date_de_reservation = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usagerEnregistre);
            statement.setString(2, oeuvreEnregistree.toLowerCase(Locale.ROOT));
            statement.setString(3, dateReservation);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next(), "La réservation doit avoir été insérée en base");
                assertEquals(usagerEnregistre, result.getString("usager"));
                assertEquals(oeuvreEnregistree.toLowerCase(Locale.ROOT), result.getString("oeuvre"));
                assertEquals(dateReservation, result.getString("date_de_reservation"));
            }
        }

        assertTrue(Reservation.SupprimerReservation(creee.getId()));
        assertEquals(0, Oeuvre.Identifier(oeuvreEnregistree, "Auteur Test").getNbResa());
        assertFalse(Reservation.SupprimerReservation(creee.getId()));
    }

    @Test
    void suppressionRefuseUnTitreDOeuvreAmbigu() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("2026-12-05", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        usagerEnregistre = usager.getNom() + " " + usager.getPrenom();

        Oeuvre premiere = creerOeuvre("Titre partagé " + suffixe, "Auteur A");
        Oeuvre seconde = creerOeuvre("Titre partagé " + suffixe, "Auteur B");
        Reservation reservation = new Reservation(usager, premiere, "2026-12-05");

        assertThrows(SQLException.class, () -> Reservation.SupprimerReservation(reservation.getId()));
        assertEquals(1, Oeuvre.Identifier(premiere.getNom(), premiere.getAuteur()).getNbResa());
        assertEquals(0, Oeuvre.Identifier(seconde.getNom(), seconde.getAuteur()).getNbResa());
        assertNotNull(reservation.Identifier(usager, "2026-12-05"));
    }

    @Test
    void recherchesRetournentUsagerOeuvreExemplaireEtReservation() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("05-12-2026", "Recherche" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        usagerEnregistre = usager.getNom() + " " + usager.getPrenom();
        oeuvreEnregistree = "Oeuvre recherche " + suffixe;
        Oeuvre oeuvre = creerOeuvre(oeuvreEnregistree);
        Exemplaire exemplaire = new Exemplaire(oeuvre);
        exemplairesCrees.add(exemplaire);
        Reservation reservation = new Reservation(usager, oeuvre, "05-12-2026");

        assertEquals(1, Usager.Rechercher(
            usager.getNom().toUpperCase(Locale.ROOT), usager.getPrenom().toUpperCase(Locale.ROOT)).size());
        assertEquals(1, Oeuvre.Rechercher(
            oeuvre.getNom().toUpperCase(Locale.ROOT), oeuvre.getAuteur().toUpperCase(Locale.ROOT)).size());
        assertEquals(1, Oeuvre.Rechercher(oeuvre.getNom().toUpperCase(Locale.ROOT), "").size());
        assertEquals(1, Oeuvre.Rechercher("", oeuvre.getAuteur().toUpperCase(Locale.ROOT)).size());
        assertThrows(IllegalArgumentException.class, () -> Oeuvre.Rechercher("", ""));
        assertEquals(1, Exemplaire.Rechercher(oeuvre).size());
        assertEquals(exemplaire.getId(), Exemplaire.Rechercher(oeuvre).get(0).getId());
        List<Exemplaire> exemplairesParTitre =
            new Gestion().RechercherExemplaires(oeuvre.getNom().toUpperCase(Locale.ROOT), "");
        List<Exemplaire> exemplairesParAuteur =
            new Gestion().RechercherExemplaires("", oeuvre.getAuteur().toUpperCase(Locale.ROOT));
        List<Exemplaire> exemplairesParTitreEtAuteur =
            new Gestion().RechercherExemplaires(
                oeuvre.getNom().toUpperCase(Locale.ROOT), oeuvre.getAuteur().toUpperCase(Locale.ROOT));
        assertEquals(1, exemplairesParTitre.size());
        assertEquals(exemplaire.getId(), exemplairesParTitre.get(0).getId());
        assertEquals(1, exemplairesParAuteur.size());
        assertEquals(exemplaire.getId(), exemplairesParAuteur.get(0).getId());
        assertEquals(1, exemplairesParTitreEtAuteur.size());
        assertEquals(exemplaire.getId(), exemplairesParTitreEtAuteur.get(0).getId());
        assertEquals(1, Reservation.Rechercher(
            usager.getMail().toUpperCase(Locale.ROOT),
            oeuvre.getNom().toUpperCase(Locale.ROOT)).size());
        assertEquals(1, Reservation.Rechercher(usager.getMail().toUpperCase(Locale.ROOT), "").size());
        assertEquals(1, Reservation.Rechercher("", oeuvre.getNom().toUpperCase(Locale.ROOT)).size());
        assertThrows(IllegalArgumentException.class, () -> Reservation.Rechercher("", ""));
        assertEquals(reservation.getId(),
            Reservation.Rechercher(usager.getMail(), oeuvre.getNom()).get(0).getId());
    }

    @Test
    void identifierSignalePlusieursReservationsPourLeMemeJour() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("2026-12-05", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        usagerEnregistre = usager.getNom() + " " + usager.getPrenom();
        Reservation premiere = new Reservation(
            usager, creerOeuvre("Oeuvre A " + suffixe), "2026-12-05");
        new Reservation(usager, creerOeuvre("Oeuvre B " + suffixe), "2026-12-05");

        assertThrows(SQLException.class, () -> premiere.Identifier(usager, "2026-12-05"));
    }

    @AfterEach
    void nettoyerDonneesDeTest() throws SQLException {
        if (usager == null) {
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM reservation WHERE usager = ?")) {
            statement.setString(1, usagerEnregistre);
            statement.executeUpdate();
        }
        usager.SupprimerUsager(null, null, usager.getMail());
        for (Exemplaire exemplaire : exemplairesCrees) {
            exemplaire.SupprimerExemplaire();
        }
        for (Oeuvre oeuvre : oeuvresCreees) {
            Oeuvre.SupprimerOeuvre(oeuvre);
        }
    }

    private Oeuvre creerOeuvre(String nom) throws SQLException {
        return creerOeuvre(nom, "Auteur Test");
    }

    private Oeuvre creerOeuvre(String nom, String auteur) throws SQLException {
        Oeuvre oeuvre = Oeuvre.AjouterOeuvre(nom, auteur, "Livre", null);
        oeuvresCreees.add(oeuvre);
        return oeuvre;
    }
}
