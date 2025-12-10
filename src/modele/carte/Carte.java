package modele.carte;

import modele.score.VisiteurScore;
import java.io.Serializable;

/**
 * Interface représentant une carte du jeu Jest.
 * Contient aussi l'énumération des conditions de trophée.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public interface Carte extends Serializable {
    
    /** Conditions d'attribution des trophées */
    enum ConditionTrophee {
        PLUS_HAUTE_COULEUR, PLUS_BASSE_COULEUR, MAJORITE,
        POSSEDE_JOKER, MEILLEUR_JEST, MEILLEUR_JEST_SANS_JOKER
    }
    
    int getValeurFaciale();
    
    Couleur getCouleur();
    
    boolean estJoker();
    
    boolean estFaceVisible();
    
    void setFaceVisible(boolean faceVisible);
    
    int accepter(VisiteurScore visiteur, ContexteJest contexte);
    
    String getAffichage();
    
    ConditionTrophee getConditionTrophee();
}
