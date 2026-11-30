package fond.evaluation;

import java.util.List;

import fond.cartes.Carte;
import fond.cartes.CarteClan;
import fond.cartes.Couleur;

public class EvaluationFormation {
	

	
	public TypeFormation determinerType(List<Carte> combinaison) {
		
		//tester s'il y a bien 3 cartes
		if (combinaison.size()<3) {
			return null;
		}
		
		//quel est le type de la formation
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
	
	
	
	//tester si c'est une suite
	private boolean estSuite(List<Carte> combinaison) {
		//tester s'il y a bien 3 cartes
		if (combinaison.size()<3) {
			return false;
		}
		
		// pour ca on stocke les forces des 3 cartes, on les trie et on verifie qu'elles se suivent
		int[] forces = new int[3];
		for (int i=0;i<=2;i++) {
			CarteClan c = (CarteClan) combinaison.get(i);
			forces[i] = c.getForce();
		}
		java.util.Arrays.sort(forces);
		if (forces[1]==forces[0]+1 && forces[2]==forces[1]+1) {
			return true;
		} 
		return false;
	}
	
	
	
	//tester si c'est une couleur
	private boolean estCouleur(List<Carte> combinaison) {
		//tester s'il y a bien 3 cartes
		if (combinaison.size()<3) {
			return false;
		}
		
		//pour ca on stocke les 3 couleurs et on verifie qu'elles sont egales
		Couleur[] coul = new Couleur[3];
		for (int i=0;i<=2;i++) {
			CarteClan c = (CarteClan) combinaison.get(i);
			coul[i] = c.getCouleur();
		}
		if (coul[0]==coul[1] && coul[1]==coul[2]) {
			return true;
		} 
		return false;
	}
	
	
	
	
	//tester si c'est un brelan
	private boolean estBrelan(List<Carte> combinaison) {
		//tester s'il y a bien 3 cartes
		if (combinaison.size()<3) {
			return false;
		}
		
		// pour ca on stocke les forces des 3 cartes et on verifie qu'elles sont egales
		int[] forces = new int[3];
		for (int i=0;i<=2;i++) {
			CarteClan c = (CarteClan) combinaison.get(i);
			forces[i] = c.getForce();
		}
		if (forces[1]==forces[0] && forces[2]==forces[1]) {
			return true;
		} 
		return false;
	}
	
	
	
	
	//on fait juste la somme des forces
	//utilise si type = somme ou que les 2 formations sont les memes types
	public int evaluerForce(List<Carte> combinaison) {
		
		//tester s'il y a bien 3 cartes
		if (combinaison == null || combinaison.size() < 3) return 0;
		
		
		int forceCombi=0;
		for (int i=0;i<=2;i++) {
			CarteClan c = (CarteClan) combinaison.get(i);
			forceCombi += c.getForce();
		}
		return forceCombi;
	}
	
	
	
	
	//retourne 1 si combiJ1 plus forte, 2 si combiJ2 plus forte, 0 si égalité
	public int comparerFormation(List<Carte> combiJ1, List<Carte> combiJ2) {
		TypeFormation typeJ1 = determinerType(combiJ1);
		TypeFormation typeJ2 = determinerType(combiJ2);
		
		//verifie que les 2 ont bien 3 cartes
		if (typeJ1 == null || typeJ2 == null) return 0;
		
		//regarde l'ordre du type dans l'enumeration TypeFormation
		if (typeJ1.ordinal()<typeJ2.ordinal()) {
			return 1;
		} else if (typeJ1.ordinal()>typeJ2.ordinal()) {
			return 2;
		} else {
			//si meme type on evalue leur force
			int force1 = evaluerForce(combiJ1);
			int force2 = evaluerForce(combiJ2);
			if (force1>force2) {
				return 1;
			} else if (force1<force2) {
				return 2;
			} else {
				return 0;
			}
		}
	}
}
