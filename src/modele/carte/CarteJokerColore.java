package modele.carte;

import modele.score.VisiteurScore;

/**
 * Carte extension Joker Coloré : valeur 3, prend la couleur la plus avantageuse.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class CarteJokerColore implements Carte {
    
    private static final long serialVersionUID = 1L;
    
    private boolean faceVisible;
    
    public CarteJokerColore() {
        this.faceVisible = false;
    }
    
    @Override public int getValeurFaciale() { return 3; }
    @Override public Couleur getCouleur() { return null; }
    @Override public boolean estJoker() { return true; }
    @Override public boolean estFaceVisible() { return faceVisible; }
    @Override public void setFaceVisible(boolean v) { this.faceVisible = v; }
    @Override public ConditionTrophee getConditionTrophee() { return null; }
    
    @Override
    public int accepter(VisiteurScore visiteur, ContexteJest contexte) {
        // Retourne toujours +3 (meilleure couleur = positive)
        return 3;
    }
    
    @Override public String getAffichage() { return "JOKER★"; }
    @Override public String toString() { return "Joker Coloré"; }
}
