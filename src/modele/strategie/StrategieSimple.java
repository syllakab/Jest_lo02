package modele.strategie;

import modele.carte.*;
import modele.jeu.EtatJeu;
import modele.joueur.Joueur;
import java.util.*;

/**
 * Stratégie simple pour les IA.
 */
public class StrategieSimple implements StrategieJoueur {
    
    private final Random aleatoire = new Random();
    
    @Override public String getNom() { return "Simple"; }
    
    @Override
    public Carte choisirCarteFaceCachee(List<Carte> main, EtatJeu etat) {
        Carte meilleure = main.get(0);
        int meilleureValeur = evaluer(meilleure);
        for (Carte c : main) {
            int v = evaluer(c);
            if (v > meilleureValeur) {
                meilleureValeur = v;
                meilleure = c;
            }
        }
        return meilleure;
    }
    
    private int evaluer(Carte carte) {
        if (carte.estJoker()) return 3;
        Couleur c = carte.getCouleur();
        int v = carte.getValeurFaciale();
        if (c == Couleur.PIQUE || c == Couleur.TREFLE) return v + 2;
        if (c == Couleur.CARREAU) return -v;
        return 0;
    }
    
    @Override
    public Joueur choisirOffreAPrendre(Joueur joueurActuel, List<Joueur> disponibles, EtatJeu etat) {
        if (disponibles.isEmpty()) return null;
        if (disponibles.size() == 1) return disponibles.get(0);
        
        Joueur meilleur = null;
        int meilleurScore = Integer.MIN_VALUE;
        
        for (Joueur j : disponibles) {
            if (j.equals(joueurActuel)) continue;
            Carte visible = j.getOffre().getCarteFaceVisible();
            int score = evaluer(visible) + visible.getValeurFaciale();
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
        int score = evaluer(visible);
        if (score >= 4) return true;
        if (score < -2) return false;
        return aleatoire.nextDouble() < 0.6;
    }
}
