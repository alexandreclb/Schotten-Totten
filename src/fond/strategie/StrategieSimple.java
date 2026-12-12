package fond.strategie;

import java.util.Random;

import fond.cartes.Carte;
import fond.cartes.CarteClan;
import fond.cartes.CarteTactique;
import fond.cartes.Couleur;
import fond.evaluation.EvaluationFormation;
import fond.jeu.Borne;
import fond.jeu.Partie;
import fond.jeu.Plateau;
import fond.joueurs.Joueur;

//strategie simple pour que le bot fasse des choix un peu plus logiques
public class StrategieSimple implements StrategieJeu {

	private Random random;

	public StrategieSimple() {
		this.random = new Random();
	}

	@Override
	public int choisirPioche() {

		//on privilegie la pioche clan mais le bot peut aussi prendre une tactique
        //pioche clan : 75% chance
        //pioche tactique : 25% chance
		if (random.nextInt(4) == 0) {
			return 2;
		}

		return 1;
	}

	@Override
	public int choisirNumBorne(Joueur joueur) {

		Plateau plateau = Partie.getInstance().getPlateau();

		int meilleureBorne = -1;
		int maxCartes = -1;

		//cherche en priorite une borne ou le joueur a deja pose des cartes
		for (int i = 1; i <= 9; i++) {

			Borne borne = plateau.getBorne(i);

			if (borne != null && !borne.estRevendiquee() && borne.peutAjouterCarte(joueur)) {

				int nbCartes = borne.getCoteJoueur(joueur).size();

				if (nbCartes > maxCartes) {
					maxCartes = nbCartes;
					meilleureBorne = i;
				}
			}
		}

		//normalement il y a toujours une borne disponible
		//1 sert juste de valeur par defaut
		if (meilleureBorne == -1) {
			return 1;
		}

		return meilleureBorne;
	}

	@Override
	public int choisirNumCarte(Joueur joueur) {

		int tailleMain = joueur.getMainJoueur().getNombreCarte();

		if (tailleMain <= 0) {
			return 0;
		}

		int meilleurIndice = -1;
		int meilleureForce = -1;
		int premiereTactique = -1;

		boolean tactiqueAutorisee = Partie.getInstance().peutJouerCarteTactique(joueur);

		//cherche en priorite la carte clan avec la plus grande force
		for (int i = 0; i < tailleMain; i++) {

			Carte carte = joueur.getMainJoueur().getCarte(i);

			if (carte instanceof CarteClan) {

				CarteClan clan = (CarteClan) carte;

				if (clan.getForce() > meilleureForce) {
					meilleureForce = clan.getForce();
					meilleurIndice = i;
				}

			} else if (carte instanceof CarteTactique && tactiqueAutorisee && premiereTactique == -1) {

				//on garde une tactique possible au cas ou il n'y a pas de carte clan
				premiereTactique = i;
			}
		}

		//on prefere jouer une carte clan
		if (meilleurIndice != -1) {
			return meilleurIndice;
		}

		//sinon on joue une tactique si elle est autorisee
		if (premiereTactique != -1) {
			return premiereTactique;
		}

		return 0;
	}

	@Override
	public int choisirBorneARevendiquer(Joueur joueur) {

		Plateau plateau = Partie.getInstance().getPlateau();

		//cherche une borne complete que le joueur a gagne
		for (int i = 1; i <= 9; i++) {

			Borne borne = plateau.getBorne(i);

			if (borneGagneePar(joueur, borne)) {
				return i;
			}
		}

		//aucune borne a revendiquer
		return 0;
	}

	//verifie si une borne complete est gagnee par le joueur
	private boolean borneGagneePar(Joueur joueur, Borne borne) {

		if (borne == null || borne.estRevendiquee() || !borne.borneComplete()) {
			return false;
		}

		EvaluationFormation evaluateur = new EvaluationFormation();

		int resultat = evaluateur.comparerFormation(borne.getCoteJ1(), borne.getCoteJ2(), borne.isColinMaillard());

		//permet de savoir de quel cote se trouve le joueur
		boolean joueurEstJ1 = borne.getCoteJoueur(joueur) == borne.getCoteJ1();

		if (resultat == 1) {
			return joueurEstJ1;
		}

		if (resultat == 2) {
			return !joueurEstJ1;
		}

		//en cas d'egalite le premier joueur ayant complete gagne
		return joueur.equals(borne.getPremierComplet());
	}

	@Override
	public Couleur choisirCouleurTactique() {

		//pour l'instant le choix de la couleur reste aleatoire
		Couleur[] couleurs = Couleur.values();

		return couleurs[random.nextInt(couleurs.length)];
	}

	@Override
	public int choisirForceTactique(int min, int max) {

		//le bot prend la plus grande force autorisee
		return max;
	}

	@Override
	public int choisirActionStratege() {

		//le bot prefere deplacer la carte plutot que la defausser
		return 1;
	}
}