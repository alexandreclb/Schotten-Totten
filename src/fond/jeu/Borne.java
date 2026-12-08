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

    //modificateurs tactiques 
    private boolean colinMaillard = false;
    private boolean combatDeBoue = false;
    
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
    
    public List<Carte> getCoteJoueur(Joueur joueur) {
    	if (joueur.equals(joueur1)) {
    		return this.coteJ1;
    	} else if (joueur.equals(joueur2)) {
    		return this.coteJ2;
    	}
    	return null;
    }
    
    //gestion des modif tactiques
    public boolean isColinMaillard() {
    	return this.colinMaillard;
    }

    public void activerColinMaillard() {
    	this.colinMaillard = true;
    }

    public boolean isCombatDeBoue() {
    	return this.combatDeBoue;
    }

    public void activerCombatDeBoue() {
    	this.combatDeBoue = true;
    	this.premierComplet = null; //la borne necessite mtn 4 cartes, on n'est plus complet à 3
    }
    
    //permet de savoir le nombres de cartes qu'il est possible de poser sur une borne selon combat de boue
    public int getNbCartesRequises() {
    	return this.combatDeBoue ? 4 : 3;
    }
    
    public boolean peutAjouterCarte(Joueur joueur) {
    	//si borne deja revendiquee, pas possible
    	if (revendiquee==true) {
    		return false;
    	}
    	
    	//on verifie qui est le joueur et si son cote est deja rempli
    	if (joueur.equals(joueur1)) {
    		return coteJ1.size()<getNbCartesRequises();
    	} else if (joueur.equals(joueur2)) {
    		return coteJ2.size()<getNbCartesRequises();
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
        		if (premierComplet == null && coteJ1.size()==getNbCartesRequises()) {
        			premierComplet = joueur;
        		}
        			
    		} else if (joueur.equals(joueur2)) {
    			coteJ2.add(carte);
        		if (premierComplet == null && coteJ2.size()==getNbCartesRequises()) {
        			premierComplet = joueur;
        		}
    		}
    	}
    }
	
    //sert pour les ruses
    public Carte retirerCarte(Joueur joueur, int indiceCarte) {
    	if (this.revendiquee) {
    		return null;
    	}
    	
    	List<Carte> cote; 
    	
    	if (joueur == this.joueur1) {
    		cote = getCoteJ1();
    	} else  {
    		cote = getCoteJ2();
    	}
    	
    	if (cote != null && indiceCarte >= 0 && indiceCarte < cote.size()) {
    		Carte retiree = cote.remove(indiceCarte);
    		// Si un côté repasse sous le nombre de cartes requis, il n'est plus le premier complet
    		if (cote.size() < getNbCartesRequises()) {
    			this.premierComplet = null;
    		}
    		return retiree;
    	}
    	return null;
    }
    
    
	//sert pour savoir si la borne est revendicable selon le nombre de cartes posees
	public boolean borneComplete() {
		return coteJ1.size()==getNbCartesRequises() && coteJ2.size()==getNbCartesRequises();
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
		if (this.combatDeBoue) {
			sb.append("{Combat de boue (4 cartes)}");
		}
		if (this.colinMaillard) {
			sb.append("{Colin-Maillard (somme uniquement)}");
		}
		sb.append("\nCôté "+this.joueur1.getNom()+" : ").append(this.coteJ1).append("\n");
	    sb.append("Côté "+this.joueur2.getNom()+" : ").append(this.coteJ2).append("\n");
	    return sb.toString();
	}
	
}
