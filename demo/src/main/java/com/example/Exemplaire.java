package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Exemplaire {

	private Integer Id;
	private String Etat;

	/**
	 *
	 * @param Oeuvre
	 */
	public Exemplaire(Oeuvre Oeuvre) throws SQLException {
		if (Oeuvre == null) {
			throw new IllegalArgumentException("Une œuvre identifiée est requise pour créer un exemplaire.");
		}

		this.Etat = "En Rayon";

		String sql = "INSERT INTO exemplaire (oeuvre_id, etat) VALUES (?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setInt(1, Oeuvre.getId());
			pstmt.setString(2, this.Etat);
			pstmt.executeUpdate();

			try (ResultSet rs = pstmt.getGeneratedKeys()) {
				if (rs.next()) {
					this.Id = rs.getInt(1);
				}
			}
		}
		System.out.println("Exemplaire créé en base avec l'ID : " + this.Id);
	}

	private Exemplaire(int id, String etat) {
		this.Id = id;
		this.Etat = etat;
	}

	/**
	 *
	 * @param Oeuvre
	 */
	public Exemplaire Identifier(Oeuvre Oeuvre) {
		// TODO - implement Exemplaire.Identifier
		throw new UnsupportedOperationException();
	}

	/**
	 *
	 * @param id
	 */
	public static Exemplaire IdentifierExemplaire(int id) throws SQLException {
		String sql = "SELECT id, etat FROM exemplaire WHERE id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new Exemplaire(rs.getInt("id"), rs.getString("etat"));
				}
			}
		}
		return null;
	}

	/**
	 *
	 * @param etat
	 */
	public void ModifierExemplaire(String etat) throws SQLException {
		if (Id == null) {
			throw new IllegalStateException("Impossible de modifier un exemplaire sans identifiant en base.");
		}
		if (etat == null || etat.isBlank()) {
			throw new IllegalArgumentException("Un état est requis pour modifier un exemplaire.");
		}

		String sql = "UPDATE exemplaire SET etat = ? WHERE id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, etat);
			pstmt.setInt(2, Id);

			if (pstmt.executeUpdate() == 0) {
				throw new IllegalStateException("Aucun exemplaire trouvé en base avec l'ID : " + Id);
			}
		}

		this.Etat = etat;
	}

	public void SupprimerExemplaire() throws SQLException {
		if (Id == null) {
			throw new IllegalStateException("Impossible de supprimer un exemplaire sans identifiant en base.");
		}

		String sql = "DELETE FROM exemplaire WHERE id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, Id);
			pstmt.executeUpdate();
		}
	}

	/**
	 *
	 * @param Oeuvre
	 */
	public static void RetirerExemplaires(Oeuvre Oeuvre) throws SQLException {
		if (Oeuvre == null) {
			throw new IllegalArgumentException("Une œuvre identifiée est requise pour retirer ses exemplaires.");
		}

		String sql = "DELETE FROM exemplaire WHERE oeuvre_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, Oeuvre.getId());
			pstmt.executeUpdate();
		}
	}

	public Integer getId() { return Id; }
	public String getEtat() { return Etat; }

}
