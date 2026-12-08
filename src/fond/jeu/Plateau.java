package fond.jeu;

import fond.joueurs.Joueur;

public class Plateau {
	private Borne[] bornes;
	
	private Joueur joueur1;
    private Joueur joueur2;
	
    //creation du plateau avec toutes les bornes
	public Plateau(Joueur joueur1, Joueur joueur2) {
		this.bornes = new Borne[9];
		
		for (int i=0; i<9;i++) {
			bornes[i]=new Borne(i+1,joueur1, joueur2);
		}
	}
	
	public Borne getBorne(int num) {
		if (num>=1 && num<=9) {
			return bornes[num-1];
		}
		return null;
	}
	
	public Borne[] getBornes() {
		return bornes;
	}
	
	//gestion de verification de victoire avec le nombre de borne
	public boolean aGagne(Joueur joueur) {
		if (compterBorne(joueur)>=5 || a3BornesAdj(joueur)) {
			return true;
		}
		return false;
	}
	
	
	//renvoie vainqueur
	public Joueur verifierVainqueur(Joueur j1, Joueur j2) {
        if (aGagne(j1)) {
            return j1;
        }
        if (aGagne(j2)) {
            return j2;
        }
        return null;
    }
	
	
	
	//cbn de bornes sont revendiquees par 1 joueur (cas ou un joueur gagne avec 5 bornes revendiquees)
	private int compterBorne(Joueur joueur) {
		int tot = 0;
		for (Borne b : bornes) {
            if (estControleePar(b, joueur)) {
                tot++;
            }
        }
        return tot;
	}
	
	
	//verif si joueur a 3 bornes adjacentes
	private boolean a3BornesAdj(Joueur joueur) {
		for (int i=0; i<7;i++) {
			if (estControleePar(bornes[i], joueur) 
					&& estControleePar(bornes[i+1], joueur)
					&& estControleePar(bornes[i+2], joueur)) {
				return true;
			}
		}
		return false;
	}
	
	//verification de borne revendiquee par qui
	private boolean estControleePar(Borne b, Joueur joueur) {
        return b.estRevendiquee() && b.getProprietaire().equals(joueur);
    }
	
	
	
	//affichage
	public String toString() {
	    StringBuilder sb = new StringBuilder();
	    sb.append("Etat du Plateau :\n");
	    for (Borne b : bornes) {
	        sb.append(b.toString()).append("\n");
	    }
	    return sb.toString();
	}
	
}

