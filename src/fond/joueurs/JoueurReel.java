package fond.joueurs;

import fond.cartes.Pioche;
import java.util.Scanner;


public class JoueurReel extends Joueur {
	
	private Scanner scanner; //pour recuperer les entrées du joueur sur clavier

	public JoueurReel(String nom, Pioche pioche) {
		super(nom, pioche);
		this.scanner=new Scanner(System.in); //creation scanner
	}
	
	
	//permet de ne pas faire crasher le programme en cas de mauvaise saisie
	private int lireEntier() {
		while (!scanner.hasNextInt()) {
			System.out.print("Saisie invalide. Entrez un nombre entier : ");
			scanner.next(); // Vide l'entrée invalide du buffer pour éviter une boucle infinie
		}
		return scanner.nextInt();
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
	
	
}
