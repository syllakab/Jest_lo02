package modele.carte;

import java.util.List;

/**
 * Pioche étendue avec les cartes d'extension.
 */
public class PiocheEtendue extends Pioche {
    
    private static final long serialVersionUID = 1L;
    
    public PiocheEtendue(int nombreJoueurs) {
        super(nombreJoueurs);
    }
    
    @Override
    protected List<Carte> creerToutesCartes() {
        List<Carte> liste = super.creerToutesCartes();
        liste.add(new CarteDouble(Couleur.PIQUE));
        liste.add(new CarteJokerColore());
        return liste;
    }
}
