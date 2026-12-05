package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Reservation {

	private String Date_de_reservation;
	private String usagerEnregistre;
	private String oeuvreEnregistree;
	private int id;

	private Reservation(int id, String usager, String oeuvre, String date_De_Reservation) {
		this.id = id;
		this.usagerEnregistre = usager;
		this.oeuvreEnregistree = oeuvre;
		this.Date_de_reservation = date_De_Reservation;
	}

	/**
	 * 
	 * @param Usager
	 * @param Oeuvre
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

		this.usagerEnregistre = usager.getNom() + " " + usager.getPrenom();
		this.oeuvreEnregistree = oeuvre.getNom();
		this.Date_de_reservation = date_de_reservation;

		String sql = "INSERT INTO reservation (usager, oeuvre, date_de_reservation) "
				   + "VALUES (?, ?, ?) RETURNING id";

		try (Connection connection = Usager.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, this.usagerEnregistre);
			statement.setString(2, this.oeuvreEnregistree);
			statement.setString(3, this.Date_de_reservation);

			try (ResultSet result = statement.executeQuery()) {
				if (result.next()) {
					this.id = result.getInt("id");
				}
			}
		}
	}

	/**
	 * 
	 * @param DateReservation
	 */
	public Reservation Identifier(Usager usager, String dateReservation) throws SQLException {
		if (usager == null || usager.getNom() == null || usager.getNom().isBlank()
				|| usager.getPrenom() == null || usager.getPrenom().isBlank()
				|| dateReservation == null || dateReservation.isBlank()) {
			throw new IllegalArgumentException("Un usager valide et une date sont requis pour rechercher une réservation.");
		}

		String nomUsager = usager.getNom() + " " + usager.getPrenom();
		String sql = "SELECT id, usager, oeuvre, date_de_reservation FROM reservation "
				   + "WHERE usager = ? AND date_de_reservation = ? ORDER BY id";

		try (Connection connection = Usager.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, nomUsager);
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

	public int getId() { return id; }
	public String getUsager() { return usagerEnregistre; }
	public String getOeuvre() { return oeuvreEnregistree; }
	public String getDate_de_reservation() { return Date_de_reservation; }

}