package fond.joueurs;


import fond.cartes.*;

//on rend la classe abstraite pour qu'il ne soit pas possible d'instancier 
//un joueur qui ne soit ni reel ni virtuel
public abstract class Joueur {
	
	protected String nom;
	protected Main main;
	protected int nbTactiquesJouees;
	
	
	//constructeur
	public Joueur(String nom, Pioche pioche, boolean modeTactique) {
		this.nom=nom;
		this.main=new Main(pioche, modeTactique);
		this.nbTactiquesJouees=0;
	}
	

	
	//getters
	public String getNom() {
		return nom;
	}
	
	public Main getMainJoueur() {
		return main;
	}
	
	public Carte getCarte(int indice) {
		return this.main.getCarte(indice);
	}
	
	public int getNbTactiquesJouees() {
		return this.nbTactiquesJouees;
	}
	
	public void incrementerNbTactiquesJouees() {
		this.nbTactiquesJouees++;
	}
	
	//pouvoir afficher les ifos utiles de chaque joueur
	public void afficherInfoJoueur() {
		System.out.println("Joueur : "+this.nom);
		this.main.afficherMain();
	}
	
	//on appelle la methode jouerCarte de main pour que le joueur interagisse avec sa main
	public Carte jouerCarte(int index) {
		return this.main.jouerCarte(index);
	}
	
	
	//mise en relation de piocher dans pioche et ajouterCarte dans main
	public void piocherNouvelleCarte(Pioche pioche) {
		Carte cartePiochee = pioche.piocher();
		if (cartePiochee != null) {
			this.main.ajouterCarte(cartePiochee);
		}
	}
	
	public abstract int choisirPioche();
	public abstract int choisirNumBorne();
	public abstract int choisirNumCarte();
	public abstract int choisirBorneARevendiquer();
	public abstract Couleur choisirCouleurTactique();
	public abstract int choisirForceTactique(int min, int max);
	public abstract int choisirActionStratege();
	
	
	//redefinition de equals pour verifier que 2 joueurs sont les memes
	public boolean equals(Object o) {
		if (o instanceof Joueur) {	
			Joueur j = (Joueur)o;
			return (this.nom != null && this.nom.equals(j.getNom()));
		} else {
			return false;
		}
	}
	
}
