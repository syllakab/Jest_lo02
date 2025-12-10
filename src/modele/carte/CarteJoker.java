package modele.carte;

import modele.score.VisiteurScore;

/**
 * Le Joker du jeu Jest.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class CarteJoker implements Carte {
    
    private static final long serialVersionUID = 1L;
    
    private boolean faceVisible;
    private final ConditionTrophee conditionTrophee;
    
    public CarteJoker() {
        this(ConditionTrophee.POSSEDE_JOKER);
    }
    
    public CarteJoker(ConditionTrophee condition) {
        this.faceVisible = false;
        this.conditionTrophee = condition;
    }
    
    @Override public int getValeurFaciale() { return 0; }
    @Override public Couleur getCouleur() { return null; }
    @Override public boolean estJoker() { return true; }
    @Override public boolean estFaceVisible() { return faceVisible; }
    @Override public void setFaceVisible(boolean v) { this.faceVisible = v; }
    @Override public ConditionTrophee getConditionTrophee() { return conditionTrophee; }
    
    @Override
    public int accepter(VisiteurScore visiteur, ContexteJest contexte) {
        return visiteur.visiterJoker(this, contexte);
    }
    
    @Override public String getAffichage() { return "JOKER"; }
    @Override public String toString() { return "Joker"; }
}
