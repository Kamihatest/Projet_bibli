package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Oeuvre {

	private int id;
	private String Nom;
	private String Auteur;
	private int nbResa;

	/**
	 *
	 * @param Nom
	 * @param Auteur
	 * @param nbResa
	 */
	public Oeuvre(String Nom, String Auteur, int nbResa) {
		this.Nom = Nom == null ? null : Nom.toLowerCase(Locale.ROOT);
		this.Auteur = Auteur == null ? null : Auteur.toLowerCase(Locale.ROOT);
		this.nbResa = nbResa;
	}

	Oeuvre(int id, String Nom, String Auteur, int nbResa) {
		this.id = id;
		this.Nom = Nom == null ? null : Nom.toLowerCase(Locale.ROOT);
		this.Auteur = Auteur == null ? null : Auteur.toLowerCase(Locale.ROOT);
		this.nbResa = nbResa;
	}

	/**
	 *
	 * @param Nom
	 * @param Auteur
	 */
	public static Oeuvre Identifier(String Nom, String Auteur) throws SQLException {
		if (Nom == null || Nom.isBlank() || Auteur == null || Auteur.isBlank()) {
			throw new IllegalArgumentException("Le nom et l'auteur sont requis pour rechercher une œuvre.");
		}

		String sql = "SELECT id, nom, auteur, nb_resa FROM oeuvre "
				   + "WHERE LOWER(nom) = ? AND LOWER(auteur) = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, Nom.toLowerCase(Locale.ROOT));
			pstmt.setString(2, Auteur.toLowerCase(Locale.ROOT));

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new Oeuvre(
						rs.getInt("id"),
						rs.getString("nom"),
						rs.getString("auteur"),
						rs.getInt("nb_resa")
					);
				}
			}
		}
		return null;
	}

	public static List<Oeuvre> Rechercher(String nom, String auteur) throws SQLException {
		boolean rechercherNom = nom != null && !nom.isBlank();
		boolean rechercherAuteur = auteur != null && !auteur.isBlank();
		if (!rechercherNom && !rechercherAuteur) {
			throw new IllegalArgumentException("Un titre ou un auteur est requis pour rechercher des œuvres.");
		}

		StringBuilder sql = new StringBuilder(
			"SELECT id, nom, auteur, nb_resa FROM oeuvre WHERE 1 = 1");
		if (rechercherNom) {
			sql.append(" AND LOWER(nom) = ?");
		}
		if (rechercherAuteur) {
			sql.append(" AND LOWER(auteur) = ?");
		}
		sql.append(" ORDER BY id");
		List<Oeuvre> oeuvres = new ArrayList<>();

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
			int parametre = 1;
			if (rechercherNom) {
				pstmt.setString(parametre++, nom.trim().toLowerCase(Locale.ROOT));
			}
			if (rechercherAuteur) {
				pstmt.setString(parametre, auteur.trim().toLowerCase(Locale.ROOT));
			}

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					oeuvres.add(new Oeuvre(
						rs.getInt("id"),
						rs.getString("nom"),
						rs.getString("auteur"),
						rs.getInt("nb_resa")
					));
				}
			}
		}
		return oeuvres;
	}

	public static List<Oeuvre> ListerToutes() throws SQLException {
		String sql = "SELECT id, nom, auteur, nb_resa FROM oeuvre ORDER BY id";
		List<Oeuvre> oeuvres = new ArrayList<>();

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {
			while (rs.next()) {
				oeuvres.add(new Oeuvre(
					rs.getInt("id"),
					rs.getString("nom"),
					rs.getString("auteur"),
					rs.getInt("nb_resa")
				));
			}
		}
		return oeuvres;
	}

	/**
	 *
	 * @param Nom
	 * @param Auteur
	 */
	public static boolean VerifOeuvreNExistePas(String Nom, String Auteur) throws SQLException {
		return Identifier(Nom, Auteur) == null;
	}

	/**
	 *
	 * @param Nom
	 * @param Auteur
	 * @param Type
	 * @param Numero
	 */
	public static Oeuvre AjouterOeuvre(String Nom, String Auteur, String Type, String Numero) throws SQLException {
		if (!VerifOeuvreNExistePas(Nom, Auteur)) {
			throw new IllegalStateException("Une œuvre existe déjà pour " + Nom + " / " + Auteur + ".");
		}

		String typeMinuscule = Type == null ? null : Type.toLowerCase(Locale.ROOT);
		if ("magazine".equals(typeMinuscule)) {
			return new Magazine(Nom, Auteur, 0, Numero);
		}
		if ("livre".equals(typeMinuscule)) {
			return new Livre(Nom, Auteur, 0);
		}
		throw new IllegalArgumentException("Type d'œuvre inconnu : " + Type);
	}

	void persisterOeuvre() throws SQLException {
		String sql = "INSERT INTO oeuvre (nom, auteur, nb_resa) VALUES (?, ?, ?) RETURNING id";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, this.Nom);
			pstmt.setString(2, this.Auteur);
			pstmt.setInt(3, this.nbResa);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					this.id = rs.getInt("id");
				}
			}
		}
	}

	/**
	 *
	 * @param Oeuvre
	 */
	public static void SupprimerOeuvre(Oeuvre Oeuvre) throws SQLException {
		if (Oeuvre == null) {
			throw new IllegalArgumentException("Une œuvre identifiée est requise pour la supprimer.");
		}

		String sql = "DELETE FROM oeuvre WHERE id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, Oeuvre.getId());
			pstmt.executeUpdate();
		}
	}

	public int getId() { return id; }
	public String getNom() { return Nom; }
	public String getAuteur() { return Auteur; }
	public int getNbResa() { return nbResa; }

}
