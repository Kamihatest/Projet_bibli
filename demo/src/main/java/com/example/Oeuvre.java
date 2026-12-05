package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
		this.Nom = Nom;
		this.Auteur = Auteur;
		this.nbResa = nbResa;
	}

	Oeuvre(int id, String Nom, String Auteur, int nbResa) {
		this.id = id;
		this.Nom = Nom;
		this.Auteur = Auteur;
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

		String sql = "SELECT id, nom, auteur, nb_resa FROM oeuvre WHERE nom = ? AND auteur = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, Nom);
			pstmt.setString(2, Auteur);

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

		if ("Magazine".equals(Type)) {
			return new Magazine(Nom, Auteur, 0, Numero);
		}
		if ("Livre".equals(Type)) {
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
