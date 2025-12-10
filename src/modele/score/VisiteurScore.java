package modele.score;

import modele.carte.*;

/**
 * Interface Visitor pour le calcul des scores.
 */
public interface VisiteurScore {
    int visiterCarteCouleur(CarteCouleur carte, ContexteJest contexte);
    int visiterJoker(CarteJoker carte, ContexteJest contexte);
    int calculerBonusPairesNoires(ContexteJest contexte);
    
    default int calculerScoreTotal(ContexteJest contexte) {
        int total = 0;
        for (Carte carte : contexte.getCartes()) {
            total += carte.accepter(this, contexte);
        }
        total += calculerBonusPairesNoires(contexte);
        return total;
    }
}
