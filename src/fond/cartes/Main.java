package fond.cartes;

import java.util.Collections;

public class Main extends PaquetDeCartes {

	//initialise des constantes pour savoir combien de cartes composent la main selon mode
	//6 pour mode normal, 7 pour mode tactique
	private static final int TMAX_CLAN = 6;
	private static final int TMAX_TACT = 7;

	
	public Main(Pioche pioche, boolean modeTactique) {
		super();
		creeMain(pioche, modeTactique);
	}
	
	//recup la carte demandee par le joueur, sert not pour nbe de cartes tactiques
	public Carte getCarte(int indice) {
		if (indice >= 0 && indice < this.cartes.size()) {
			return this.cartes.get(indice);
		}
		return null;
	}
	

	
	//on pioche les premieres cartes de la main
	public void creeMain(Pioche pioche, boolean modeTactique) {
		int tailleMax = modeTactique ? TMAX_TACT : TMAX_CLAN;
		for (int i=0;i<tailleMax;i++) {
			Carte cartePiochee = pioche.piocher(); //methode de la classe pioche
			
			if (cartePiochee != null) {
				this.ajouterCarte(cartePiochee);
			}
		}
	}
	
	//afficher la main pour joueur 
	public void afficherMain() {
		System.out.println("Votre Main : ");
		for (int i=0; i< this.cartes.size();i++) {
			
			//afficher l'indice pour chaque carte (utile pour choisir laquelle jouer)
			System.out.println("( "+i+ " : "+ this.cartes.get(i)+")");
		}
	}
	
	
	//joueur sort une carte de sa main pour la jouer
	public Carte jouerCarte(int indice) {
		//on verifie si l'indice donne est correct
		if (indice >=0 && indice<this.cartes.size()) {
			return this.cartes.remove(indice);
		} else {
			System.out.println("Mauvais indice donné");
			return null;
		}
		
	}
	
	//trier la main pour avoir une bonne organisation
	public void trierMain() {
		Collections.sort(this.cartes, (c1,c2) -> {
			if (c1 instanceof CarteClan && c2 instanceof CarteClan) {//si 2 clan, tri par couleur puis chiffre
				return ((CarteClan) c1).compareTo((CarteClan) c2);
				
			} else if (c1 instanceof CarteTactique && c2 instanceof CarteTactique) {//si 2 tactique, par nom
				return c1.getNom().compareTo(c2.getNom());
				
			} else if (c1 instanceof CarteClan) {
				return -1; // Clan avant Tactique
				
			} else {
				return 1;  // Tactique après Clan
			}
		});
	}
}
