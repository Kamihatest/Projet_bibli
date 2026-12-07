package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class EmpruntTest {

    private Usager usager;
    private Oeuvre oeuvre;
    private Exemplaire exemplaire;
    private Emprunt emprunt;

    @Test
    void rechercheParIdentifiantEmailOuNomEtRetourParIdentifiant() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("05-12-2026", "Emprunt" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        oeuvre = Oeuvre.AjouterOeuvre("Oeuvre emprunt " + suffixe, "Auteur emprunt", "Livre", null);
        exemplaire = new Exemplaire(oeuvre);
        emprunt = new Emprunt("05-12-2026", usager, oeuvre, exemplaire);
        Gestion gestion = new Gestion();

        assertEquals(1, gestion.RechercherEmprunts(emprunt.getId(), "", "", "").size());
        assertEquals(1, gestion.RechercherEmprunts(
            null, usager.getMail().toUpperCase(Locale.ROOT), "", "").size());
        assertEquals(1, gestion.RechercherEmprunts(
            null, "", usager.getNom().toUpperCase(Locale.ROOT),
            usager.getPrenom().toUpperCase(Locale.ROOT)).size());
        assertThrows(IllegalArgumentException.class,
            () -> gestion.RechercherEmprunts(null, "", usager.getNom(), ""));

        gestion.RendreEmprunt(emprunt.getId(), "bon état");

        Emprunt empruntRendu = Emprunt.Identifier(emprunt.getId());
        assertNotNull(empruntRendu);
        assertNotNull(empruntRendu.getDate_rendu());
        assertEquals("en rayon", Exemplaire.IdentifierExemplaire(exemplaire.getId()).getEtat());
    }

    @Test
    void retourEnMauvaisEtatSupprimeLExemplaire() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("05-12-2026", "Emprunt" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        oeuvre = Oeuvre.AjouterOeuvre("Oeuvre abimee " + suffixe, "Auteur emprunt", "Livre", null);
        exemplaire = new Exemplaire(oeuvre);
        emprunt = new Emprunt("05-12-2026", usager, oeuvre, exemplaire);
        Gestion gestion = new Gestion();

        gestion.RendreEmprunt(emprunt.getId(), "abîmé");

        Emprunt empruntRendu = Emprunt.Identifier(emprunt.getId());
        assertNotNull(empruntRendu.getDate_rendu());
        assertEquals(null, empruntRendu.getExemplaire());
        assertEquals(null, Exemplaire.IdentifierExemplaire(exemplaire.getId()));
    }

    @Test
    void creationEmpruntAnnuleLaReservationCorrespondante() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("05-12-2026", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        oeuvre = Oeuvre.AjouterOeuvre("Oeuvre reservee " + suffixe, "Auteur emprunt", "Livre", null);
        exemplaire = new Exemplaire(oeuvre);
        new Reservation(usager, oeuvre, "05-12-2026");

        Gestion gestion = new Gestion();
        gestion.Emprunter(usager.getMail(), oeuvre.getNom(), oeuvre.getAuteur());

        assertTrue(Reservation.Rechercher(usager.getMail(), oeuvre.getNom()).isEmpty());
        assertEquals("emprunté", Exemplaire.IdentifierExemplaire(exemplaire.getId()).getEtat());
        emprunt = Emprunt.Rechercher(null, usager.getMail(), "", "").get(0);
    }

    @Test
    void reservationResteActiveSiAucunExemplaireNestDisponible() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("05-12-2026", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        oeuvre = Oeuvre.AjouterOeuvre("Oeuvre indisponible " + suffixe, "Auteur emprunt", "Livre", null);
        exemplaire = new Exemplaire(oeuvre);
        exemplaire.ModifierExemplaire("emprunté");
        new Reservation(usager, oeuvre, "05-12-2026");

        Gestion gestion = new Gestion();
        assertThrows(IllegalStateException.class,
            () -> gestion.Emprunter(usager.getMail(), oeuvre.getNom(), oeuvre.getAuteur()));
        assertEquals(1, Reservation.Rechercher(usager.getMail(), oeuvre.getNom()).size());
    }

    @AfterEach
    void nettoyerDonneesDeTest() throws SQLException {
        if (usager != null) {
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM reservation WHERE LOWER(usager) = ?")) {
                statement.setString(1, usager.getNom() + " " + usager.getPrenom());
                statement.executeUpdate();
            }
        }
        if (emprunt != null) {
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM emprunt WHERE id = ?")) {
                statement.setInt(1, emprunt.getId());
                statement.executeUpdate();
            }
        }
        if (oeuvre != null) {
            Oeuvre.SupprimerOeuvre(oeuvre);
        }
        if (usager != null) {
            usager.SupprimerUsager(null, null, usager.getMail());
        }
    }
}
