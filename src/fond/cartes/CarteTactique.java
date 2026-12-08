package fond.cartes;

public class CarteTactique extends Carte{

	private final TypeTactique type;
	
	//attributs utiles pour certaines cartes tactiques
	private Couleur couleurChoisie;
	private int forceChoisie=0;

	public CarteTactique(TypeTactique type) {
		super(type.getNom()); 
		this.type = type;
	}

	public TypeTactique getType() {
		return type;
	}
	
	public Couleur getCouleurChoisie() {
		return couleurChoisie;
	}

	public int getForceChoisie() {
		return forceChoisie;
	}

	public void definirValeurs(Couleur couleur, int force) {
		this.couleurChoisie = couleur;
		this.forceChoisie = force;
	}

	public boolean estTroupeElite() {
		return type == TypeTactique.JOKER 
			|| type == TypeTactique.ESPION 
			|| type == TypeTactique.PORTE_BOUCLIER;
	}

	public boolean estModeCombat() {
		return type == TypeTactique.COLIN_MAILLARD 
			|| type == TypeTactique.COMBAT_DE_BOUE;
	}

	public boolean estRuse() {
		return !estTroupeElite() && !estModeCombat();
	}

	@Override
	public String toString() {
		if (estTroupeElite() && couleurChoisie != null && forceChoisie > 0) {
			return "Tactique [" + getNom() + " -> " + couleurChoisie + " " + forceChoisie + "]";
		}
		return "Tactique [" + getNom() + "]";
	}
}
