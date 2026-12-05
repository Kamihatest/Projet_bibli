package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class Usager {

    private static final Properties props = new Properties();

    // Chargement automatique du fichier config.properties au démarrage de la classe
    static {
        try (InputStream input = Usager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("Fichier config.properties introuvable dans src/main/resources !");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture de config.properties", e);
        }
    }

    private int id;
    private String Date_de_Cotisation;
    private String Nom;
    private String Prenom;
    private String Mail;
    private String Telephone;

    public Usager(String Date_de_cotisation, String Nom, String Prenom, String Mail, String Telephone) {
        this.Date_de_Cotisation = Date_de_cotisation;
        this.Nom = Nom;
        this.Prenom = Prenom;
        this.Mail = Mail;
        this.Telephone = Telephone;

        String sql = "INSERT INTO usager (date_de_cotisation, nom, prenom, mail, telephone) "
                   + "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, this.Date_de_Cotisation);
            pstmt.setString(2, this.Nom);
            pstmt.setString(3, this.Prenom);
            pstmt.setString(4, this.Mail);
            pstmt.setString(5, this.Telephone);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.id = rs.getInt("id");
                }
            }
            System.out.println("Usager créé en base avec l'ID : " + this.id);

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion de l'usager en base : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Usager(int id, String Date_de_cotisation, String Nom, String Prenom, String Mail, String Telephone) {
        this.id = id;
        this.Date_de_Cotisation = Date_de_cotisation;
        this.Nom = Nom;
        this.Prenom = Prenom;
        this.Mail = Mail;
        this.Telephone = Telephone;
    }

    public Usager Identifier(String Nom, String Prenom) throws SQLException {
        if (Nom == null || Nom.isBlank() || Prenom == null || Prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont requis pour rechercher un usager.");
        }

        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone "
                   + "FROM usager WHERE nom = ? AND prenom = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, Nom);
            pstmt.setString(2, Prenom);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Usager(
                        rs.getInt("id"),
                        rs.getString("date_de_cotisation"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("mail"),
                        rs.getString("telephone")
                    );
                }
            }
        }
        return null;
    }

    public Usager IdentifierParMail(String Mail) throws SQLException {
        if (Mail == null || Mail.isBlank()) {
            throw new IllegalArgumentException("Un mail est requis pour rechercher un usager.");
        }

        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone "
                   + "FROM usager WHERE mail = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, Mail);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Usager(
                        rs.getInt("id"),
                        rs.getString("date_de_cotisation"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("mail"),
                        rs.getString("telephone")
                    );
                }
            }
        }
        return null;
    }

    // Méthode centralisée pour ouvrir la connexion avec les identifiants masqués
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password")
        );
    }

    // Getters
    public int getId() { return id; }
    public String getDate_de_Cotisation() { return Date_de_Cotisation; }
    public String getNom() { return Nom; }
    public String getPrenom() { return Prenom; }
    public String getMail() { return Mail; }
    public String getTelephone() { return Telephone; }


	/**
	 * 
	 * @param Date_de_Cotisation
	 * @param Nom
	 * @param Prenom
	 * @param Mail
	 * @param Telephone
	 */
	public void ModifierUsager(String Date_de_Cotisation, String Nom, String Prenom, String Mail, String Telephone)
            throws SQLException {
        if (id <= 0) {
            throw new IllegalStateException("Impossible de modifier un usager sans identifiant en base.");
        }

        String sql = "UPDATE usager SET date_de_cotisation = ?, nom = ?, prenom = ?, mail = ?, telephone = ? "
                   + "WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, Date_de_Cotisation);
            pstmt.setString(2, Nom);
            pstmt.setString(3, Prenom);
            pstmt.setString(4, Mail);
            pstmt.setString(5, Telephone);
            pstmt.setInt(6, id);

            if (pstmt.executeUpdate() == 0) {
                throw new IllegalStateException("Aucun usager trouvé en base avec l'ID : " + id);
            }
        }

        this.Date_de_Cotisation = Date_de_Cotisation;
        this.Nom = Nom;
        this.Prenom = Prenom;
        this.Mail = Mail;
        this.Telephone = Telephone;
    }

	/**
	 * 
	 * @param Nom
	 * @param Prenom
	 * @param Mail
	 */
	public void SupprimerUsager(String Nom, String Prenom, String Mail) throws SQLException {
        String sql;
        if (Mail != null && !Mail.isBlank()) {
            sql = "DELETE FROM usager WHERE mail = ?";
        } else {
            if (Nom == null || Nom.isBlank() || Prenom == null || Prenom.isBlank()) {
                throw new IllegalArgumentException(
                    "Un mail est requis, ou à défaut le nom et le prénom."
                );
            }
            sql = "DELETE FROM usager WHERE nom = ? AND prenom = ?";
        }

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (Mail != null && !Mail.isBlank()) {
                pstmt.setString(1, Mail);
            } else {
                pstmt.setString(1, Nom);
                pstmt.setString(2, Prenom);
            }
            pstmt.executeUpdate();
        }
    }

}