package fond.jeu;

import fond.joueurs.*;
import fond.cartes.*;
import fond.evaluation.*;

public class Partie {

	// singleton partie
	private static Partie partie;

	// attributs utiles
	private Joueur joueur1;
	private Joueur joueur2;
	private Joueur joueurCourant;

	private Plateau plateau;
	private Pioche pioche;
	private EvaluationFormation evaluateur;

	private Pioche piocheTactique;
	private boolean modeTactique;

	private boolean partieTerminee;

	// constructeur sans parametre car singletons
	private Partie() {
		this.pioche = new Pioche(false);
		this.piocheTactique = new Pioche(true);
		this.evaluateur = new EvaluationFormation();
		this.partieTerminee = false;
		this.modeTactique = false;

	}

	// getters
	public Plateau getPlateau() {
		return this.plateau;
	}

	public Pioche getPioche() {
		return this.pioche;
	}

	public Pioche getPiocheTactique() {
		return this.piocheTactique;
	}

	public Joueur getJoueurCourant() {
		return joueurCourant;
	}

	public boolean isPartieTerminee() {
		return partieTerminee;
	}

	public boolean isModeTactique() {
		return this.modeTactique;
	}

	public void setModeTactique(boolean modeTactique) {
		this.modeTactique = modeTactique;
	}

	// instancier une nouvelle partie (singleton)
	public static Partie getInstance() {
		if (partie == null) {
			partie = new Partie();
		}
		return partie;
	}

	public void initialiserPartie(Joueur j1, Joueur j2) {
		// initialise le plateau (plateau ici et pas dans constructeur a cause des
		// parametres)
		this.plateau = new Plateau(j1, j2);
		this.joueur1 = j1;
		this.joueur2 = j2;
		this.joueurCourant = j1;

	}

	// utilise a chaque fois qu'un nouveau tour est lancé
	public void lancerTour() {
		while (!partieTerminee) {
			System.out.println(this.plateau);
			this.joueurCourant.afficherInfoJoueur();
			jouerTour();
			verifierFinPartie();
			changerJoueur();
		}
	}

	// deroulement du jeu
	private void jouerTour() {
		phasePoseCarte();
		phaseRevendication();
		phasePioche();

	}

	// joueur pose une carte sur une borne
	private void phasePoseCarte() {
		boolean coupValide = false;

		while (!coupValide) {
			int numB = this.joueurCourant.choisirNumBorne();
			int numC = this.joueurCourant.choisirNumCarte();
			Borne b = this.plateau.getBorne(numB);// recup borne demandée
			Carte carteChoisie = this.joueurCourant.getCarte(numC);

			// verifier la limite d'ecart si c'est une carte tactique
			if (carteChoisie instanceof CarteTactique && !peutJouerCarteTactique(this.joueurCourant)) {
				System.out.println("Vous avez déjà joué une carte tactique de plus que votre adversaire.");
				continue;
			}

			// verifie qu'on peut poser une carte avant de la poser
			if (carteChoisie != null && b != null && !b.estRevendiquee() && b.peutAjouterCarte(joueurCourant)) {
				Carte c = joueurCourant.jouerCarte(numC);
				if (c != null) {
					b.ajouterCarte(c, joueurCourant);

					// traiter le cas d'une carte tactique
					if (c instanceof CarteTactique) {
						CarteTactique ct = (CarteTactique) c;

						// si c'est une troupe elite on a besoin de recup la force et coul choisie par
						// joueur
						if (ct.estTroupeElite()) {
							Couleur coul = this.joueurCourant.choisirCouleurTactique();
							int force;
							if (ct.getType() == TypeTactique.ESPION) {
								force = 7; // Force imposée par les règles
							} else if (ct.getType() == TypeTactique.PORTE_BOUCLIER) {
								force = this.joueurCourant.choisirForceTactique(1, 3);
							} else {
								force = this.joueurCourant.choisirForceTactique(1, 9); // JOKER
							}
							ct.definirValeurs(coul, force);

						}

						// traiter le cas d'un mode combat
						if (ct.estModeCombat()) {
							if (ct.getType() == TypeTactique.COLIN_MAILLARD) {
								b.activerColinMaillard();
							} else if (ct.getType() == TypeTactique.COMBAT_DE_BOUE) {
								b.activerCombatDeBoue();
							}
						}

						if (ct.estRuse()) {
							if (ct.getType()==TypeTactique.CHASSEUR_DE_TETES) {
								
							} else if (ct.getType()==TypeTactique.STRATEGE) {
								
							} else if (ct.getType()==TypeTactique.BANSHEE) {
								
							} else if (ct.getType()==TypeTactique.TRAITRE) {
								
							}
						}
						this.joueurCourant.incrementerNbTactiquesJouees();
						coupValide = true;
						
					}
				}
			}
			if (!coupValide) {
				System.out.println("Coup invalide, veuillez recommencer.");
			}
		}
	}

