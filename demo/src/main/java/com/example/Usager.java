package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Usager {

    // Paramètres de connexion à la base PostgreSQL "Bibliotheque"
    private static final String URL = "jdbc:postgresql://localhost:5432/Bibliotheque";
    private static final String USER = "postgres";
    private static final String PASSWORD = "36?>b=nO7qK0"; 

    private int id;
    private String Date_de_Cotisation;
    private String Nom;
    private String Prenom;
    private String Mail;
    private String Telephone;

    /**
     * Constructeur : initialise l'objet Usager et l'insère directement dans la base PostgreSQL.
     *
     * @param Date_de_cotisation
     * @param Nom
     * @param Prenom
     * @param Mail
     * @param Telephone
     */
    public Usager(String Date_de_cotisation, String Nom, String Prenom, String Mail, String Telephone) {
        this.Date_de_Cotisation = Date_de_cotisation;
        this.Nom = Nom;
        this.Prenom = Prenom;
        this.Mail = Mail;
        this.Telephone = Telephone;

        String sql = "INSERT INTO usager (date_de_cotisation, nom, prenom, mail, telephone) "
                   + "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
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

    // Constructeur privé utilisé en interne par Identifier() pour reconstruire l'objet sans réinsérer en base
    private Usager(int id, String Date_de_cotisation, String Nom, String Prenom, String Mail, String Telephone) {
        this.id = id;
        this.Date_de_Cotisation = Date_de_cotisation;
        this.Nom = Nom;
        this.Prenom = Prenom;
        this.Mail = Mail;
        this.Telephone = Telephone;
    }

    /**
     * Recherche un usager par son nom dans la base PostgreSQL.
     *
     * @param Nom
     * @return L'objet Usager trouvé, ou null si aucun résultat
     */
    public Usager Identifier(String Nom) {
        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone "
                   + "FROM usager WHERE nom = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, Nom);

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

        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de l'usager : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Getters
    public int getid() { return id; }
    public String getDate_de_Cotisation() { return Date_de_Cotisation; }
    public String getNom() { return Nom; }
    public String getPrenom() { return Prenom; }
    public String getMail() { return Mail; }
    public String getTelephone() { return Telephone; }
}