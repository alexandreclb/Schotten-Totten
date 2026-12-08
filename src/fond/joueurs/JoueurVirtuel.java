package fond.joueurs;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fond.cartes.*;
import fond.jeu.*;


public class JoueurVirtuel extends Joueur {

	//pour l'instant par soucis de simplicite, tous les choix de l'IA sont fait aleatoirement
	private Random random;

	public JoueurVirtuel(String nom, Pioche pioche,  boolean modeTactique) {
		super(nom, pioche, modeTactique);
		this.random = new Random();
	}

	@Override
	public int choisirPioche() {
	    return random.nextBoolean() ? 1 : 2;
	}
	
	@Override
	public int choisirNumBorne() {
		
		//recup instance de plateau pour avoir acces aux bornes
		Plateau p = Partie.getInstance().getPlateau();
		List<Integer> bornesDispo = new ArrayList<>();

		// Récupère toutes les bornes (1 à 9) où l'IA a encore le droit de poser une
		// carte
		for (int i = 1; i <= 9; i++) {
			Borne b = p.getBorne(i);
			if (b != null && !b.estRevendiquee() && b.peutAjouterCarte(this)) {
				bornesDispo.add(i);
			}
		}

		// Choisit une borne valide au hasard
		int choix = bornesDispo.get(random.nextInt(bornesDispo.size()));
		System.out.println(this.nom + " pose une carte sur la borne n°" + choix);
		return choix;

	}

	@Override
	public int choisirNumCarte() {
		//verif si main pas deja vide
		int tailleMain = this.main.getNombreCarte();
		if (tailleMain <= 0) return 0;

		Partie partie = Partie.getInstance();
		// le bot peut jouer une carte tactique seulement si elle n'a pas déjà d'avance
		boolean tactiqueAutorisee = partie.peutJouerCarteTactique(this);

		// On construit la liste des indices autorisés
		List<Integer> indicesValides = new ArrayList<>();
		for (int i = 0; i < tailleMain; i++) {
			Carte c = this.main.getCarte(i);
			if (!(c instanceof CarteTactique) || tactiqueAutorisee) {
				indicesValides.add(i);
			}
		}

		// Si l'IA a au moins une carte autorisée, elle pioche dedans ; sinon elle renvoie un indice par défaut
		if (!indicesValides.isEmpty()) {
			return indicesValides.get(random.nextInt(indicesValides.size()));
		}
		return random.nextInt(tailleMain);
	}

	@Override
	public int choisirBorneARevendiquer() {


		Plateau p = Partie.getInstance().getPlateau();

		// Parcourt les bornes et dès qu'une borne est complète et non revendiquée, l'IA
		// tente de la prendre
		for (int i = 1; i <= 9; i++) {
			Borne b = p.getBorne(i);
			if (b != null && !b.estRevendiquee() && b.borneComplete()) {
				System.out.println(this.nom + " revendique la borne n°" + i);
				return i;
			}
		}

		// renvoie 0 pour passer si aucune borne revendicable
		return 0;
	}
	
	public int choisirForceTactique(int min, int max) {
		return random.nextInt(min, max+1);
	}
	
	public Couleur choisirCouleurTactique() {
		return Couleur.values()[random.nextInt(6)];
	}

	@Override
	public int choisirActionStratege() {
		return random.nextBoolean() ? 1 : 2;
	}
}