	// sert pour savoir si un joueur a joue trop de cartes tactiques par rapport a
	// adversaire
	private boolean peutJouerCarteTactique(Joueur joueur) {
		Joueur adversaire = (joueur == this.joueur1) ? this.joueur2 : this.joueur1;
		return joueur.getNbTactiquesJouees() <= adversaire.getNbTactiquesJouees();
	}

	// joueur choisit ou non de revendiquer
	private void phaseRevendication() {

		// dm le num de la borne (0 implique qu'on ne veut pas revendiquer
		int numB = this.joueurCourant.choisirBorneARevendiquer();
		while (numB != 0) {
			if (numB >= 1 && numB <= 9) {
				Borne b = this.plateau.getBorne(numB);

				// verifier que la borne peut etre revendiquee
				if (b != null && !b.estRevendiquee() && b.borneComplete()) {

					// renvoie le cote de J1, de J2 et si on a mis un colin maillard ou pas
					int resultat = this.evaluateur.comparerFormation(b.getCoteJ1(), b.getCoteJ2(), b.isColinMaillard());
					Joueur gagnant;

					// grace a l'evaluateur on sait qui gagne le duel
					if (resultat == 1) {
						gagnant = this.joueur1;
					} else if (resultat == 2) {
						gagnant = this.joueur2;
					} else {
						// Égalité parfaite : le premier à avoir posé sa 3ème carte gagne
						gagnant = b.getPremierComplet();
					}

					b.revendiquerBorne(gagnant);
					System.out.println(gagnant.getNom() + " remporte la borne n°" + numB);
				} else {
					System.out.println("Cette borne ne peut pas être revendiquee");
				}
			}

			// redm au joueur s'il veut revendiquer une autre borne ou pas
			numB = this.joueurCourant.choisirBorneARevendiquer();
		}
	}

	private void phasePioche() {
		// Mode normal : on pioche uniquement dans la pioche Clan
		if (!this.modeTactique) {
			if (!this.pioche.estVide()) {
				this.joueurCourant.piocherNouvelleCarte(this.pioche);
			}
			return;
		}

		// Mode tactique : on vérifie s'il reste des cartes quelque part
		// puis le joueur choisit une pioche dans laquelle piocher
		if (this.pioche.estVide() && this.piocheTactique.estVide()) {
			return;
		} else if (this.pioche.estVide()) {
			this.joueurCourant.piocherNouvelleCarte(this.piocheTactique);
		} else if (this.piocheTactique.estVide()) {
			this.joueurCourant.piocherNouvelleCarte(this.pioche);
		} else {
			int choix = 0;
			while (choix != 1 && choix != 2) {
				choix = this.joueurCourant.choisirPioche();
			}
			if (choix == 1) {
				this.joueurCourant.piocherNouvelleCarte(this.pioche);
			} else {
				this.joueurCourant.piocherNouvelleCarte(this.piocheTactique);
			}
		}
	}

	// alternance entre les joueurs à chaque tour
	private void changerJoueur() {
		this.joueurCourant = (this.joueurCourant == this.joueur1) ? this.joueur2 : this.joueur1;
	}

	private void verifierFinPartie() {
		Joueur vainqueur = this.plateau.verifierVainqueur(joueur1, joueur2);

		if (vainqueur != null) {
			System.out.println("Vistoire de " + vainqueur.getNom() + "!");
			this.partieTerminee = true;
		}
	}

}
