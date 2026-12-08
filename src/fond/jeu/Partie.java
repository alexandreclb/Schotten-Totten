package fond.jeu;

import fond.joueurs.*;
import fond.cartes.*;
import fond.evaluation.*;
import java.util.List;

public class Partie {

	// singleton partie
	private static Partie partie;

	// attributs utiles
	private Joueur joueur1;
	private Joueur joueur2;
	private Joueur joueurCourant;

	private Plateau plateau;
	private Pioche pioche;
	private Defausse defausse;
	private EvaluationFormation evaluateur;

	private Pioche piocheTactique;
	private boolean modeTactique;

	private boolean partieTerminee;

	// constructeur sans parametre car singletons
	private Partie() {
		this.pioche = new Pioche(false);
		this.defausse = new Defausse();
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
	
	public Defausse getDefausse() {
		return this.defausse;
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

		//recommencer tant que coup non valide
		while (!coupValide) {
			
			//dm la carte a jouer
			int numC = this.joueurCourant.choisirNumCarte();
			Carte carteChoisie = this.joueurCourant.getCarte(numC);

			//prb si mauvaise saisie pour la carte
			if (carteChoisie == null) {
				System.out.println("Carte invalide, veuillez recommencer.");
				continue;
			}

			// 1 Vérifier la limite d'écart si c'est une carte tactique (+1 max)
			if (carteChoisie instanceof CarteTactique && !peutJouerCarteTactique(this.joueurCourant)) {
				System.out.println("Vous avez déjà joué une carte tactique de plus que votre adversaire.");
				continue;
			}

			// 2 Cas d'une RUSE (pas de pose sur une borne)
			if (carteChoisie instanceof CarteTactique && ((CarteTactique) carteChoisie).estRuse()) {
				CarteTactique ruse = (CarteTactique) this.joueurCourant.jouerCarte(numC);
				executerRuse(ruse); // Méthode dédiée qu'on remplira à l'Étape 5
				this.joueurCourant.incrementerNbTactiquesJouees();
				coupValide = true;
				continue;
			}

			// 3 pour toutes les autres cartes (Clan, Troupe d'Élite, Mode de Combat), il faut une borne
			int numB = this.joueurCourant.choisirNumBorne();
			Borne b = this.plateau.getBorne(numB);

			if (b == null || b.estRevendiquee()) {
				System.out.println("Borne invalide ou déjà revendiquée.");
				continue;
			}

			// 3a Cas d'un MODE DE COMBAT (s'applique à la borne, ne va pas dans coteJ1/coteJ2)
			if (carteChoisie instanceof CarteTactique && ((CarteTactique) carteChoisie).estModeCombat()) {
				CarteTactique mc = (CarteTactique) this.joueurCourant.jouerCarte(numC);
				//activer bonne modif de borne selon le type
				if (mc.getType() == TypeTactique.COLIN_MAILLARD) {
					b.activerColinMaillard();
				} else if (mc.getType() == TypeTactique.COMBAT_DE_BOUE) {
					b.activerCombatDeBoue();
				}
				this.joueurCourant.incrementerNbTactiquesJouees();
				coupValide = true;
				continue;
			}

			// 3b. Cas d'une CARTE CLAN ou TROUPE D'ÉLITE (va dans coteJ1 ou coteJ2)
			if (b.peutAjouterCarte(this.joueurCourant)) {
				Carte c = this.joueurCourant.jouerCarte(numC);
				
				//si c'est une troupe d'elite
				if (c instanceof CarteTactique) {
					CarteTactique ct = (CarteTactique) c;
					Couleur coul = this.joueurCourant.choisirCouleurTactique();
					int force;
					
					if (ct.getType() == TypeTactique.ESPION) {
						force = 7;
					} else if (ct.getType() == TypeTactique.PORTE_BOUCLIER) {
						force = this.joueurCourant.choisirForceTactique(1, 3);
					} else /*forcement joker*/{
						force = this.joueurCourant.choisirForceTactique(1, 9);
					}
					
					ct.definirValeurs(coul, force);
					this.joueurCourant.incrementerNbTactiquesJouees();
				}
				//si c'est une carte clan
				b.ajouterCarte(c, this.joueurCourant);
				
				coupValide = true;
			} else {
				System.out.println("Impossible d'ajouter une carte sur cette borne.");
			}
		}
	}

	// sert pour savoir si un joueur a joue trop de cartes tactiques par rapport a
	// adversaire
	public boolean peutJouerCarteTactique(Joueur joueur) {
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

	//gestion du type ruse
	private void executerRuse(CarteTactique ruse) {
		//recup le joueur adverse
		Joueur adversaire = (this.joueurCourant == this.joueur1) ? this.joueur2 : this.joueur1;
		
		switch (ruse.getType()) {
		case CHASSEUR_DE_TETES:
			executerChasseurDeTete();
			break;
		case STRATEGE:
			executerStratege();
			break;
		case BANSHEE:
			executerBanshee(adversaire);
			break;
		case TRAITRE:
			executerTraitre(adversaire);
			break;
		default:
			break;
	}

	// La carte Ruse utilisée va toujours dans la défausse
	this.defausse.ajouterCarte(ruse);
	}

	//pioche 3 cartes puis en jette 2
	private void executerChasseurDeTete() {
		for (int i = 0; i < 3; i++) {
			phasePioche();
		}
		for (int i = 0; i < 2; i++) {
			this.joueurCourant.afficherInfoJoueur();
			System.out.println("Choisissez une carte de votre main à remettre sous la pioche (" + (i + 1) + "/2) :");
			Carte c = null;
			while (c == null) {
				int idx = this.joueurCourant.choisirNumCarte();
				//ici on ne joue pas vrm la carte c'est juste pour la retirer de la main (seule methode utilisant l'indice
				c = this.joueurCourant.jouerCarte(idx);
			}
			if (c instanceof CarteTactique) {
				this.piocheTactique.remettreSousPioche(c);
			} else {
				this.pioche.remettreSousPioche(c);
			}
		}
	}

	//deplace ou defausse une carte sur une borne non revendiquee
	private void executerStratege() {
		//choisir la borne de laquelle enlever la carte
		System.out.println("STRATÈGE : Choisissez une de vos bornes non revendiquées :");
		Borne b1 = this.plateau.getBorne(this.joueurCourant.choisirNumBorne());
		if (b1 == null || b1.estRevendiquee() || b1.getCoteJoueur(this.joueurCourant).isEmpty()) {
			System.out.println("Aucune carte deplacable sur cette borne.");
			return;
		}
		
		//choisir la carte sur cette borne
		System.out.println("Cartes sur cette borne : " + b1.getCoteJoueur(this.joueurCourant));
		int idxCarte = this.joueurCourant.choisirNumCarte();
		Carte c = b1.retirerCarte(this.joueurCourant, idxCarte);
		if (c == null) {
			System.out.println("Indice de carte invalide.");
			return;
		}
		
		//selon le choix du joueur (1 = poser sur borne, 2=defausser) realiser action
		int action = this.joueurCourant.choisirActionStratege();
		if (action == 1) {
			System.out.println("Choisissez la borne sur laquelle poser :");
			Borne b2 = this.plateau.getBorne(this.joueurCourant.choisirNumBorne());
			if (b2 != null && !b2.estRevendiquee() && b2.peutAjouterCarte(this.joueurCourant)) {
				b2.ajouterCarte(c, this.joueurCourant);
				return;
			}
			System.out.println("Destination invalide, la carte est envoyée en défausse.");
		}
		this.defausse.ajouterCarte(c);
		
	}

	//defausse une carte sur borne adverse
	private void executerBanshee(Joueur adversaire) {
		System.out.println("BANSHEE : Choisissez une borne non revendiquée :");
		Borne b = this.plateau.getBorne(this.joueurCourant.choisirNumBorne());
		if (b == null || b.estRevendiquee() || b.getCoteJoueur(adversaire).isEmpty()) {
			System.out.println("Aucune carte adverse à retirer sur cette borne.");
			return;
		}

		System.out.println("Cartes adverses sur cette borne : " + b.getCoteJoueur(adversaire));
		int idxCarte = this.joueurCourant.choisirNumCarte();
		Carte c = b.retirerCarte(adversaire, idxCarte);
		if (c != null) {
			this.defausse.ajouterCarte(c);
			System.out.println("Carte défaussée : " + c);
		} else {
			System.out.println("Indice de carte invalide.");
		}
	}
	
	//vole carte clan adverse et pose de son cote
	private void executerTraitre(Joueur adversaire) {
		
		//choisir la borne adverse
		System.out.println("TRAÎTRE : Choisissez une borne non revendiquée :");
		Borne source = this.plateau.getBorne(this.joueurCourant.choisirNumBorne());
		List<Carte> coteAdv = (source != null) ? source.getCoteJoueur(adversaire) : null;
		if (source == null || source.estRevendiquee() || coteAdv == null || coteAdv.isEmpty()) {
			System.out.println("Aucune carte adverse disponible sur cette borne.");
			return;
		}

		//choisir la carte sur cette borne
		System.out.println("Cartes adverses sur cette borne : " + coteAdv);
		int idxCarte = this.joueurCourant.choisirNumCarte();
		if (idxCarte < 0 || idxCarte >= coteAdv.size()) {
			System.out.println("Indice de carte invalide.");
			return;
		}

		//traitre ne peut voler qu'une carte clan
		if (!(coteAdv.get(idxCarte) instanceof CarteClan)) {
			System.out.println("Traître ne peut voler qu'une carte Clan !");
			return;
		}

		//poser la carte 
		System.out.println("Choisissez la borne où poser la carte volée :");
		Borne dest = this.plateau.getBorne(this.joueurCourant.choisirNumBorne());
		if (dest != null && !dest.estRevendiquee() && dest.peutAjouterCarte(this.joueurCourant)) {
			Carte volee = source.retirerCarte(adversaire, idxCarte);
			dest.ajouterCarte(volee, this.joueurCourant);
			System.out.println("Carte volée et posée : " + volee);
		} else {
			System.out.println("Borne de destination invalide.");
		}
	}
}
