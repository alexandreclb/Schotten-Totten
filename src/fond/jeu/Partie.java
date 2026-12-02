package fond.jeu;


import fond.joueurs.*;
import fond.cartes.*;
import fond.evaluation.*;

public class Partie {

	//singleton partie
	private static Partie partie;
	
	//attributs utiles
	private Joueur joueur1;
	private Joueur joueur2;
	private Joueur joueurCourant;
	
	private Plateau plateau;
	private Pioche pioche;
	private EvaluationFormation evaluateur;
	
	private boolean partieTerminee;
	
	//constructeur sans parametre car singletons
	private Partie() {
		this.pioche = new Pioche();
		this.pioche.initialiserPiocheClan();
		this.evaluateur = new EvaluationFormation();
		this.partieTerminee = false;
	}
	
	//getters
	public Plateau getPlateau() {
		return this.plateau;
	}
	
	public Pioche getPioche() {
	    return this.pioche;
	}
	
	public Joueur getJoueurCourant() {
		return joueurCourant;
	}
	
	public boolean isPartieTerminee() {
		return partieTerminee;
	}
	
	//instancier une nouvelle partie (singleton)
	public static Partie getInstance() {
		if (partie ==null) {
			partie = new Partie();			
		}
		return partie;
	}
	
	public void initialiserPartie(Joueur j1, Joueur j2) {
		//initialise le plateau (plateau ici et pas dans constructeur a cause des parametres)
		this.plateau=new Plateau(j1, j2);
		this.joueur1=j1;
		this.joueur2 = j2;
		this.joueurCourant = j1;

	}
	
	//utilise a chaque fois qu'un nouveau tour est lancé
	public void lancerTour() {
		while ( !partieTerminee) {
			System.out.println(this.plateau);
			this.joueurCourant.afficherInfoJoueur();
			jouerTour();
			verifierFinPartie();
			changerJoueur();
		}
	}
	
	//deroulement du jeu
	private void jouerTour() {
		phasePoseCarte();
		phaseRevendication();
		if (!this.pioche.estVide()) {
			phasePioche();
		}
	}
	
	//joueur pose une carte sur une borne
	private void phasePoseCarte() {
		boolean coupValide = false;
		
		while (!coupValide) {
			int numB = this.joueurCourant.choisirNumBorne();
			int numC = this.joueurCourant.choisirNumCarte();
			Borne b = this.plateau.getBorne(numB);//recup borne demandée
			
			//verifie qu'on peut poser une carte avant de la poser
			if (b != null && !b.estRevendiquee() && b.peutAjouterCarte(joueurCourant)) {
				Carte c = joueurCourant.jouerCarte(numC);
				if (c != null) {
					b.ajouterCarte(c, joueurCourant);
					coupValide = true;
				}
			}
			if (!coupValide) {
				System.out.println("Coup invalide, veuillez recommencer.");
			}
		}
	}
	
	//joueur choisit ou non de revendiquer
	private void phaseRevendication() {
		
		//dm le num de la borne (0 implique qu'on ne veut pas revendiquer
		int numB = this.joueurCourant.choisirBorneARevendiquer();
		while (numB!=0) {
			if (numB>=1 && numB<=9) {
				Borne b = this.plateau.getBorne(numB);
				
				//verifier que la borne peut etre revendiquee
				if (b!=null && !b.estRevendiquee() && b.borneComplete()) {
					int resultat = this.evaluateur.comparerFormation(b.getCoteJ1(),b.getCoteJ2());
					Joueur gagnant;
					
					//grace a l'evaluateur on sait qui gagne le duel
					if (resultat == 1) {
		                gagnant = this.joueur1;
		            } else if (resultat == 2) {
		                gagnant = this.joueur2;
		            } else {
		                // Égalité parfaite : le premier à avoir posé sa 3ème carte gagne
		                gagnant = b.getPremierComplet();
		            }
					
					b.revendiquerBorne(gagnant);
					System.out.println(gagnant.getNom()+" remporte la borne n°"+numB);
				} else {
					System.out.println("Cette borne ne peut pas être revendiquee");
				}
			}
			
			//redm au joueur s'il veut revendiquer une autre borne ou pas
			numB = this.joueurCourant.choisirBorneARevendiquer();
		}
	}	
	
	private void phasePioche() {
		this.joueurCourant.piocherNouvelleCarte(this.pioche);
	}
	
	//alternance entre les joueurs à chaque tour
	private void changerJoueur() {
		this.joueurCourant = (this.joueurCourant == this.joueur1) ? this.joueur2 : this.joueur1;
	}
	
	private void verifierFinPartie() {
		Joueur vainqueur = this.plateau.verifierVainqueur(joueur1, joueur2);
		
		if (vainqueur != null) {
			System.out.println("Vistoire de "+vainqueur.getNom()+"!");
			this.partieTerminee=true;
		}
	}
	
}
