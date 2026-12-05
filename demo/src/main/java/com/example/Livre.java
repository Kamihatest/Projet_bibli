package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Livre extends Oeuvre {

	private int Delai_de_rendu = 30;

	/**
	 *
	 * @param Nom
	 * @param Auteur
	 * @param nbResa
	 */
	public Livre(String Nom, String Auteur, int nbResa) throws SQLException {
		super(Nom, Auteur, nbResa);
		persisterOeuvre();

		String sql = "INSERT INTO livre (oeuvre_id) VALUES (?)";
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, getId());
			pstmt.executeUpdate();
		}
	}

	public int getDelai_de_rendu() { return Delai_de_rendu; }

}
