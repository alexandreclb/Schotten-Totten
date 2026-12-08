package fond.joueurs;

import fond.cartes.Pioche;
import fond.cartes.*;
import java.util.Scanner;

public class JoueurReel extends Joueur {

	private Scanner scanner; // pour recuperer les entrées du joueur sur clavier

	public JoueurReel(String nom, Pioche pioche, boolean modeTactique) {
		super(nom, pioche, modeTactique);
		this.scanner = new Scanner(System.in); // creation scanner
	}

	// permet de ne pas faire crasher le programme en cas de mauvaise saisie
	private int lireEntier() {
		while (!scanner.hasNextInt()) {
			System.out.print("Saisie invalide. Entrez un nombre entier : ");
			scanner.next(); // Vide l'entrée invalide du buffer pour éviter une boucle infinie
		}
		return scanner.nextInt();
	}

	@Override
	public int choisirPioche() {
		System.out.print("Dans quelle pioche tirer (1 : Clan, 2 : Tactique) ? ");
		return lireEntier();
	}

	@Override
	public int choisirNumBorne() {
		System.out.print("Sur quelle borne voulez-vous poser votre carte (1 à 9) ? ");
		return lireEntier();
	}

	@Override
	public int choisirNumCarte() {
		System.out.print("Quelle carte voulez-vous jouer (indice dans votre main) ? ");
		return lireEntier();
	}

	@Override
	public int choisirBorneARevendiquer() {
		System.out.print("Numéro de la borne à revendiquer (1 à 9, ou 0 pour passer) : ");
		return lireEntier();
	}

	@Override
	// stocke les couleurs dans un tableau pour dm l'indice et renvoyer la bonne
	// couleur
	public Couleur choisirCouleurTactique() {
		Couleur[] coul = Couleur.values();
		System.out.println("Quelle couleur souhaitez vous attribuer à votre carte tactique");
		for (int i = 0; i < 6; i++) {
			System.out.println(i + " : " + coul[i]);
		}
		int index = lireEntier();
		while (index < 0 || index >= coul.length) {
			System.out.println("Indice invalide, choisissez entre 0 et 5 :");
			index = lireEntier();
		}
		return coul[index];
	}

	@Override
	public int choisirForceTactique(int min, int max) {
		System.out.print("Quelle force souhaitez vous attribuer à votre carte tactique");
		int force = lireEntier();
		while (force < min || force > max) {
			System.out.println("force invalide, choisissez entre " + min + " et " + max + " :");
			force = lireEntier();
		}
		return force;
	}

	@Override
	public int choisirActionStratege() {
		System.out.print("Stratège — Voulez-vous déplacer la carte (1) ou la défausser (2) ? ");
		int choix = lireEntier();
		while (choix != 1 && choix != 2) {
			System.out.print("Choix invalide (1 : Déplacer, 2 : Défausser) : ");
			choix = lireEntier();
		}
		return choix;
	}
}
