package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Exemplaire {

	private Integer Id;
	private String Etat;
	private String NomOeuvre;

	/**
	 *
	 * @param Oeuvre
	 */
	public Exemplaire(Oeuvre Oeuvre) throws SQLException {
		if (Oeuvre == null) {
			throw new IllegalArgumentException("Une œuvre identifiée est requise pour créer un exemplaire.");
		}

		this.Etat = "en rayon";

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
		this.Etat = etat.toLowerCase(Locale.ROOT);
	}

	private Exemplaire(int id, String etat, String nomOeuvre) {
		this(id, etat);
		this.NomOeuvre = nomOeuvre;
	}

	/**
	 *
	 * @param Oeuvre
	 */
	public static Exemplaire Identifier(Oeuvre Oeuvre) throws SQLException {
		if (Oeuvre == null || Oeuvre.getId() <= 0) {
			throw new IllegalArgumentException("Une œuvre enregistrée est requise pour identifier un exemplaire disponible.");
		}

		String sql = "SELECT id, etat FROM exemplaire WHERE oeuvre_id = ? AND etat = 'en rayon' ORDER BY id LIMIT 1";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, Oeuvre.getId());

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

	public static List<Exemplaire> Rechercher(Oeuvre oeuvre) throws SQLException {
		if (oeuvre == null || oeuvre.getId() <= 0) {
			throw new IllegalArgumentException("Une œuvre enregistrée est requise pour rechercher ses exemplaires.");
		}

		String sql = "SELECT id, etat FROM exemplaire WHERE oeuvre_id = ? ORDER BY id";
		List<Exemplaire> exemplaires = new ArrayList<>();

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, oeuvre.getId());

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					exemplaires.add(new Exemplaire(rs.getInt("id"), rs.getString("etat"), oeuvre.getNom()));
				}
			}
		}
		return exemplaires;
	}

	public static List<Exemplaire> ListerTous() throws SQLException {
		String sql = "SELECT exemplaire.id, exemplaire.etat, oeuvre.nom AS nom_oeuvre "
				   + "FROM exemplaire JOIN oeuvre ON oeuvre.id = exemplaire.oeuvre_id ORDER BY exemplaire.id";
		List<Exemplaire> exemplaires = new ArrayList<>();

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {
			while (rs.next()) {
				exemplaires.add(new Exemplaire(rs.getInt("id"), rs.getString("etat"), rs.getString("nom_oeuvre")));
			}
		}
		return exemplaires;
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

		String etatMinuscule = etat.trim().toLowerCase(Locale.ROOT);
		if (!"en rayon".equals(etatMinuscule) && !"emprunté".equals(etatMinuscule)) {
			throw new IllegalArgumentException("L’état doit être « en rayon » ou « emprunté ».");
		}
		String sql = "UPDATE exemplaire SET etat = ? WHERE id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, etatMinuscule);
			pstmt.setInt(2, Id);

			if (pstmt.executeUpdate() == 0) {
				throw new IllegalStateException("Aucun exemplaire trouvé en base avec l'ID : " + Id);
			}
		}

		this.Etat = etatMinuscule;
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
	public String getNomOeuvre() { return NomOeuvre; }

}
