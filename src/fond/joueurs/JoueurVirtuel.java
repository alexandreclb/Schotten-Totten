package fond.joueurs;

import fond.cartes.Couleur;
import fond.cartes.Pioche;
import fond.strategie.StrategieJeu;
import fond.strategie.StrategieSimple;

public class JoueurVirtuel extends Joueur {

	//strategie utilisee par le joueur virtuel
	private StrategieJeu strategie;

	public JoueurVirtuel(String nom, Pioche pioche, boolean modeTactique) {
		super(nom, pioche, modeTactique);

		//par defaut le joueur virtuel utilise une strategie simple
		this.strategie = new StrategieSimple();
	}

	public void setStrategie(StrategieJeu strategie) {
		this.strategie = strategie;
	}

	@Override
	public int choisirPioche() {

		//la strategie choisit entre la pioche clan et tactique
		return this.strategie.choisirPioche();
	}

	@Override
	public int choisirNumBorne() {

		//demande a la strategie de choisir une borne
		int choix = this.strategie.choisirNumBorne(this);

		System.out.println(this.nom + " choisit la borne n°" + choix);

		return choix;
	}

	@Override
	public int choisirNumCarte() {

		//demande a la strategie de choisir une carte dans la main
		int choix = this.strategie.choisirNumCarte(this);

		System.out.println(this.nom + " choisit la carte n°" + choix);

		return choix;
	}

	@Override
	public int choisirBorneARevendiquer() {

		//demande a la strategie si une borne peut etre revendiquee
		int choix = this.strategie.choisirBorneARevendiquer(this);

		if (choix != 0) {
			System.out.println(this.nom + " revendique la borne n°" + choix);
		}

		return choix;
	}

	@Override
	public Couleur choisirCouleurTactique() {

		//la strategie choisit une couleur pour certaines cartes tactiques
		return this.strategie.choisirCouleurTactique();
	}

	@Override
	public int choisirForceTactique(int min, int max) {

		//la strategie choisit une force dans les limites donnees
		return this.strategie.choisirForceTactique(min, max);
	}

	@Override
	public int choisirActionStratege() {

		//la strategie choisit l'action de la carte stratege
		return this.strategie.choisirActionStratege();
	}
}