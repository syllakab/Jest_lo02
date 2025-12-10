package modele.carte;

import java.io.Serializable;
import java.util.*;

/**
 * Pioche (paquet de cartes) du jeu Jest.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class Pioche implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    protected final Stack<Carte> cartes;
    protected final List<Carte> trophees;
    
    public Pioche(int nombreJoueurs) {
        this.cartes = new Stack<>();
        this.trophees = new ArrayList<>();
        initialiser(nombreJoueurs);
    }
    
    protected void initialiser(int nombreJoueurs) {
        List<Carte> toutes = creerToutesCartes();
        Collections.shuffle(toutes);
        
        // Extraire les trophées
        int nbTrophees = (nombreJoueurs == 3) ? 2 : 1;
        for (int i = 0; i < nbTrophees && !toutes.isEmpty(); i++) {
            Carte t = toutes.remove(0);
            t.setFaceVisible(true);
            trophees.add(t);
        }
        
        for (Carte c : toutes) {
            cartes.push(c);
        }
    }
    
    protected List<Carte> creerToutesCartes() {
        List<Carte> liste = new ArrayList<>();
        
        // Piques
        liste.add(new CarteCouleur(1, Couleur.PIQUE, Carte.ConditionTrophee.PLUS_HAUTE_COULEUR));
        liste.add(new CarteCouleur(2, Couleur.PIQUE, Carte.ConditionTrophee.MAJORITE));
        liste.add(new CarteCouleur(3, Couleur.PIQUE, Carte.ConditionTrophee.MAJORITE));
        liste.add(new CarteCouleur(4, Couleur.PIQUE, Carte.ConditionTrophee.PLUS_BASSE_COULEUR));
        
        // Trèfles
        liste.add(new CarteCouleur(1, Couleur.TREFLE, Carte.ConditionTrophee.PLUS_HAUTE_COULEUR));
        liste.add(new CarteCouleur(2, Couleur.TREFLE, Carte.ConditionTrophee.PLUS_BASSE_COULEUR));
        liste.add(new CarteCouleur(3, Couleur.TREFLE, Carte.ConditionTrophee.PLUS_HAUTE_COULEUR));
        liste.add(new CarteCouleur(4, Couleur.TREFLE, Carte.ConditionTrophee.POSSEDE_JOKER));
        
        // Carreaux
        liste.add(new CarteCouleur(1, Couleur.CARREAU, Carte.ConditionTrophee.MAJORITE));
        liste.add(new CarteCouleur(2, Couleur.CARREAU, Carte.ConditionTrophee.PLUS_HAUTE_COULEUR));
        liste.add(new CarteCouleur(3, Couleur.CARREAU, Carte.ConditionTrophee.PLUS_BASSE_COULEUR));
        liste.add(new CarteCouleur(4, Couleur.CARREAU, Carte.ConditionTrophee.MEILLEUR_JEST_SANS_JOKER));
        
        // Coeurs
        liste.add(new CarteCouleur(1, Couleur.COEUR, Carte.ConditionTrophee.MEILLEUR_JEST));
        liste.add(new CarteCouleur(2, Couleur.COEUR, Carte.ConditionTrophee.POSSEDE_JOKER));
        liste.add(new CarteCouleur(3, Couleur.COEUR, Carte.ConditionTrophee.POSSEDE_JOKER));
        liste.add(new CarteCouleur(4, Couleur.COEUR, Carte.ConditionTrophee.PLUS_BASSE_COULEUR));
        
        // Joker
        liste.add(new CarteJoker());
        
        return liste;
    }
    
    public Carte piocher() {
        return cartes.isEmpty() ? null : cartes.pop();
    }
    
    public List<Carte> piocher(int n) {
        List<Carte> piochees = new ArrayList<>();
        for (int i = 0; i < n && !cartes.isEmpty(); i++) {
            piochees.add(cartes.pop());
        }
        return piochees;
    }
    
    public boolean estVide() { return cartes.isEmpty(); }
    public int taille() { return cartes.size(); }
    public List<Carte> getTrophees() { return new ArrayList<>(trophees); }
}
