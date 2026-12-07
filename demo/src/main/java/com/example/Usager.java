package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.postgresql.util.PSQLException;

public class Usager {

    private static final String CONTRAINTE_MAIL_UNIQUE = "usager_email_lower_unique_idx";

    private int id;
    private String Date_de_Cotisation;
    private String Nom;
    private String Prenom;
    private String Mail;
    private String Telephone;

    public Usager(String Date_de_cotisation, String Nom, String Prenom, String Mail, String Telephone)
            throws SQLException {
        this.Date_de_Cotisation = Date_de_cotisation;
        this.Nom = Nom == null ? null : Nom.toLowerCase(Locale.ROOT);
        this.Prenom = Prenom == null ? null : Prenom.toLowerCase(Locale.ROOT);
        this.Mail = Mail == null ? null : Mail.toLowerCase(Locale.ROOT);
        this.Telephone = Telephone == null ? null : Telephone.toLowerCase(Locale.ROOT);

        verifierMailUnique(this.Mail, 0);
        String sql = "INSERT INTO usager (date_de_cotisation, nom, prenom, mail, telephone) "
                   + "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = DatabaseConnection.getConnection();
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
        } catch (SQLException e) {
            if (estViolationMailUnique(e)) {
                throw new IllegalStateException("Un usager avec cet e-mail existe déjà.", e);
            }
            throw e;
        }
        System.out.println("Usager créé en base avec l'ID : " + this.id);
    }

    private Usager(int id, String Date_de_cotisation, String Nom, String Prenom, String Mail, String Telephone) {
        this.id = id;
        this.Date_de_Cotisation = Date_de_cotisation;
        this.Nom = Nom == null ? null : Nom.toLowerCase(Locale.ROOT);
        this.Prenom = Prenom == null ? null : Prenom.toLowerCase(Locale.ROOT);
        this.Mail = Mail == null ? null : Mail.toLowerCase(Locale.ROOT);
        this.Telephone = Telephone == null ? null : Telephone.toLowerCase(Locale.ROOT);
    }

    public static Usager Identifier(String Nom, String Prenom) throws SQLException {
        if (Nom == null || Nom.isBlank() || Prenom == null || Prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont requis pour rechercher un usager.");
        }

        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone "
                   + "FROM usager WHERE LOWER(nom) = ? AND LOWER(prenom) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, Nom.toLowerCase(Locale.ROOT));
            pstmt.setString(2, Prenom.toLowerCase(Locale.ROOT));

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

    public static List<Usager> Rechercher(String nom, String prenom) throws SQLException {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont requis pour rechercher des usagers.");
        }

        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone "
                   + "FROM usager WHERE LOWER(nom) = ? AND LOWER(prenom) = ? ORDER BY id";
        List<Usager> usagers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nom.toLowerCase(Locale.ROOT));
            pstmt.setString(2, prenom.toLowerCase(Locale.ROOT));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    usagers.add(new Usager(
                        rs.getInt("id"),
                        rs.getString("date_de_cotisation"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("mail"),
                        rs.getString("telephone")
                    ));
                }
            }
        }
        return usagers;
    }

    public static List<Usager> ListerTous() throws SQLException {
        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone FROM usager ORDER BY id";
        List<Usager> usagers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                usagers.add(new Usager(
                    rs.getInt("id"),
                    rs.getString("date_de_cotisation"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("mail"),
                    rs.getString("telephone")
                ));
            }
        }
        return usagers;
    }

    public static Usager IdentifierParMail(String Mail) throws SQLException {
        if (Mail == null || Mail.isBlank()) {
            throw new IllegalArgumentException("Un mail est requis pour rechercher un usager.");
        }

        String sql = "SELECT id, date_de_cotisation, nom, prenom, mail, telephone "
                   + "FROM usager WHERE LOWER(mail) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, Mail.toLowerCase(Locale.ROOT));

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

        String dateEffective = valeurOuActuelle(Date_de_Cotisation, this.Date_de_Cotisation);
        String nomEffectif = valeurOuActuelle(Nom, this.Nom);
        String prenomEffectif = valeurOuActuelle(Prenom, this.Prenom);
        String mailEffectif = valeurOuActuelle(Mail, this.Mail);
        String telephoneEffectif = valeurOuActuelle(Telephone, this.Telephone);

        String nomMinuscule = nomEffectif == null ? null : nomEffectif.toLowerCase(Locale.ROOT);
        String prenomMinuscule = prenomEffectif == null ? null : prenomEffectif.toLowerCase(Locale.ROOT);
        String mailMinuscule = mailEffectif == null ? null : mailEffectif.toLowerCase(Locale.ROOT);
        String telephoneMinuscule = telephoneEffectif == null ? null : telephoneEffectif.toLowerCase(Locale.ROOT);
        verifierMailUnique(mailMinuscule, id);
        String sql = "UPDATE usager SET date_de_cotisation = ?, nom = ?, prenom = ?, mail = ?, telephone = ? "
                   + "WHERE id = ?";

        try {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, dateEffective);
                pstmt.setString(2, nomMinuscule);
                pstmt.setString(3, prenomMinuscule);
                pstmt.setString(4, mailMinuscule);
                pstmt.setString(5, telephoneMinuscule);
                pstmt.setInt(6, id);

                if (pstmt.executeUpdate() == 0) {
                    throw new IllegalStateException("Aucun usager trouvé en base avec l'ID : " + id);
                }
            }
        } catch (SQLException e) {
            if (estViolationMailUnique(e)) {
                throw new IllegalStateException("Un usager avec cet e-mail existe déjà.", e);
            }
            throw e;
        }

        this.Date_de_Cotisation = dateEffective;
        this.Nom = nomMinuscule;
        this.Prenom = prenomMinuscule;
        this.Mail = mailMinuscule;
        this.Telephone = telephoneMinuscule;
    }

    private static String valeurOuActuelle(String valeur, String valeurActuelle) {
        return valeur == null || valeur.isBlank() ? valeurActuelle : valeur;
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
            sql = "DELETE FROM usager WHERE LOWER(mail) = ?";
        } else {
            if (Nom == null || Nom.isBlank() || Prenom == null || Prenom.isBlank()) {
                throw new IllegalArgumentException(
                    "Un mail est requis, ou à défaut le nom et le prénom."
                );
            }
            sql = "DELETE FROM usager WHERE LOWER(nom) = ? AND LOWER(prenom) = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (Mail != null && !Mail.isBlank()) {
                pstmt.setString(1, Mail.toLowerCase(Locale.ROOT));
            } else {
                pstmt.setString(1, Nom.toLowerCase(Locale.ROOT));
                pstmt.setString(2, Prenom.toLowerCase(Locale.ROOT));
            }
            pstmt.executeUpdate();
        }
    }

    private static void verifierMailUnique(String mail, int idExclu) throws SQLException {
        if (mail == null) {
            return;
        }

        String sql = "SELECT 1 FROM usager WHERE LOWER(mail) = ? AND id <> ? LIMIT 1";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mail);
            statement.setInt(2, idExclu);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    throw new IllegalStateException("Un usager avec cet e-mail existe déjà.");
                }
            }
        }
    }

    private static boolean estViolationMailUnique(SQLException erreur) {
        if (erreur instanceof PSQLException postgresErreur
                && postgresErreur.getServerErrorMessage() != null) {
            return CONTRAINTE_MAIL_UNIQUE.equals(
                postgresErreur.getServerErrorMessage().getConstraint()
            );
        }
        return false;
    }

}