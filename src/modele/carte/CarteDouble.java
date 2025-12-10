package modele.carte;

import modele.score.VisiteurScore;

/**
 * Carte extension Double : double la valeur de la plus haute carte de sa couleur.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class CarteDouble implements Carte {
    
    private static final long serialVersionUID = 1L;
    
    private final Couleur couleur;
    private boolean faceVisible;
    
    public CarteDouble(Couleur couleur) {
        this.couleur = couleur;
        this.faceVisible = false;
    }
    
    @Override public int getValeurFaciale() { return 0; }
    @Override public Couleur getCouleur() { return couleur; }
    @Override public boolean estJoker() { return false; }
    @Override public boolean estFaceVisible() { return faceVisible; }
    @Override public void setFaceVisible(boolean v) { this.faceVisible = v; }
    @Override public ConditionTrophee getConditionTrophee() { return null; }
    
    @Override
    public int accepter(VisiteurScore visiteur, ContexteJest contexte) {
        // Trouver la plus haute carte de même couleur
        int plusHaute = 0;
        for (Carte c : contexte.getCartesDeCouleur(couleur)) {
            if (c != this && c.getValeurFaciale() > plusHaute) {
                plusHaute = c.getValeurFaciale();
            }
        }
        return couleur.estPositive() ? plusHaute : -plusHaute;
    }
    
    @Override public String getAffichage() { return "x2" + couleur.getSymbole(); }
    @Override public String toString() { return getAffichage(); }
}
