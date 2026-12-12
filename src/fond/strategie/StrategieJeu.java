package fond.strategie;

import fond.cartes.Couleur;
import fond.joueurs.Joueur;

//interface qui definit les choix qu'une strategie doit pouvoir faire
public interface StrategieJeu {

	//choisir entre la pioche clan et la pioche tactique
	int choisirPioche();

	//choisir une borne ou jouer une carte
	int choisirNumBorne(Joueur joueur);

	//choisir une carte dans la main du joueur
	int choisirNumCarte(Joueur joueur);

	//choisir une borne a revendiquer
	int choisirBorneARevendiquer(Joueur joueur);

	//choisir une couleur pour certaines cartes tactiques
	Couleur choisirCouleurTactique();

	//choisir une force pour certaines cartes tactiques
	int choisirForceTactique(int min, int max);

	//choisir l'action de la carte stratege
	int choisirActionStratege();
}