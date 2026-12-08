package fond.cartes;

public class Defausse extends PaquetDeCartes{

	public Defausse() {
		super();
	}
	
	@Override
	public String toString() {
		return "Défausse (" + getNombreCarte() + " cartes) : " + this.cartes;
	}
}
