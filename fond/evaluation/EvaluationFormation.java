package fond.evaluation;

import java.util.List;
import java.util.Arrays;

import fond.cartes.*;

public class EvaluationFormation {

	// methode centrale : determiner le type de formation sur la borne
	public TypeFormation determinerType(List<Carte> combinaison) {

		// tester s'il y a bien 3 cartes
		if (combinaison.size() < 3) {
			return null;
		}

		// quel est le type de la formation
		if (estSuite(combinaison) && estCouleur(combinaison)) {
			return TypeFormation.SUITE_COULEUR;
		} else if (estBrelan(combinaison)) {
			return TypeFormation.BRELAN;
		} else if (estCouleur(combinaison)) {
			return TypeFormation.COULEUR;
		} else if (estSuite(combinaison)) {
			return TypeFormation.SUITE;
		} else {
			return TypeFormation.SOMME;
		}

	}

	// tester si c'est une suite
	private boolean estSuite(List<Carte> combinaison) {
		// tester s'il y a bien 3 cartes
		if (combinaison.size() < 3) {
			return false;
		}

		// pour ca on stocke les forces des 3 ou 4 cartes, on les trie et on verifie
		// qu'elles se suivent
		int taille = combinaison.size();
		int[] forces = new int[3];
		for (int i = 0; i < taille; i++) {
			forces[i] = getForceCarte(combinaison.get(i));
		}
		// on les trie
		Arrays.sort(forces);
		// On vérifie que chaque carte vaut exactement la précédente + 1
		for (int i = 0; i < taille - 1; i++) {
			if (forces[i + 1] != forces[i] + 1) {
				return false;
			}
		}
		return true;
	}

	// tester si c'est une couleur
	private boolean estCouleur(List<Carte> combinaison) {
		// tester s'il y a bien 3 cartes
		if (combinaison.size() < 3) {
			return false;
		}

		Couleur premiereCouleur = getCouleurCarte(combinaison.get(0));
		if (premiereCouleur == null) {
			return false;
		}

		// On compare toutes les coul de cartes suivantes à la première
		for (int i = 1; i < combinaison.size(); i++) {
			if (getCouleurCarte(combinaison.get(i)) != premiereCouleur) {
				return false;
			}
		}
		return true;
	}

	// tester si c'est un brelan
	private boolean estBrelan(List<Carte> combinaison) {
		// tester s'il y a bien 3 cartes
		if (combinaison.size() < 3) {
			return false;
		}

		//meme principe que pour la suite et la couleur 
		int premiereForce = getForceCarte(combinaison.get(0));
		for (int i = 1; i < combinaison.size(); i++) {
			if (getForceCarte(combinaison.get(i)) != premiereForce) {
				return false;
			}
		}
		return true;
	}

	// permet de recup la force d'une carte, qu'elle soit clan ou tactique (joker,
	// espion, porte bouclier)
	private int getForceCarte(Carte c) {
		if (c instanceof CarteClan) {
			return ((CarteClan) c).getForce();
		} else if (c instanceof CarteTactique) {
			return ((CarteTactique) c).getForceChoisie();
		}
		return 0;
	}

	// idem pour la couleur, qu'elle soit clan ou tactique
	private Couleur getCouleurCarte(Carte c) {
		if (c instanceof CarteClan) {
			return ((CarteClan) c).getCouleur();
		} else if (c instanceof CarteTactique) {
			return ((CarteTactique) c).getCouleurChoisie();
		}
		return null;
	}

	// on fait juste la somme des forces
	// utilise si type = somme ou que les 2 formations sont les memes types
	public int evaluerForce(List<Carte> combinaison) {

		// tester s'il y a bien 3 cartes
		if (combinaison == null || combinaison.size() < 3)
			return 0;

		int forceCombi = 0;
		for (int i = 0; i < combinaison.size(); i++) {
			forceCombi += getForceCarte(combinaison.get(i));
		}
		return forceCombi;
	}

	
	// retourne 1 si combiJ1 plus forte, 2 si combiJ2 plus forte, 0 si égalité (prend en compte colin maillard ou pas)
	public int comparerFormation(List<Carte> combiJ1, List<Carte> combiJ2, boolean colinMaillard) {
		if (combiJ1.size() < 3 || combiJ2.size() < 3) {
			return 0;
		}

		// Si Colin-Maillard est actif sur la borne, on fait juste la somme
		if (colinMaillard) {
			int force1 = evaluerForce(combiJ1);
			int force2 = evaluerForce(combiJ2);
			if (force1 > force2) return 1;
			if (force1 < force2) return 2;
			return 0;
		}

		// Sinon, déroulement normal, compare d'abord le type de formation puis compare somme si meme formation
		TypeFormation typeJ1 = determinerType(combiJ1);
		TypeFormation typeJ2 = determinerType(combiJ2);

		if (typeJ1.ordinal() < typeJ2.ordinal()) {
			return 1;
		} else if (typeJ1.ordinal() > typeJ2.ordinal()) {
			return 2;
		} else {
			// Même type donc somme
			int force1 = evaluerForce(combiJ1);
			int force2 = evaluerForce(combiJ2);
			if (force1 > force2) {
				return 1;
			} else if (force1 < force2) {
				return 2;
			} else {
				return 0;
			}
		}
	}

}
