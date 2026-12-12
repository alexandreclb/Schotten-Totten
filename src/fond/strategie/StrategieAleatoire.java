package fond.strategie;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fond.cartes.Carte;
import fond.cartes.CarteTactique;
import fond.cartes.Couleur;
import fond.jeu.Borne;
import fond.jeu.Partie;
import fond.jeu.Plateau;
import fond.joueurs.Joueur;

public class StrategieAleatoire implements StrategieJeu {

	private Random random;

	public StrategieAleatoire() {
		this.random = new Random();
	}

	@Override
	public int choisirPioche() {

		//1 pour la pioche clan, 2 pour la pioche tactique
		return random.nextBoolean() ? 1 : 2;
	}

	@Override
	public int choisirNumBorne(Joueur joueur) {

		//recupere le plateau pour chercher les bornes disponibles
		Plateau p = Partie.getInstance().getPlateau();

		List<Integer> bornesDispo = new ArrayList<>();

		//stocke toutes les bornes sur lesquelles le joueur peut encore poser une carte
		for (int i = 1; i <= 9; i++) {

			Borne b = p.getBorne(i);

			if (b != null && !b.estRevendiquee() && b.peutAjouterCarte(joueur)) {
				bornesDispo.add(i);
			}
		}

		//choisit une borne valide au hasard
		return bornesDispo.get(random.nextInt(bornesDispo.size()));
	}

	@Override
	public int choisirNumCarte(Joueur joueur) {

		//verifie si la main n'est pas vide
		int tailleMain = joueur.getMainJoueur().getNombreCarte();

		if (tailleMain <= 0) {
			return 0;
		}

		Partie partie = Partie.getInstance();

		//le bot peut jouer une carte tactique seulement si la regle d'ecart est respectee
		boolean tactiqueAutorisee = partie.peutJouerCarteTactique(joueur);

		//stocke les indices des cartes que le bot peut jouer
		List<Integer> indicesValides = new ArrayList<>();

		for (int i = 0; i < tailleMain; i++) {

			Carte c = joueur.getMainJoueur().getCarte(i);

			if (!(c instanceof CarteTactique) || tactiqueAutorisee) {
				indicesValides.add(i);
			}
		}

		//choisit une carte autorisee au hasard
		if (!indicesValides.isEmpty()) {

			return indicesValides.get(random.nextInt(indicesValides.size()));
		}

		return random.nextInt(tailleMain);
	}

	@Override
	public int choisirBorneARevendiquer(Joueur joueur) {

		Plateau p = Partie.getInstance().getPlateau();

		//cherche la premiere borne complete et non revendiquee
		for (int i = 1; i <= 9; i++) {

			Borne b = p.getBorne(i);

			if (b != null && !b.estRevendiquee() && b.borneComplete()) {
				return i;
			}
		}

		//0 signifie que le bot ne revendique aucune borne
		return 0;
	}

	@Override
	public int choisirForceTactique(int min, int max) {

		return random.nextInt(min, max + 1);
	}

	@Override
	public Couleur choisirCouleurTactique() {

		Couleur[] couleurs = Couleur.values();

		return couleurs[random.nextInt(couleurs.length)];
	}

	@Override
	public int choisirActionStratege() {

		//1 pour deplacer la carte, 2 pour la defausser
		return random.nextBoolean() ? 1 : 2;
	}
}