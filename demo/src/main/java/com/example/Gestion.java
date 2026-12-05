package com.example;

import java.sql.SQLException;
import java.util.List;

public class Gestion {

	public void CreeUsager(String dateDeCotisation, String nom, String prenom, String mail, String telephone)
			throws SQLException {
		new Usager(dateDeCotisation, nom, prenom, mail, telephone);
	}

	public void ModifierUsager(String mailActuel, String dateDeCotisation, String nom, String prenom,
			String nouveauMail, String telephone) throws SQLException {
		Usager usager = Usager.IdentifierParMail(mailActuel);
		if (usager == null) {
			throw new IllegalArgumentException("Aucun usager trouvé avec le mail fourni.");
		}
		usager.ModifierUsager(dateDeCotisation, nom, prenom, nouveauMail, telephone);
	}

	public void SupprimerUsager(String nom, String prenom, String mail) throws SQLException {
		Usager usager;
		if (mail != null && !mail.isBlank()) {
			usager = Usager.IdentifierParMail(mail);
		} else {
			usager = Usager.Identifier(nom, prenom);
		}
		if (usager == null) {
			throw new IllegalArgumentException("Aucun usager correspondant n'a été trouvé.");
		}
		usager.SupprimerUsager(nom, prenom, mail);
	}

	public List<Usager> RechercherUsagers(String nom, String prenom) throws SQLException {
		return Usager.Rechercher(nom, prenom);
	}

	public void CreeExemplaire(String nomOeuvre, String auteur) throws SQLException {
		new Exemplaire(requireOeuvre(nomOeuvre, auteur));
	}

	public void ModifierExemplaire(int id, String etat) throws SQLException {
		Exemplaire exemplaire = Exemplaire.IdentifierExemplaire(id);
		if (exemplaire == null) {
			throw new IllegalArgumentException("Aucun exemplaire trouvé avec l'identifiant fourni.");
		}
		exemplaire.ModifierExemplaire(etat);
	}

	public void SupprimerExemplaire(int id) throws SQLException {
		Exemplaire exemplaire = Exemplaire.IdentifierExemplaire(id);
		if (exemplaire == null) {
			throw new IllegalArgumentException("Aucun exemplaire trouvé avec l'identifiant fourni.");
		}
		exemplaire.SupprimerExemplaire();
	}

	public List<Exemplaire> RechercherExemplaires(String nomOeuvre, String auteur) throws SQLException {
		Oeuvre oeuvre = Oeuvre.Identifier(nomOeuvre, auteur);
		return oeuvre == null ? List.of() : Exemplaire.Rechercher(oeuvre);
	}

	public void CreeOeuvre(String nom, String auteur, String type, String numero) throws SQLException {
		Oeuvre.AjouterOeuvre(nom, auteur, type, numero);
	}

	public void SupprimerOeuvre(String nom, String auteur) throws SQLException {
		Oeuvre.SupprimerOeuvre(requireOeuvre(nom, auteur));
	}

	public List<Oeuvre> RechercherOeuvres(String nom, String auteur) throws SQLException {
		return Oeuvre.Rechercher(nom, auteur);
	}

	public void Reserver(String mailUsager, String nomOeuvre, String auteur, String dateReservation)
			throws SQLException {
		Usager usager = Usager.IdentifierParMail(mailUsager);
		if (usager == null) {
			throw new IllegalArgumentException("Aucun usager trouvé avec le mail fourni.");
		}
		new Reservation(usager, requireOeuvre(nomOeuvre, auteur), dateReservation);
	}

	public boolean AnnulerReservation(int reservationId) throws SQLException {
		return Reservation.SupprimerReservation(reservationId);
	}

	public List<Reservation> RechercherReservations(String nomUsager, String prenomUsager,
			String dateReservation) throws SQLException {
		return Reservation.Rechercher(nomUsager, prenomUsager, dateReservation);
	}

	public void Emprunter(String dateEmprunt, String mailUsager, String nomOeuvre, String auteur,
			int exemplaireId) throws SQLException {
		Usager usager = Usager.IdentifierParMail(mailUsager);
		if (usager == null) {
			throw new IllegalArgumentException("Aucun usager trouvé avec le mail fourni.");
		}
		Exemplaire exemplaire = Exemplaire.IdentifierExemplaire(exemplaireId);
		if (exemplaire == null) {
			throw new IllegalArgumentException("Aucun exemplaire trouvé avec l'identifiant fourni.");
		}
		new Emprunt(dateEmprunt, usager, requireOeuvre(nomOeuvre, auteur), exemplaire);
	}

	public void SupprimerEmprunt(int empruntId) {
		if (empruntId <= 0) {
			throw new IllegalArgumentException("L'identifiant d'emprunt doit être positif.");
		}
		throw new UnsupportedOperationException("La suppression d'un emprunt n'est pas encore implémentée.");
	}

	private static Oeuvre requireOeuvre(String nom, String auteur) throws SQLException {
		Oeuvre oeuvre = Oeuvre.Identifier(nom, auteur);
		if (oeuvre == null) {
			throw new IllegalArgumentException("Aucune œuvre trouvée avec le nom et l'auteur fournis.");
		}
		return oeuvre;
	}

}
