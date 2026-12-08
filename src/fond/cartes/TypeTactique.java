package fond.cartes;

public enum TypeTactique {
	JOKER("Joker"),
	ESPION("Espion"),
	PORTE_BOUCLIER("Porte-Bouclier"),
	COLIN_MAILLARD("Colin-Maillard"),
	COMBAT_DE_BOUE("Combat de Boue"),
	CHASSEUR_DE_TETES("Chasseur de Têtes"),
	STRATEGE("Stratège"),
	BANSHEE("Banshee"),
	TRAITRE("Traître");

	private final String nom;

	TypeTactique(String nom) {
		this.nom = nom;
	}

	public String getNom() {
		return nom;
	}
	
}
