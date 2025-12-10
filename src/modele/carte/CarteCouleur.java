package modele.carte;

import modele.score.VisiteurScore;

/**
 * Carte de couleur standard (As, 2, 3, 4 dans chaque couleur).
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class CarteCouleur implements Carte {
    
    private static final long serialVersionUID = 1L;
    
    private final int valeurFaciale;
    private final Couleur couleur;
    private boolean faceVisible;
    private final ConditionTrophee conditionTrophee;
    
    public CarteCouleur(int valeurFaciale, Couleur couleur) {
        this(valeurFaciale, couleur, null);
    }
    
    public CarteCouleur(int valeurFaciale, Couleur couleur, ConditionTrophee condition) {
        this.valeurFaciale = valeurFaciale;
        this.couleur = couleur;
        this.faceVisible = false;
        this.conditionTrophee = condition;
    }
    
    @Override public int getValeurFaciale() { return valeurFaciale; }
    @Override public Couleur getCouleur() { return couleur; }
    @Override public boolean estJoker() { return false; }
    @Override public boolean estFaceVisible() { return faceVisible; }
    @Override public void setFaceVisible(boolean v) { this.faceVisible = v; }
    @Override public ConditionTrophee getConditionTrophee() { return conditionTrophee; }
    
    public boolean estAs() { return valeurFaciale == 1; }
    
    @Override
    public int accepter(VisiteurScore visiteur, ContexteJest contexte) {
        return visiteur.visiterCarteCouleur(this, contexte);
    }
    
    @Override
    public String getAffichage() {
        String v = (valeurFaciale == 1) ? "A" : String.valueOf(valeurFaciale);
        return v + couleur.getSymbole();
    }
    
    @Override public String toString() { return getAffichage(); }
}
