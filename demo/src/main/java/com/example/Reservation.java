package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Reservation {

	private String Date_de_reservation;
	private String usagerEnregistre;
	private String oeuvreEnregistree;
	private int id;

	private Reservation(int id, String usager, String oeuvre, String date_De_Reservation) {
		this.id = id;
		this.usagerEnregistre = usager.toLowerCase(Locale.ROOT);
		this.oeuvreEnregistree = oeuvre.toLowerCase(Locale.ROOT);
		this.Date_de_reservation = date_De_Reservation;
	}

	/**
	 * 
	 * @param usager
	 * @param oeuvre
	 * @param date_de_reservation
	 */
	public Reservation(Usager usager, Oeuvre oeuvre, String date_de_reservation) throws SQLException {
		if (usager == null || oeuvre == null || date_de_reservation == null || date_de_reservation.isBlank()) {
			throw new IllegalArgumentException("Un usager, une œuvre et une date de réservation sont requis.");
		}
		if (usager.getNom() == null || usager.getNom().isBlank()
				|| usager.getPrenom() == null || usager.getPrenom().isBlank()
				|| oeuvre.getNom() == null || oeuvre.getNom().isBlank()) {
			throw new IllegalArgumentException("L'usager et l'œuvre doivent avoir un nom.");
		}
		if (usager.getId() <= 0 || oeuvre.getId() <= 0) {
			throw new IllegalArgumentException("L'usager et l'œuvre doivent exister en base.");
		}

		this.usagerEnregistre = (usager.getNom() + " " + usager.getPrenom()).toLowerCase(Locale.ROOT);
		this.oeuvreEnregistree = oeuvre.getNom().toLowerCase(Locale.ROOT);
		this.Date_de_reservation = date_de_reservation;

		String insertSql = "INSERT INTO reservation (usager, oeuvre, date_de_reservation) "
						 + "VALUES (?, ?, ?) RETURNING id";
		String updateSql = "UPDATE oeuvre SET nb_resa = nb_resa + 1 WHERE id = ? AND LOWER(nom) = ?";

		try (Connection connection = DatabaseConnection.getConnection()) {
			connection.setAutoCommit(false);
			try {
				int reservationId;
				try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
					statement.setString(1, this.usagerEnregistre);
					statement.setString(2, this.oeuvreEnregistree);
					statement.setString(3, this.Date_de_reservation);

					try (ResultSet result = statement.executeQuery()) {
						if (!result.next()) {
							throw new SQLException("L'insertion de la réservation n'a retourné aucun identifiant.");
						}
						reservationId = result.getInt("id");
					}
				}

				try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
					statement.setInt(1, oeuvre.getId());
					statement.setString(2, this.oeuvreEnregistree);
					if (statement.executeUpdate() != 1) {
						throw new SQLException("Impossible de mettre à jour le compteur de l'œuvre.");
					}
				}

				connection.commit();
				this.id = reservationId;
			} catch (SQLException | RuntimeException e) {
				rollback(connection, e);
				throw e;
			}
		}
	}

	/**
	 *
	 * @param usager
	 * @param dateReservation
	 */
	public Reservation Identifier(Usager usager, String dateReservation) throws SQLException {
		if (usager == null || usager.getNom() == null || usager.getNom().isBlank()
				|| usager.getPrenom() == null || usager.getPrenom().isBlank()
				|| dateReservation == null || dateReservation.isBlank()) {
			throw new IllegalArgumentException("Un usager valide et une date sont requis pour rechercher une réservation.");
		}

		String nomUsager = usager.getNom() + " " + usager.getPrenom();
		String sql = "SELECT id, usager, oeuvre, date_de_reservation FROM reservation "
				   + "WHERE LOWER(usager) = ? AND date_de_reservation = ? ORDER BY id";

		try (Connection connection = DatabaseConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, nomUsager.toLowerCase(Locale.ROOT));
			statement.setString(2, dateReservation);

			try (ResultSet result = statement.executeQuery()) {
				if (!result.next()) {
					return null;
				}

				Reservation reservation = new Reservation(
					result.getInt("id"),
					result.getString("usager"),
					result.getString("oeuvre"),
					result.getString("date_de_reservation")
				);
				if (result.next()) {
					throw new SQLException(
						"Plusieurs réservations correspondent à cet usager et à cette date."
					);
				}
				return reservation;
			}
		}
	}

	public static List<Reservation> Rechercher(String mailUsager, String nomOeuvre) throws SQLException {
		boolean rechercherUsager = mailUsager != null && !mailUsager.isBlank();
		boolean rechercherOeuvre = nomOeuvre != null && !nomOeuvre.isBlank();
		if (!rechercherUsager && !rechercherOeuvre) {
			throw new IllegalArgumentException(
				"Un e-mail d'usager ou un titre d'œuvre est requis pour rechercher des réservations."
			);
		}

		String nomCompletUsager = null;
		if (rechercherUsager) {
			Usager usager = Usager.IdentifierParMail(mailUsager.trim());
			if (usager == null) {
				return new ArrayList<>();
			}
			nomCompletUsager = (usager.getNom() + " " + usager.getPrenom()).toLowerCase(Locale.ROOT);
		}

		StringBuilder sql = new StringBuilder(
			"SELECT id, usager, oeuvre, date_de_reservation FROM reservation WHERE 1 = 1");
		if (rechercherUsager) {
			sql.append(" AND LOWER(usager) = ?");
		}
		if (rechercherOeuvre) {
			sql.append(" AND LOWER(oeuvre) = ?");
		}
		sql.append(" ORDER BY id");
		List<Reservation> reservations = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql.toString())) {
			int parametre = 1;
			if (rechercherUsager) {
				statement.setString(parametre++, nomCompletUsager);
			}
			if (rechercherOeuvre) {
				statement.setString(parametre, nomOeuvre.trim().toLowerCase(Locale.ROOT));
			}

			try (ResultSet result = statement.executeQuery()) {
				while (result.next()) {
					reservations.add(new Reservation(
						result.getInt("id"),
						result.getString("usager"),
						result.getString("oeuvre"),
						result.getString("date_de_reservation")
					));
				}
			}
		}
		return reservations;
	}

	public static List<Reservation> ListerToutes() throws SQLException {
		String sql = "SELECT id, usager, oeuvre, date_de_reservation FROM reservation ORDER BY id";
		List<Reservation> reservations = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql);
			 ResultSet result = statement.executeQuery()) {
			while (result.next()) {
				reservations.add(new Reservation(
					result.getInt("id"),
					result.getString("usager"),
					result.getString("oeuvre"),
					result.getString("date_de_reservation")
				));
			}
		}
		return reservations;
	}

	public static boolean SupprimerReservation(int id) throws SQLException {
		if (id <= 0) {
			throw new IllegalArgumentException("Un identifiant de réservation valide est requis.");
		}

		try (Connection connection = DatabaseConnection.getConnection()) {
			connection.setAutoCommit(false);
			try {
				String nomOeuvre;
				try (PreparedStatement statement = connection.prepareStatement(
						"SELECT oeuvre FROM reservation WHERE id = ? FOR UPDATE")) {
					statement.setInt(1, id);
					try (ResultSet result = statement.executeQuery()) {
						if (!result.next()) {
							connection.commit();
							return false;
						}
						nomOeuvre = result.getString("oeuvre");
					}
				}

				int oeuvreId;
				try (PreparedStatement statement = connection.prepareStatement(
						"SELECT id FROM oeuvre WHERE LOWER(nom) = ? ORDER BY id FOR UPDATE")) {
					statement.setString(1, nomOeuvre.toLowerCase(Locale.ROOT));
					try (ResultSet result = statement.executeQuery()) {
						if (!result.next()) {
							throw new SQLException("Aucune œuvre trouvée pour cette réservation.");
						}
						oeuvreId = result.getInt("id");
						if (result.next()) {
							throw new SQLException(
								"Plusieurs œuvres portent ce titre; la réservation ne peut pas être supprimée sans ambiguïté."
							);
						}
					}
				}

				try (PreparedStatement statement = connection.prepareStatement(
						"UPDATE oeuvre SET nb_resa = nb_resa - 1 WHERE id = ? AND nb_resa > 0")) {
					statement.setInt(1, oeuvreId);
					if (statement.executeUpdate() != 1) {
						throw new SQLException("Le compteur de réservations de l'œuvre est déjà à zéro.");
					}
				}

				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM reservation WHERE id = ?")) {
					statement.setInt(1, id);
					if (statement.executeUpdate() != 1) {
						throw new SQLException("La réservation n'a pas pu être supprimée.");
					}
				}

				connection.commit();
				return true;
			} catch (SQLException | RuntimeException e) {
				rollback(connection, e);
				throw e;
			}
		}
	}

	private static void rollback(Connection connection, Exception cause) {
		try {
			connection.rollback();
		} catch (SQLException rollbackError) {
			cause.addSuppressed(rollbackError);
		}
	}

	public int getId() { return id; }
	public String getUsager() { return usagerEnregistre; }
	public String getOeuvre() { return oeuvreEnregistree; }
	public String getDate_de_reservation() { return Date_de_reservation; }

}