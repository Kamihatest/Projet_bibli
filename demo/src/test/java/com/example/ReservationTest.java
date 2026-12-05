package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class ReservationTest {

    private Usager usager;
    private String usagerEnregistre;
    private String oeuvreEnregistree;

    @Test
    void creationEnregistreUsagerOeuvreEtDateEnBase() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("2026-12-05", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        oeuvreEnregistree = "Oeuvre " + suffixe;
        usagerEnregistre = usager.getNom() + " " + usager.getPrenom();
        Oeuvre oeuvre = new Oeuvre(oeuvreEnregistree, "Auteur Test", 0);
        String dateReservation = "2026-12-05";

        Reservation creee = new Reservation(usager, oeuvre, dateReservation);
        Reservation retrouvee = creee.Identifier(usager, dateReservation);
        assertNotNull(retrouvee, "La réservation doit pouvoir être relue depuis la base");
        assertEquals(creee.getId(), retrouvee.getId());
        assertEquals(usagerEnregistre, retrouvee.getUsager());
        assertEquals(oeuvreEnregistree, retrouvee.getOeuvre());
        assertEquals(dateReservation, retrouvee.getDate_de_reservation());

        String sql = "SELECT usager, oeuvre, date_de_reservation FROM reservation "
                   + "WHERE usager = ? AND oeuvre = ? AND date_de_reservation = ?";
        try (Connection connection = Usager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usagerEnregistre);
            statement.setString(2, oeuvreEnregistree);
            statement.setString(3, dateReservation);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next(), "La réservation doit avoir été insérée en base");
                assertEquals(usagerEnregistre, result.getString("usager"));
                assertEquals(oeuvreEnregistree, result.getString("oeuvre"));
                assertEquals(dateReservation, result.getString("date_de_reservation"));
            }
        }
    }

    @Test
    void identifierSignalePlusieursReservationsPourLeMemeJour() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        usager = new Usager("2026-12-05", "Reservation" + suffixe, "Test",
            suffixe + "@example.test", "0612345678");
        usagerEnregistre = usager.getNom() + " " + usager.getPrenom();
        Reservation premiere = new Reservation(
            usager, new Oeuvre("Oeuvre A " + suffixe, "Auteur", 0), "2026-12-05");
        new Reservation(usager, new Oeuvre("Oeuvre B " + suffixe, "Auteur", 0), "2026-12-05");

        assertThrows(SQLException.class, () -> premiere.Identifier(usager, "2026-12-05"));
    }

    @AfterEach
    void nettoyerDonneesDeTest() throws SQLException {
        if (usager == null) {
            return;
        }

        try (Connection connection = Usager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM reservation WHERE usager = ?")) {
            statement.setString(1, usagerEnregistre);
            statement.executeUpdate();
        }
        usager.SupprimerUsager(null, null, usager.getMail());
    }
}
