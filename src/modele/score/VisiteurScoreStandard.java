package modele.score;

import modele.carte.*;

/**
 * Calcul des scores standard du Jest.
 */
public class VisiteurScoreStandard implements VisiteurScore {
    
    @Override
    public int visiterCarteCouleur(CarteCouleur carte, ContexteJest contexte) {
        Couleur couleur = carte.getCouleur();
        int valeur = contexte.getValeurEffective(carte);
        
        switch (couleur) {
            case PIQUE:
            case TREFLE:
                return valeur;
            case CARREAU:
                return -valeur;
            case COEUR:
                return calculerValeurCoeur(valeur, contexte);
            default:
                return 0;
        }
    }
    
    private int calculerValeurCoeur(int valeur, ContexteJest contexte) {
        if (!contexte.possedJoker()) return 0;
        if (contexte.possedeTousLesCoeurs()) return valeur;
        return -valeur;
    }
    
    @Override
    public int visiterJoker(CarteJoker carte, ContexteJest contexte) {
        if (contexte.getNombreCoeurs() == 0) return 4;
        return 0;
    }
    
    @Override
    public int calculerBonusPairesNoires(ContexteJest contexte) {
        return contexte.trouverPairesNoires().size() * 2;
    }
}
