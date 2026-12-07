package com.example;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class IHM extends Application {

	private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd-MM-uuuu")
			.withResolverStyle(ResolverStyle.STRICT);
	private final Gestion gestion = new Gestion();
	private final BorderPane root = new BorderPane();
	private final Label status = new Label("Prêt");
	private final List<Runnable> rafraichisseursPage = new ArrayList<>();

	@Override
	public void start(Stage stage) {
		root.getStyleClass().add("app-root");
		root.setLeft(creerNavigation());
		root.setCenter(creerAccueil());
		root.setBottom(creerBarreEtat());

		Scene scene = new Scene(root, 1100, 760);
		scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
		stage.setTitle("Bibliothèque");
		stage.setMinWidth(900);
		stage.setMinHeight(650);
		stage.setScene(scene);
		stage.show();
	}

	private VBox creerNavigation() {
		VBox menu = new VBox(10);
		menu.getStyleClass().add("sidebar");
		menu.setPadding(new Insets(28, 18, 24, 18));
		menu.setPrefWidth(230);

		Label logo = new Label("BIBLIOTHÈQUE");
		logo.getStyleClass().add("logo");
		Label sousTitre = new Label("Gestion de collection");
		sousTitre.getStyleClass().add("sidebar-subtitle");
		Button accueil = boutonNavigation("Accueil", () -> root.setCenter(creerAccueil()));

		menu.getChildren().addAll(logo, sousTitre, accueil);
		for (String section : new String[] {"Usager", "Oeuvre", "Exemplaire", "Reservation", "Emprunt"}) {
			menu.getChildren().add(boutonNavigation(section, () -> afficherPage(section)));
		}
		return menu;
	}

	private VBox creerAccueil() {
		rafraichisseursPage.clear();
		VBox page = creerPage(
			"Bienvenue dans votre bibliothèque",
			"Choisissez une rubrique pour gérer les usagers, les œuvres et les opérations."
		);
		FlowPane cartes = new FlowPane(14, 14);
		cartes.setPrefWrapLength(790);
		cartes.setMaxWidth(Double.MAX_VALUE);
		cartes.setAlignment(Pos.CENTER);
		for (String section : new String[] {"Usager", "Oeuvre", "Exemplaire", "Reservation", "Emprunt"}) {
			Button carte = new Button(section);
			carte.getStyleClass().add("home-card");
			carte.setPrefSize(245, 120);
			carte.setOnAction(event -> afficherPage(section));
			cartes.getChildren().add(carte);
		}
		page.getChildren().add(cartes);
		return page;
	}

	private void afficherPage(String section) {
		rafraichisseursPage.clear();
		switch (section) {
			case "Usager":
				root.setCenter(conteneurScrollable(creerPageUsager()));
				break;
			case "Oeuvre":
				root.setCenter(conteneurScrollable(creerPageOeuvre()));
				break;
			case "Exemplaire":
				root.setCenter(conteneurScrollable(creerPageExemplaire()));
				break;
			case "Reservation":
				root.setCenter(conteneurScrollable(creerPageReservation()));
				break;
			case "Emprunt":
				root.setCenter(conteneurScrollable(creerPageEmprunt()));
				break;
			default:
				root.setCenter(creerAccueil());
		}
	}

	private VBox creerPageUsager() {
		VBox page = creerPage("Usagers", "Créer, modifier ou supprimer un usager.");

		TextField nomRecherche = champ("Nom");
		TextField prenomRecherche = champ("Prénom");
		TableView<Usager> usagers = tableau();
		usagers.getColumns().addAll(
			colonne("ID", usager -> Integer.toString(usager.getId())),
			colonne("Cotisation", usager -> dateAffichage(usager.getDate_de_Cotisation())),
			colonne("Nom", Usager::getNom),
			colonne("Prénom", Usager::getPrenom),
			colonne("E-mail", Usager::getMail),
			colonne("Téléphone", Usager::getTelephone)
		);
		chargerTout(usagers, gestion::ListerUsagers);
		page.getChildren().add(formulaire("Rechercher un usager",
			rangee(champEtiquete("Nom", nomRecherche), champEtiquete("Prénom", prenomRecherche)),
			"Rechercher", "Recherche terminée.",
			() -> usagers.getItems().setAll(
				gestion.RechercherUsagers(valeur(nomRecherche), valeur(prenomRecherche))), false));
		page.getChildren().add(panneauTableau("Résultats", usagers));

		TextField dateCreation = champDate();
		TextField nomCreation = champ("Nom");
		TextField prenomCreation = champ("Prénom");
		TextField mailCreation = champ("Adresse e-mail");
		TextField telephoneCreation = champ("Téléphone");
		page.getChildren().add(formulaire("Créer un usager",
			rangee(champEtiquete("Date de cotisation", dateCreation),
				champEtiquete("Nom", nomCreation), champEtiquete("Prénom", prenomCreation)),
			rangee(champEtiquete("E-mail", mailCreation), champEtiquete("Téléphone", telephoneCreation)),
			"Créer", "Usager créé.",
			() -> gestion.CreeUsager(dateSaisie(dateCreation), valeur(nomCreation), valeur(prenomCreation),
				valeur(mailCreation), valeur(telephoneCreation)), true));

		TextField mailActuel = champ("E-mail actuel");
		TextField dateModification = champDate();
		TextField nomModification = champ("Nouveau nom");
		TextField prenomModification = champ("Nouveau prénom");
		TextField nouveauMail = champ("Nouvel e-mail");
		TextField telephoneModification = champ("Nouveau téléphone");
		page.getChildren().add(formulaire("Modifier un usager",
			rangee(champEtiquete("E-mail actuel (identifiant)", mailActuel),
				champEtiquete("Date de cotisation", dateModification)),
			rangee(champEtiquete("Nom", nomModification), champEtiquete("Prénom", prenomModification)),
			rangee(champEtiquete("Nouvel e-mail", nouveauMail),
				champEtiquete("Téléphone", telephoneModification)),
			"Modifier", "Usager modifié.",
			() -> gestion.ModifierUsager(valeur(mailActuel), dateSaisie(dateModification),
				valeur(nomModification), valeur(prenomModification), valeur(nouveauMail),
				valeur(telephoneModification)), true));

		TextField nomSuppression = champ("Nom (si aucun e-mail)");
		TextField prenomSuppression = champ("Prénom (si aucun e-mail)");
		TextField mailSuppression = champ("E-mail (prioritaire)");
		page.getChildren().add(formulaire("Supprimer un usager",
			rangee(champEtiquete("Nom", nomSuppression),
				champEtiquete("Prénom", prenomSuppression), champEtiquete("E-mail", mailSuppression)),
			"Supprimer", "Usager supprimé.",
			() -> gestion.SupprimerUsager(valeur(nomSuppression), valeur(prenomSuppression),
				valeur(mailSuppression)), true));
		return page;
	}

	private VBox creerPageOeuvre() {
		VBox page = creerPage("Œuvres", "Ajouter ou supprimer un livre ou un magazine.");

		TextField nomRecherche = champ("Titre");
		TextField auteurRecherche = champ("Auteur");
		TableView<Oeuvre> oeuvres = tableau();
		oeuvres.getColumns().addAll(
			colonne("ID", oeuvre -> Integer.toString(oeuvre.getId())),
			colonne("Titre", Oeuvre::getNom),
			colonne("Auteur", Oeuvre::getAuteur),
			colonne("Réservations", oeuvre -> Integer.toString(oeuvre.getNbResa()))
		);
		chargerTout(oeuvres, gestion::ListerOeuvres);
		page.getChildren().add(formulaire("Rechercher une œuvre",
			rangee(champEtiquete("Titre", nomRecherche), champEtiquete("Auteur", auteurRecherche)),
			"Rechercher", "Recherche terminée.",
			() -> oeuvres.getItems().setAll(
				gestion.RechercherOeuvres(valeur(nomRecherche), valeur(auteurRecherche))), false));
		page.getChildren().add(panneauTableau("Résultats", oeuvres));

		TextField nom = champ("Titre");
		TextField auteur = champ("Auteur");
		ComboBox<String> type = new ComboBox<>();
		type.getItems().addAll("Livre", "Magazine");
		type.setValue("Livre");
		type.setMaxWidth(Double.MAX_VALUE);
		TextField numero = champ("Numéro du magazine (si applicable)");
		page.getChildren().add(formulaire("Créer une œuvre",
			rangee(champEtiquete("Titre", nom), champEtiquete("Auteur", auteur)),
			rangee(champEtiquete("Type", type), champEtiquete("Numéro", numero)),
			"Créer", "Œuvre créée.",
			() -> gestion.CreeOeuvre(valeur(nom), valeur(auteur), type.getValue(), valeur(numero)), true));

		TextField nomSuppression = champ("Titre");
		TextField auteurSuppression = champ("Auteur");
		page.getChildren().add(formulaire("Supprimer une œuvre",
			rangee(champEtiquete("Titre", nomSuppression), champEtiquete("Auteur", auteurSuppression)),
			"Supprimer", "Œuvre supprimée.",
			() -> gestion.SupprimerOeuvre(valeur(nomSuppression), valeur(auteurSuppression)), true));
		return page;
	}

	private VBox creerPageExemplaire() {
		VBox page = creerPage("Exemplaires", "Créer, modifier ou supprimer les exemplaires d’une œuvre.");

		TextField nomRecherche = champ("Titre de l’œuvre");
		TextField auteurRecherche = champ("Auteur");
		TableView<Exemplaire> exemplaires = tableau();
		exemplaires.getColumns().addAll(
			colonne("ID", exemplaire -> Integer.toString(exemplaire.getId())),
			colonne("Titre", exemplaire -> exemplaire.getNomOeuvre() == null ? "" : exemplaire.getNomOeuvre()),
			colonne("État", Exemplaire::getEtat)
		);
		chargerTout(exemplaires, gestion::ListerExemplaires);
		page.getChildren().add(formulaire("Rechercher les exemplaires d’une œuvre",
			rangee(champEtiquete("Titre", nomRecherche), champEtiquete("Auteur", auteurRecherche)),
			"Rechercher", "Recherche terminée.",
			() -> exemplaires.getItems().setAll(
				gestion.RechercherExemplaires(valeur(nomRecherche), valeur(auteurRecherche))), false));
		page.getChildren().add(panneauTableau("Résultats", exemplaires, "Supprimer la sélection",
			"Exemplaire supprimé.", () -> {
				Exemplaire selection = exemplaires.getSelectionModel().getSelectedItem();
				if (selection == null) {
					throw new IllegalStateException("Sélectionne un exemplaire dans le tableau.");
				}
				gestion.SupprimerExemplaire(selection.getId());
				exemplaires.getItems().remove(selection);
			}, true, nomRecherche, auteurRecherche));

		TextField nomOeuvre = champ("Titre de l’œuvre");
		TextField auteur = champ("Auteur");
		page.getChildren().add(formulaire("Créer un exemplaire",
			rangee(champEtiquete("Titre de l’œuvre", nomOeuvre), champEtiquete("Auteur", auteur)),
			"Créer", "Exemplaire créé.",
			() -> gestion.CreeExemplaire(valeur(nomOeuvre), valeur(auteur)), true));

		TextField idModification = champ("Identifiant numérique");
		ComboBox<String> etat = new ComboBox<>(
			FXCollections.observableArrayList("en rayon", "emprunté"));
		etat.setPromptText("Choisir un état");
		etat.getStyleClass().add("text-input");
		etat.setMaxWidth(Double.MAX_VALUE);
		page.getChildren().add(formulaire("Modifier un exemplaire",
			rangee(champEtiquete("ID de l’exemplaire", idModification), champEtiquete("Nouvel état", etat)),
			"Modifier", "Exemplaire modifié.",
			() -> gestion.ModifierExemplaire(entier(idModification), etat.getValue()), true));
		return page;
	}

	private VBox creerPageReservation() {
		VBox page = creerPage("Réservations", "Créer une réservation ou l’annuler depuis son identifiant.");

		TextField mailUsagerRecherche = champ("E-mail de l’usager");
		TextField nomOeuvreRecherche = champ("Titre de l’œuvre");
		TableView<Reservation> reservations = tableau();
		reservations.getColumns().addAll(
			colonne("ID", reservation -> Integer.toString(reservation.getId())),
			colonne("Usager", Reservation::getUsager),
			colonne("Œuvre", Reservation::getOeuvre),
			colonne("Date", reservation -> dateAffichage(reservation.getDate_de_reservation()))
		);
		chargerTout(reservations, gestion::ListerReservations);
		page.getChildren().add(formulaire("Rechercher les réservations d’un usager",
			rangee(champEtiquete("E-mail de l’usager", mailUsagerRecherche),
				champEtiquete("Titre", nomOeuvreRecherche)),
			"Rechercher", "Recherche terminée.",
			() -> reservations.getItems().setAll(gestion.RechercherReservations(
				valeur(mailUsagerRecherche), valeur(nomOeuvreRecherche))), false));
		page.getChildren().add(panneauTableau("Résultats", reservations, "Annuler la sélection",
			"Réservation annulée.", () -> {
				Reservation selection = reservations.getSelectionModel().getSelectedItem();
				if (selection == null) {
					throw new IllegalStateException("Sélectionne une réservation dans le tableau.");
				}
				if (!gestion.AnnulerReservation(selection.getId())) {
					throw new IllegalStateException("La réservation sélectionnée n'existe plus.");
				}
				reservations.getItems().remove(selection);
			}, true, mailUsagerRecherche, nomOeuvreRecherche));

		TextField mail = champ("E-mail de l’usager");
		TextField nomOeuvre = champ("Titre de l’œuvre");
		TextField auteur = champ("Auteur");
		page.getChildren().add(formulaire("Créer une réservation",
			rangee(champEtiquete("E-mail de l’usager", mail), champEtiquete("Titre", nomOeuvre)),
			rangee(champEtiquete("Auteur", auteur)),
			"Réserver", "Réservation créée.",
			() -> gestion.Reserver(valeur(mail), valeur(nomOeuvre), valeur(auteur)), true));
		return page;
	}

	private VBox creerPageEmprunt() {
		VBox page = creerPage("Emprunts", "Rechercher un emprunt, en créer un ou déclarer son retour.");

		TextField idRecherche = champ("Identifiant");
		TextField mailRecherche = champ("E-mail de l’usager");
		TextField nomRecherche = champ("Nom de l’usager");
		TextField prenomRecherche = champ("Prénom de l’usager");
		TableView<Emprunt> emprunts = tableau();
		emprunts.getColumns().addAll(
			colonne("ID", emprunt -> Integer.toString(emprunt.getId())),
			colonne("E-mail", emprunt -> emprunt.getUsager().getMail()),
			colonne("Nom", emprunt -> emprunt.getUsager().getNom()),
			colonne("Prénom", emprunt -> emprunt.getUsager().getPrenom()),
			colonne("Œuvre", emprunt -> emprunt.getOeuvre().getNom()),
			colonne("Exemplaire", emprunt -> emprunt.getExemplaire() == null
				? "—" : Integer.toString(emprunt.getExemplaire().getId())),
			colonne("Emprunté le", emprunt -> dateAffichage(emprunt.getDate_emprunt())),
			colonne("Rendu le", emprunt -> dateAffichage(emprunt.getDate_rendu()))
		);
		chargerTout(emprunts, gestion::ListerEmprunts);
		page.getChildren().add(formulaire("Rechercher un emprunt",
			rangee(champEtiquete("ID", idRecherche), champEtiquete("E-mail", mailRecherche)),
			rangee(champEtiquete("Nom", nomRecherche), champEtiquete("Prénom", prenomRecherche)),
			"Rechercher", "Recherche terminée.",
			() -> {
				String idTexte = valeur(idRecherche);
				Integer id = idTexte.isBlank() ? null : entier(idRecherche);
				emprunts.getItems().setAll(gestion.RechercherEmprunts(
					id, valeur(mailRecherche), valeur(nomRecherche), valeur(prenomRecherche)));
			}, false));
		page.getChildren().add(panneauTableau("Emprunts enregistrés", emprunts));

		TextField mail = champ("E-mail de l’usager");
		TextField nomOeuvre = champ("Titre de l’œuvre");
		TextField auteur = champ("Auteur");
		page.getChildren().add(formulaire("Créer un emprunt",
			rangee(champEtiquete("E-mail de l’usager", mail), champEtiquete("Titre", nomOeuvre)),
			rangee(champEtiquete("Auteur", auteur)),
			"Emprunter", "Emprunt créé.",
			() -> gestion.Emprunter(valeur(mail), valeur(nomOeuvre), valeur(auteur)), true));

		TextField empruntId = champ("Identifiant numérique");
		ComboBox<String> etatRendu = new ComboBox<>(
			FXCollections.observableArrayList("bon état", "abîmé"));
		etatRendu.setPromptText("Choisir un état");
		etatRendu.getStyleClass().add("text-input");
		etatRendu.setMaxWidth(Double.MAX_VALUE);
		page.getChildren().add(formulaire("Rendre un emprunt",
			rangee(champEtiquete("ID de l’emprunt", empruntId), champEtiquete("État de l’exemplaire", etatRendu)),
			"Rendre", "Emprunt rendu.",
			() -> gestion.RendreEmprunt(entier(empruntId), etatRendu.getValue()), true));
		return page;
	}

	private VBox creerPage(String titre, String description) {
		VBox page = new VBox(18);
		page.getStyleClass().add("page");
		page.setPadding(new Insets(34, 40, 30, 40));

		Label titreLabel = new Label(titre);
		titreLabel.getStyleClass().add("page-title");
		Label descriptionLabel = new Label(description);
		descriptionLabel.getStyleClass().add("page-description");
		page.getChildren().addAll(titreLabel, descriptionLabel);
		return page;
	}

	private ScrollPane conteneurScrollable(Node contenu) {
		ScrollPane scroll = new ScrollPane(contenu);
		scroll.setFitToWidth(true);
		scroll.getStyleClass().add("page-scroll");
		scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
			Node cible = event.getTarget() instanceof Node node ? node : null;
			while (cible != null && cible != scroll) {
				if (cible instanceof TableView<?>) {
					return;
				}
				cible = cible.getParent();
			}

			double hauteurDefilable = contenu.getBoundsInLocal().getHeight()
					- scroll.getViewportBounds().getHeight();
			if (hauteurDefilable <= 0 || event.getDeltaY() == 0) {
				return;
			}

			double nouveauDefilement = scroll.getVvalue()
					- event.getDeltaY() * 2.5 / hauteurDefilable;
			scroll.setVvalue(Math.max(scroll.getVmin(), Math.min(scroll.getVmax(), nouveauDefilement)));
			event.consume();
		});
		return scroll;
	}

	private VBox panneauTableau(String titre, TableView<?> tableau) {
		VBox panneau = new VBox(14);
		panneau.getStyleClass().add("form-card");
		Label titreLabel = new Label(titre);
		titreLabel.getStyleClass().add("form-title");
		panneau.getChildren().addAll(titreLabel, tableau);
		return panneau;
	}

	private VBox panneauTableau(String titre, TableView<?> tableau, String texteBouton,
			String messageSucces, DatabaseAction action, boolean rafraichir,
			TextField... champsARemettreAZero) {
		VBox panneau = panneauTableau(titre, tableau);
		Button bouton = new Button(texteBouton);
		bouton.getStyleClass().add("primary-button");
		bouton.setOnAction(event -> executerAction(
			messageSucces, action, () -> effacerChamps(champsARemettreAZero), rafraichir));
		panneau.getChildren().add(bouton);
		return panneau;
	}

	private <T> TableView<T> tableau() {
		TableView<T> tableau = new TableView<>(FXCollections.observableArrayList());
		tableau.setPlaceholder(new Label("Aucun résultat."));
		tableau.setPrefHeight(220);
		tableau.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		return tableau;
	}

	private <T> TableColumn<T, String> colonne(String titre, Function<T, String> valeur) {
		TableColumn<T, String> colonne = new TableColumn<>(titre);
		colonne.setCellValueFactory(cell ->
			new ReadOnlyStringWrapper(valeur.apply(cell.getValue())));
		return colonne;
	}

	private String dateDuJour() {
		return LocalDate.now().format(FORMAT_DATE);
	}

	private TextField champDate() {
		TextField champ = champ("JJ-MM-AAAA");
		champ.setTextFormatter(new TextFormatter<String>(modification -> {
			String textePropose = modification.getControlNewText();
			String chiffres = textePropose.replaceAll("\\D", "");
			if (chiffres.length() > 8) {
				chiffres = chiffres.substring(0, 8);
			}

			int positionCurseur = Math.min(modification.getCaretPosition(), textePropose.length());
			int chiffresAvantCurseur = textePropose.substring(0, positionCurseur)
					.replaceAll("\\D", "").length();
			String dateFormatee = formaterDatePartielle(chiffres);

			modification.setRange(0, modification.getControlText().length());
			modification.setText(dateFormatee);
			int nouveauCurseur = chiffresAvantCurseur
					+ (chiffresAvantCurseur > 2 ? 1 : 0)
					+ (chiffresAvantCurseur > 4 ? 1 : 0);
			nouveauCurseur = Math.min(nouveauCurseur, dateFormatee.length());
			modification.setCaretPosition(nouveauCurseur);
			modification.setAnchor(nouveauCurseur);
			return modification;
		}));
		return champ;
	}

	static String formaterDatePartielle(String chiffres) {
		if (chiffres.length() <= 2) {
			return chiffres;
		}
		if (chiffres.length() <= 4) {
			return chiffres.substring(0, 2) + "-" + chiffres.substring(2);
		}
		return chiffres.substring(0, 2) + "-" + chiffres.substring(2, 4)
				+ "-" + chiffres.substring(4);
	}

	private String dateSaisie(TextField champ) {
		String valeur = valeur(champ);
		if (valeur.isBlank()) {
			return "";
		}
		try {
			return LocalDate.parse(valeur, FORMAT_DATE).format(FORMAT_DATE);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("La date doit respecter le format JJ-MM-AAAA.", e);
		}
	}

	private String dateAffichage(String date) {
		if (date == null || date.isBlank()) {
			return "";
		}
		try {
			return LocalDate.parse(date, FORMAT_DATE).format(FORMAT_DATE);
		} catch (DateTimeParseException ignored) {
			try {
				return LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE).format(FORMAT_DATE);
			} catch (DateTimeParseException invalidDate) {
				return date;
			}
		}
	}

	private VBox formulaire(String titre, Node ligneChamps, String texteBouton,
			String messageSucces, DatabaseAction action, boolean rafraichir) {
		return formulaire(titre, ligneChamps, null, texteBouton, messageSucces, action, rafraichir);
	}

	private VBox formulaire(String titre, Node ligneChamps1, Node ligneChamps2,
			String texteBouton, String messageSucces, DatabaseAction action, boolean rafraichir) {
		VBox panneau = new VBox(14);
		panneau.getStyleClass().add("form-card");
		Label titreLabel = new Label(titre);
		titreLabel.getStyleClass().add("form-title");
		panneau.getChildren().add(titreLabel);
		if (ligneChamps1 != null) {
			panneau.getChildren().add(ligneChamps1);
		}
		if (ligneChamps2 != null) {
			panneau.getChildren().add(ligneChamps2);
		}
		Button actionButton = new Button(texteBouton);
		actionButton.getStyleClass().add("primary-button");
		actionButton.setOnAction(event -> executerAction(
			messageSucces, action, () -> effacerChampsDans(panneau), rafraichir));
		panneau.getChildren().add(actionButton);
		return panneau;
	}

	private VBox formulaire(String titre, Node ligneChamps1, Node ligneChamps2, Node ligneChamps3,
			String texteBouton, String messageSucces, DatabaseAction action, boolean rafraichir) {
		VBox panneau = formulaire(
			titre, ligneChamps1, ligneChamps2, texteBouton, messageSucces, action, rafraichir);
		if (ligneChamps3 != null) {
			panneau.getChildren().add(panneau.getChildren().size() - 1, ligneChamps3);
		}
		return panneau;
	}

	private VBox champEtiquete(String titre, Node champ) {
		VBox conteneur = new VBox(6);
		conteneur.getStyleClass().add("field");
		Label etiquette = new Label(titre);
		etiquette.getStyleClass().add("field-label");
		conteneur.getChildren().addAll(etiquette, champ);
		HBox.setHgrow(conteneur, Priority.ALWAYS);
		return conteneur;
	}

	private HBox rangee(Node... enfants) {
		HBox rangee = new HBox(12, enfants);
		rangee.setAlignment(Pos.CENTER_LEFT);
		return rangee;
	}

	private TextField champ(String prompt) {
		TextField champ = new TextField();
		champ.setPromptText(prompt);
		champ.getStyleClass().add("text-input");
		return champ;
	}

	private void effacerChampsDans(Node noeud) {
		if (noeud instanceof TextField champ) {
			if (champ.isEditable()) {
				champ.clear();
			}
			return;
		}
		if (noeud instanceof ComboBox<?> champ) {
			champ.getSelectionModel().clearSelection();
			return;
		}
		if (noeud instanceof Parent parent) {
			for (Node enfant : parent.getChildrenUnmodifiable()) {
				effacerChampsDans(enfant);
			}
		}
	}

	private void effacerChamps(TextField... champs) {
		for (TextField champ : champs) {
			if (champ != null && champ.isEditable()) {
				champ.clear();
			}
		}
	}

	private Button boutonNavigation(String nom, Runnable action) {
		Button bouton = new Button(nom);
		bouton.getStyleClass().add("nav-button");
		bouton.setMaxWidth(Double.MAX_VALUE);
		bouton.setOnAction(event -> action.run());
		return bouton;
	}

	private VBox creerBarreEtat() {
		VBox barre = new VBox(status);
		barre.getStyleClass().add("status-bar");
		barre.setPadding(new Insets(10, 24, 10, 24));
		return barre;
	}

	private void executerAction(String messageSucces, DatabaseAction action, Runnable nettoyage,
			boolean rafraichir) {
		try {
			action.executer();
			status.setText(messageSucces);
			status.getStyleClass().remove("status-error");
			if (rafraichir) {
				rafraichisseursPage.forEach(Runnable::run);
			}
		} catch (SQLException | IllegalArgumentException | IllegalStateException
				| UnsupportedOperationException e) {
			status.setText("Erreur : " + messageErreur(e));
			if (!status.getStyleClass().contains("status-error")) {
				status.getStyleClass().add("status-error");
			}
		} finally {
			nettoyage.run();
		}
	}

	private String messageErreur(Exception erreur) {
		if (erreur instanceof SQLException sqlErreur && "28P01".equals(sqlErreur.getSQLState())) {
			return "Mot de passe PostgreSQL refusé. Vérifie POSTGRES_PASSWORD dans le fichier .env "
					+ "et le mot de passe enregistré dans la base Docker.";
		}
		return erreur.getMessage() == null ? erreur.getClass().getSimpleName() : erreur.getMessage();
	}

	private String valeur(TextField champ) {
		return (champ.getText() == null ? "" : champ.getText().trim()).toLowerCase(Locale.ROOT);
	}

	private int entier(TextField champ) {
		String valeur = valeur(champ);
		try {
			return Integer.parseInt(valeur);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("L’identifiant doit être un nombre entier.", e);
		}
	}

	private <T> void chargerTout(TableView<T> tableau, ListeAction<T> action) {
		Runnable rafraichir = () -> {
			try {
				tableau.getItems().setAll(action.executer());
			} catch (SQLException e) {
				status.setText("Erreur : " + messageErreur(e));
				if (!status.getStyleClass().contains("status-error")) {
					status.getStyleClass().add("status-error");
				}
			}
		};
		rafraichisseursPage.add(rafraichir);
		rafraichir.run();
	}

	@FunctionalInterface
	private interface DatabaseAction {
		void executer() throws SQLException;
	}

	@FunctionalInterface
	private interface ListeAction<T> {
		List<T> executer() throws SQLException;
	}

	public static void main(String[] args) {
		launch(args);
	}
}
