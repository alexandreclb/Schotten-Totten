package fond.jeu;

import java.util.List;
import java.util.ArrayList;


import fond.cartes.Carte;
import fond.joueurs.Joueur;


public class Borne {
	//permet d'identifier chaque borne
	private int numBorne;
	
	//liste des cartes de chaque cote de la borne
	private List<Carte> coteJ1;
	private List<Carte> coteJ2;
	
	//libre ou pas
	private boolean revendiquee;
	private Joueur proprietaire;
	private Joueur premierComplet;
	
	//associer les 2 joueurs de la partie à cette borne
	private Joueur joueur1;
    private Joueur joueur2;

	//constructeur
    public Borne(int numBorne, Joueur joueur1, Joueur joueur2) {
        this.numBorne = numBorne;
        this.coteJ1 = new ArrayList<>();
        this.coteJ2 = new ArrayList<>();
        this.revendiquee = false;
        this.proprietaire = null;
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
    }
	
    //getters
    public int getNumBorne() {
        return numBorne;
    }

    public boolean estRevendiquee() {
        return revendiquee;
    }

    public Joueur getProprietaire() {
        return proprietaire;
    }
    
    public Joueur getPremierComplet() {
        return premierComplet;
    }

    public List<Carte> getCoteJ1() {
        return coteJ1;
    }

    public List<Carte> getCoteJ2() {
        return coteJ2;
    }
    
    public boolean peutAjouterCarte(Joueur joueur) {
    	//si borne deja revendiquee, pas possible
    	if (revendiquee==true) {
    		return false;
    	}
    	
    	//on verifie qui est le joueur et si son cote est deja rempli
    	if (joueur.equals(joueur1)) {
    		return coteJ1.size()<3;
    	} else if (joueur.equals(joueur2)) {
    		return coteJ2.size()<3;
    	}
    	return false;
    }
    
    //joueur pose une carte de son cote de la borne
    public void ajouterCarte(Carte carte, Joueur joueur) {
    	if (peutAjouterCarte(joueur)) {
    		//on rajoute la carte du cote du joueur en cours
    		if (joueur.equals(joueur1)) {
    			coteJ1.add(carte);
    			
        		//si on atteint la 3e carte en premier on maj premierComplet (cas ou il y a une egalite totale sur borne)
        		if (premierComplet == null && coteJ1.size()==3) {
        			premierComplet = joueur;
        		}
        			
    		} else if (joueur.equals(joueur2)) {
    			coteJ2.add(carte);
        		if (premierComplet == null && coteJ2.size()==3) {
        			premierComplet = joueur;
        		}
    		}
    	}
    }
	
	//sert pour savoir si la borne est revendicable selon le nombre de cartes posees
	public boolean borneComplete() {
		return coteJ1.size()==3 && coteJ2.size()==3;
	}
	
	//attribue borne à un gagnant
	public void revendiquerBorne(Joueur gagnant) {
		this.revendiquee=true;
		this.proprietaire=gagnant;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("Borne n°").append(numBorne);
		sb.append(" Revendiquée : ").append(revendiquee);
		if (revendiquee && proprietaire != null) {
	        sb.append("Propriétaire : ").append(proprietaire.getNom());
	    }
		sb.append("\nCôté Joueur 1 : ").append(this.coteJ1).append("\n");
	    sb.append("Côté Joueur 2 : ").append(this.coteJ2).append("\n");
	    return sb.toString();
	}
	
}
