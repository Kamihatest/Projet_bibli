package com.example;

import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class ExemplaireTest {

    private Oeuvre oeuvre;
    private Exemplaire exemplaire;

    @Test
    void modificationAccepteUniquementLesDeuxEtatsEtNormaliseEnMinuscule() throws SQLException {
        creerExemplaire();

        exemplaire.ModifierExemplaire("Emprunté");
        assertEquals("emprunté", exemplaire.getEtat());
        assertEquals("emprunté", Exemplaire.IdentifierExemplaire(exemplaire.getId()).getEtat());

        assertThrows(IllegalArgumentException.class,
            () -> exemplaire.ModifierExemplaire("abimé"));
        assertEquals("emprunté", exemplaire.getEtat());
        assertEquals("emprunté", Exemplaire.IdentifierExemplaire(exemplaire.getId()).getEtat());
    }

    @Test
    void modificationIgnoreUnEtatVide() throws SQLException {
        creerExemplaire();
        String etatInitial = exemplaire.getEtat();

        exemplaire.ModifierExemplaire("");

        assertEquals(etatInitial, exemplaire.getEtat());
        assertEquals(etatInitial, Exemplaire.IdentifierExemplaire(exemplaire.getId()).getEtat());
    }

    @AfterEach
    void nettoyerDonneesDeTest() throws SQLException {
        if (oeuvre != null) {
            Oeuvre.SupprimerOeuvre(oeuvre);
        }
    }

    private void creerExemplaire() throws SQLException {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        oeuvre = Oeuvre.AjouterOeuvre("Exemplaire " + suffixe, "Auteur Test", "Livre", null);
        exemplaire = new Exemplaire(oeuvre);
    }
}
