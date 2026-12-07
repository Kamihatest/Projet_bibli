package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Emprunt {

	private int id;
	private String Date_emprunt;
	private String Date_rendu;
	private Usager Usager;
	private Oeuvre Oeuvre;
	private Exemplaire Exemplaire;

	/**
	 *
	 * @param Emprunt
	 * @param Usager
	 * @param Oeuvre
	 * @param Exemplaire
	 */
	public Emprunt(String Emprunt, Usager Usager, Oeuvre Oeuvre, Exemplaire Exemplaire) throws SQLException {
		if (Emprunt == null || Emprunt.isBlank() || Usager == null || Oeuvre == null || Exemplaire == null) {
			throw new IllegalArgumentException(
				"La date, l'usager, l'œuvre et l'exemplaire sont requis pour créer un emprunt."
			);
		}
		if (Usager.getId() <= 0 || Oeuvre.getId() <= 0 || Exemplaire.getId() == null) {
			throw new IllegalArgumentException("L'usager, l'œuvre et l'exemplaire doivent exister en base.");
		}

		this.Date_emprunt = Emprunt;
		this.Usager = Usager;
		this.Oeuvre = Oeuvre;
		this.Exemplaire = Exemplaire;

		String sql = "INSERT INTO emprunt (date_emprunt, usager_id, oeuvre_id, exemplaire_id) "
				   + "VALUES (?, ?, ?, ?) RETURNING id";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, this.Date_emprunt);
			pstmt.setInt(2, Usager.getId());
			pstmt.setInt(3, Oeuvre.getId());
			pstmt.setInt(4, Exemplaire.getId());

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					this.id = rs.getInt("id");
				}
			}
		}

		Exemplaire.ModifierExemplaire("emprunté");
	}

	private Emprunt(int id, String dateEmprunt, String dateRendu, Usager usager, Oeuvre oeuvre,
			Exemplaire exemplaire) {
		this.id = id;
		this.Date_emprunt = dateEmprunt;
		this.Date_rendu = dateRendu;
		this.Usager = usager;
		this.Oeuvre = oeuvre;
		this.Exemplaire = exemplaire;
	}

	/**
	 *
	 * @param id
	 */
	public static Emprunt Identifier(int id) throws SQLException {
		String dateEmprunt;
		String dateRendu;
		int usagerId;
		int oeuvreId;
		int exemplaireId;

		String sql = "SELECT date_emprunt, date_rendu, usager_id, oeuvre_id, exemplaire_id "
				   + "FROM emprunt WHERE id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (!rs.next()) {
					return null;
				}
				dateEmprunt = rs.getString("date_emprunt");
				dateRendu = rs.getString("date_rendu");
				usagerId = rs.getInt("usager_id");
				oeuvreId = rs.getInt("oeuvre_id");
				exemplaireId = rs.getInt("exemplaire_id");
			}
		}

		com.example.Usager usager = identifierUsagerParId(usagerId);
		com.example.Oeuvre oeuvre = identifierOeuvreParId(oeuvreId);
		com.example.Exemplaire exemplaire = com.example.Exemplaire.IdentifierExemplaire(exemplaireId);

		return new Emprunt(id, dateEmprunt, dateRendu, usager, oeuvre, exemplaire);
	}

	public static List<Emprunt> Rechercher(Integer idEmprunt, String mail, String nom, String prenom)
			throws SQLException {
		boolean rechercherMail = mail != null && !mail.isBlank();
		boolean rechercherNom = nom != null && !nom.isBlank();
		boolean rechercherPrenom = prenom != null && !prenom.isBlank();

		if (idEmprunt != null && idEmprunt <= 0) {
			throw new IllegalArgumentException("L'identifiant de l'emprunt doit être positif.");
		}
		if (rechercherNom != rechercherPrenom) {
			throw new IllegalArgumentException("Le nom et le prénom doivent être renseignés ensemble.");
		}
		if (idEmprunt == null && !rechercherMail && !rechercherNom) {
			return ListerTous();
		}

		StringBuilder sql = new StringBuilder(
			"SELECT e.id, e.date_emprunt, e.date_rendu, e.usager_id, e.oeuvre_id, e.exemplaire_id "
			+ "FROM emprunt e JOIN usager u ON u.id = e.usager_id WHERE 1 = 1");
		if (idEmprunt != null) {
			sql.append(" AND e.id = ?");
		}
		if (rechercherMail) {
			sql.append(" AND LOWER(u.mail) = ?");
		}
		if (rechercherNom) {
			sql.append(" AND LOWER(u.nom) = ? AND LOWER(u.prenom) = ?");
		}
		sql.append(" ORDER BY e.id");

		List<int[]> lignes = new ArrayList<>();
		List<String[]> dates = new ArrayList<>();
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
			int parametre = 1;
			if (idEmprunt != null) {
				pstmt.setInt(parametre++, idEmprunt);
			}
			if (rechercherMail) {
				pstmt.setString(parametre++, mail.trim().toLowerCase(Locale.ROOT));
			}
			if (rechercherNom) {
				pstmt.setString(parametre++, nom.trim().toLowerCase(Locale.ROOT));
				pstmt.setString(parametre, prenom.trim().toLowerCase(Locale.ROOT));
			}

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					lignes.add(new int[] {
						rs.getInt("id"),
						rs.getInt("usager_id"),
						rs.getInt("oeuvre_id"),
						rs.getInt("exemplaire_id")
					});
					dates.add(new String[] { rs.getString("date_emprunt"), rs.getString("date_rendu") });
				}
			}
		}

		List<Emprunt> emprunts = new ArrayList<>();
		for (int i = 0; i < lignes.size(); i++) {
			int[] identifiants = lignes.get(i);
			String[] datesEmprunt = dates.get(i);
			com.example.Usager usager = identifierUsagerParId(identifiants[1]);
			com.example.Oeuvre oeuvre = identifierOeuvreParId(identifiants[2]);
			com.example.Exemplaire exemplaire = com.example.Exemplaire.IdentifierExemplaire(identifiants[3]);
			emprunts.add(new Emprunt(
				identifiants[0], datesEmprunt[0], datesEmprunt[1], usager, oeuvre, exemplaire));
		}
		return emprunts;
	}

	public static List<Emprunt> ListerTous() throws SQLException {
		List<int[]> lignes = new ArrayList<>();
		List<String[]> dates = new ArrayList<>();

		String sql = "SELECT id, date_emprunt, date_rendu, usager_id, oeuvre_id, exemplaire_id "
				   + "FROM emprunt ORDER BY id";
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {
			while (rs.next()) {
				lignes.add(new int[] {
					rs.getInt("id"), rs.getInt("usager_id"), rs.getInt("oeuvre_id"), rs.getInt("exemplaire_id")
				});
				dates.add(new String[] { rs.getString("date_emprunt"), rs.getString("date_rendu") });
			}
		}

		List<Emprunt> emprunts = new ArrayList<>();
		for (int i = 0; i < lignes.size(); i++) {
			int[] identifiants = lignes.get(i);
			String[] datesEmprunt = dates.get(i);

			com.example.Usager usager = identifierUsagerParId(identifiants[1]);
			com.example.Oeuvre oeuvre = identifierOeuvreParId(identifiants[2]);
			com.example.Exemplaire exemplaire = com.example.Exemplaire.IdentifierExemplaire(identifiants[3]);

			emprunts.add(new Emprunt(identifiants[0], datesEmprunt[0], datesEmprunt[1], usager, oeuvre, exemplaire));
		}
		return emprunts;
	}

	public void DeclarerRendu(String etatExemplaire) throws SQLException {
		if (id <= 0) {
			throw new IllegalStateException("Impossible de déclarer le retour d'un emprunt sans identifiant en base.");
		}
		if (etatExemplaire == null || etatExemplaire.isBlank()) {
			throw new IllegalArgumentException("L'état de l'exemplaire rendu est requis.");
		}

		String etatMinuscule = etatExemplaire.trim().toLowerCase(Locale.ROOT);
		if (!"bon état".equals(etatMinuscule) && !"abîmé".equals(etatMinuscule)) {
			throw new IllegalArgumentException("L'état de l'exemplaire rendu doit être « bon état » ou « abîmé ».");
		}

		String dateRendu = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		String sql = "UPDATE emprunt SET date_rendu = ?, exemplaire_id = NULL WHERE id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, dateRendu);
			pstmt.setInt(2, id);

			if (pstmt.executeUpdate() == 0) {
				throw new IllegalStateException("Aucun emprunt trouvé en base avec l'ID : " + id);
			}
		}

		if ("abîmé".equals(etatMinuscule)) {
			Exemplaire.SupprimerExemplaire();
		} else {
			Exemplaire.ModifierExemplaire("en rayon");
		}
		this.Date_rendu = dateRendu;
		this.Exemplaire = null;
	}

	private static com.example.Usager identifierUsagerParId(int usagerId) throws SQLException {
		String sql = "SELECT mail FROM usager WHERE id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, usagerId);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return com.example.Usager.IdentifierParMail(rs.getString("mail"));
				}
			}
		}
		return null;
	}

	private static com.example.Oeuvre identifierOeuvreParId(int oeuvreId) throws SQLException {
		String sql = "SELECT nom, auteur FROM oeuvre WHERE id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, oeuvreId);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return com.example.Oeuvre.Identifier(rs.getString("nom"), rs.getString("auteur"));
				}
			}
		}
		return null;
	}

	public int getId() { return id; }
	public String getDate_emprunt() { return Date_emprunt; }
	public String getDate_rendu() { return Date_rendu; }
	public Usager getUsager() { return Usager; }
	public Oeuvre getOeuvre() { return Oeuvre; }
	public Exemplaire getExemplaire() { return Exemplaire; }

}
