package controle;

import java.util.Scanner;
import fond.joueurs.*;
import fond.jeu.Partie;

public class ControleurJeu {
	public static void main(String[] args) {
		
		Scanner scanner = new Scanner(System.in);
		
		//1 : recup instance unique de partie
		Partie partie = Partie.getInstance();
		
		//2 : choix du mode
		System.out.println("Choisir le mode de jeu :");
		System.out.println("1. Mode Classique");
		System.out.println("2. Mode Tactique");
		int choixMode = scanner.nextInt();
		scanner.nextLine();
		boolean modeTactique = (choixMode == 2);
		partie.setModeTactique(modeTactique);
		
		//2 : creer les joueurs en leur passant la pioche
		System.out.println("Nom du Joueur 1 : ");
		String nom1 = scanner.nextLine();
		Joueur j1 = new JoueurReel(nom1, partie.getPioche(), modeTactique);
		
		//dm si veut affronter bot ou vrai joueur
		System.out.print("Jouer contre une IA (1) ou un Humain (2) ? ");
        int choix = scanner.nextInt();
        scanner.nextLine(); // vider le retour à la ligne

        Joueur j2;
        if (choix == 1) {
            j2 = new JoueurVirtuel("Ordinateur", partie.getPioche(), modeTactique);
        } else {
            System.out.print("Nom du Joueur 2 : ");
            String nom2 = scanner.nextLine();
            j2 = new JoueurReel(nom2, partie.getPioche(), modeTactique);
        }

        //3 : Initialiser et lancer la partie
        partie.initialiserPartie(j1, j2);
        partie.lancerTour();
		


    }
}
