package modele.strategie;

import modele.carte.*;
import modele.jeu.EtatJeu;
import modele.joueur.Joueur;
import modele.score.*;
import java.util.*;

/**
 * Stratégie agressive pour les IA.
 */
public class StrategieAgressive implements StrategieJoueur {
    
    private final VisiteurScore visiteur = new VisiteurScoreStandard();
    
    @Override public String getNom() { return "Agressive"; }
    
    @Override
    public Carte choisirCarteFaceCachee(List<Carte> main, EtatJeu etat) {
        Carte meilleure = main.get(0);
        int meilleureValeur = evaluerPourCacher(meilleure);
        for (Carte c : main) {
            int v = evaluerPourCacher(c);
            if (v > meilleureValeur) {
                meilleureValeur = v;
                meilleure = c;
            }
        }
        return meilleure;
    }
    
    private int evaluerPourCacher(Carte carte) {
        if (carte.estJoker()) return 5;
        Couleur c = carte.getCouleur();
        int v = carte.getValeurFaciale();
        if (c == Couleur.PIQUE) return v + 5;
        if (c == Couleur.TREFLE) return v + 3;
        if (c == Couleur.CARREAU) return -v;
        return 1;
    }
    
    @Override
    public Joueur choisirOffreAPrendre(Joueur joueurActuel, List<Joueur> disponibles, EtatJeu etat) {
        if (disponibles.isEmpty()) return null;
        
        Joueur meilleur = null;
        int meilleurScore = Integer.MIN_VALUE;
        
        for (Joueur j : disponibles) {
            if (j.equals(joueurActuel) && disponibles.size() > 1) continue;
            Carte visible = j.getOffre().getCarteFaceVisible();
            List<Carte> jestSimule = new ArrayList<>(joueurActuel.getJest());
            jestSimule.add(visible);
            int score = visiteur.calculerScoreTotal(new ContexteJest(jestSimule));
            score += visible.getValeurFaciale() * 2;
            if (score > meilleurScore) {
                meilleurScore = score;
                meilleur = j;
            }
        }
        return (meilleur != null) ? meilleur : disponibles.get(0);
    }
    
    @Override
    public boolean choisirCarteFaceVisible(List<Carte> offre, Joueur prop, EtatJeu etat) {
        Carte visible = offre.get(1);
        return evaluerPourPrendre(visible) >= 0;
    }
    
    private int evaluerPourPrendre(Carte carte) {
        if (carte.estJoker()) return 4;
        Couleur c = carte.getCouleur();
        int v = carte.getValeurFaciale();
        if (c == Couleur.PIQUE || c == Couleur.TREFLE) return v;
        if (c == Couleur.CARREAU) return -v;
        return 0;
    }
}
