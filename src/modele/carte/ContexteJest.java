package modele.carte;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Contexte d'analyse d'un Jest pour le calcul des scores.
 */
public class ContexteJest {
    
    private final List<Carte> cartes;
    
    public ContexteJest(List<Carte> cartes) {
        this.cartes = new ArrayList<>(cartes);
    }
    
    public List<Carte> getCartes() { return new ArrayList<>(cartes); }
    
    public boolean possedJoker() {
        return cartes.stream().anyMatch(Carte::estJoker);
    }
    
    public List<Carte> getCartesDeCouleur(Couleur couleur) {
        return cartes.stream()
            .filter(c -> c.getCouleur() == couleur)
            .collect(Collectors.toList());
    }
    
    public int getNombreCoeurs() {
        return (int) cartes.stream()
            .filter(c -> c.getCouleur() == Couleur.COEUR)
            .count();
    }
    
    public boolean possedeTousLesCoeurs() {
        return getNombreCoeurs() == 4;
    }
    
    public boolean estSeuleCarteDeCouleur(Carte carte) {
        if (carte.getCouleur() == null) return false;
        return getCartesDeCouleur(carte.getCouleur()).size() == 1;
    }
    
    public int getValeurEffective(Carte carte) {
        if (carte.getValeurFaciale() == 1 && estSeuleCarteDeCouleur(carte)) {
            return 5;
        }
        return carte.getValeurFaciale();
    }
    
    public Map<Integer, List<Carte>> trouverPairesNoires() {
        Map<Integer, List<Carte>> paires = new HashMap<>();
        List<Carte> piques = getCartesDeCouleur(Couleur.PIQUE);
        List<Carte> trefles = getCartesDeCouleur(Couleur.TREFLE);
        
        for (Carte pique : piques) {
            for (Carte trefle : trefles) {
                int vp = getValeurEffective(pique);
                int vt = getValeurEffective(trefle);
                if (vp == vt) {
                    List<Carte> paire = new ArrayList<>();
                    paire.add(pique);
                    paire.add(trefle);
                    paires.put(vp, paire);
                }
            }
        }
        return paires;
    }
}
