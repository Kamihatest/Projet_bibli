package com.example;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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

	public List<Usager> ListerUsagers() throws SQLException {
		return Usager.ListerTous();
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
		List<Exemplaire> exemplaires = new ArrayList<>();
		for (Oeuvre oeuvre : Oeuvre.Rechercher(nomOeuvre, auteur)) {
			exemplaires.addAll(Exemplaire.Rechercher(oeuvre));
		}
		return exemplaires;
	}

	public List<Exemplaire> ListerExemplaires() throws SQLException {
		return Exemplaire.ListerTous();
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

	public List<Oeuvre> ListerOeuvres() throws SQLException {
		return Oeuvre.ListerToutes();
	}

	public void Reserver(String mailUsager, String nomOeuvre, String auteur) throws SQLException {
		Usager usager = Usager.IdentifierParMail(mailUsager);
		if (usager == null) {
			throw new IllegalArgumentException("Aucun usager trouvé avec le mail fourni.");
		}
		Oeuvre oeuvre = requireOeuvre(nomOeuvre, auteur);

		String dateReservation = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		new Reservation(usager, oeuvre, dateReservation);
	}

	public boolean AnnulerReservation(int reservationId) throws SQLException {
		return Reservation.SupprimerReservation(reservationId);
	}

	public List<Reservation> RechercherReservations(String mailUsager, String nomOeuvre) throws SQLException {
		return Reservation.Rechercher(mailUsager, nomOeuvre);
	}

	public List<Reservation> ListerReservations() throws SQLException {
		return Reservation.ListerToutes();
	}

	public void Emprunter(String mailUsager, String nomOeuvre, String auteur) throws SQLException {
		Usager usager = Usager.IdentifierParMail(mailUsager);
		if (usager == null) {
			throw new IllegalArgumentException("Aucun usager trouvé avec le mail fourni.");
		}
		Oeuvre oeuvre = requireOeuvre(nomOeuvre, auteur);
		Exemplaire exemplaire = Exemplaire.Identifier(oeuvre);
		if (exemplaire == null) {
			throw new IllegalStateException("Aucun exemplaire disponible pour cette œuvre.");
		}

		for (Reservation reservation : Reservation.Rechercher(mailUsager, nomOeuvre)) {
			Reservation.SupprimerReservation(reservation.getId());
		}

		String dateEmprunt = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		new Emprunt(dateEmprunt, usager, oeuvre, exemplaire);
	}

	public List<Emprunt> ListerEmprunts() throws SQLException {
		return Emprunt.ListerTous();
	}

	public List<Emprunt> RechercherEmprunts(Integer idEmprunt, String mail, String nom, String prenom)
			throws SQLException {
		return Emprunt.Rechercher(idEmprunt, mail, nom, prenom);
	}

	public void RendreEmprunt(int idEmprunt, String etatExemplaire) throws SQLException {
		Emprunt emprunt = Emprunt.Identifier(idEmprunt);
		if (emprunt == null) {
			throw new IllegalArgumentException("Aucun emprunt trouvé avec l'identifiant fourni.");
		}
		emprunt.DeclarerRendu(etatExemplaire);
	}

	private static Oeuvre requireOeuvre(String nom, String auteur) throws SQLException {
		Oeuvre oeuvre = Oeuvre.Identifier(nom, auteur);
		if (oeuvre == null) {
			throw new IllegalArgumentException("Aucune œuvre trouvée avec le nom et l'auteur fournis.");
		}
		return oeuvre;
	}

}
