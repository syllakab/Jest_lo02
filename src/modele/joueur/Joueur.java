package modele.joueur;

import modele.carte.*;
import modele.score.VisiteurScore;
import modele.strategie.StrategieJoueur;
import java.io.Serializable;
import java.util.*;

/**
 * Joueur du jeu Jest (humain ou IA).
 */
public class Joueur implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final String nom;
    private final boolean estVirtuel;
    private transient StrategieJoueur strategie;
    private String nomStrategie;
    private List<Carte> main;
    private List<Carte> jest;
    private Offre offre;
    private boolean aPrisCarte;
    
    public Joueur(String nom) {
        this(nom, false, null);
    }
    
    public Joueur(String nom, StrategieJoueur strategie) {
        this(nom, true, strategie);
    }
    
    private Joueur(String nom, boolean estVirtuel, StrategieJoueur strategie) {
        this.nom = nom;
        this.estVirtuel = estVirtuel;
        this.strategie = strategie;
        this.nomStrategie = (strategie != null) ? strategie.getNom() : null;
        this.main = new ArrayList<>();
        this.jest = new ArrayList<>();
        this.offre = new Offre();
        this.aPrisCarte = false;
    }
    
    public String getNom() { return nom; }
    public boolean estVirtuel() { return estVirtuel; }
    public StrategieJoueur getStrategie() { return strategie; }
    public String getNomStrategie() { return nomStrategie; }
    public List<Carte> getMain() { return new ArrayList<>(main); }
    public List<Carte> getJest() { return new ArrayList<>(jest); }
    public Offre getOffre() { return offre; }
    public boolean aPrisCarte() { return aPrisCarte; }
    
    public void setMain(List<Carte> cartes) { this.main = new ArrayList<>(cartes); }
    public void setAPrisCarte(boolean v) { this.aPrisCarte = v; }
    public void reinitialiserStatutTour() { this.aPrisCarte = false; }
    
    public void setStrategie(StrategieJoueur s) {
        this.strategie = s;
        this.nomStrategie = (s != null) ? s.getNom() : null;
    }
    
    public void ajouterALaMain(Carte carte) { main.add(carte); }
    
    public void ajouterAuJest(Carte carte) {
        carte.setFaceVisible(false);
        jest.add(carte);
    }
    
    public void creerOffre(Carte carteFaceCachee) {
        Carte carteFaceVisible = null;
        for (Carte c : main) {
            if (c != carteFaceCachee) {
                carteFaceVisible = c;
                break;
            }
        }
        offre.setCarteFaceCachee(carteFaceCachee);
        offre.setCarteFaceVisible(carteFaceVisible);
        main.clear();
    }
    
    public int calculerScore(VisiteurScore visiteur) {
        return visiteur.calculerScoreTotal(new ContexteJest(jest));
    }
    
    public ContexteJest getContexteJest() {
        return new ContexteJest(jest);
    }
    
    public void revelerJest() {
        for (Carte c : jest) c.setFaceVisible(true);
    }
    
    @Override public String toString() {
        if (estVirtuel) return nom + " (IA: " + nomStrategie + ")";
        return nom;
    }
    
    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return nom.equals(((Joueur) obj).nom);
    }
    
    @Override public int hashCode() { return nom.hashCode(); }
}
