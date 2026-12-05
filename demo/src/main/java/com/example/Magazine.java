package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Locale;

public class Magazine extends Oeuvre {

	private String Numero;
	private int Delai_de_rendu = 10;

	/**
	 *
	 * @param Nom
	 * @param Auteur
	 * @param nbResa
	 * @param Numero
	 */
	public Magazine(String Nom, String Auteur, int nbResa, String Numero) throws SQLException {
		super(Nom, Auteur, nbResa);
		if (Numero == null || Numero.isBlank()) {
			throw new IllegalArgumentException("Un numéro est requis pour créer un magazine.");
		}
		this.Numero = Numero.toLowerCase(Locale.ROOT);
		persisterOeuvre();

		String sql = "INSERT INTO magazine (oeuvre_id, numero) VALUES (?, ?)";
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, getId());
			pstmt.setString(2, this.Numero);
			pstmt.executeUpdate();
		}
	}

	public String getNumero() { return Numero; }
	public int getDelai_de_rendu() { return Delai_de_rendu; }

}
