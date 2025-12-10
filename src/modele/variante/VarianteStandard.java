package modele.variante;

import modele.carte.*;
import modele.jeu.EtatJeu;
import modele.joueur.Joueur;
import modele.score.VisiteurScore;
import java.util.*;

/**
 * Variante standard du jeu Jest.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class VarianteStandard implements VarianteJeu {
    
    @Override public String getNom() { return "Standard"; }
    @Override public String getDescription() { return "Règles standard du Jest"; }
    
    @Override
    public int determinerPremierJoueur(EtatJeu etat) {
        List<Joueur> joueurs = etat.getJoueurs();
        int meilleur = 0;
        int meilleureValeur = -1;
        Couleur meilleureCouleur = null;
        
        for (int i = 0; i < joueurs.size(); i++) {
            Carte visible = joueurs.get(i).getOffre().getCarteFaceVisible();
            if (visible != null) {
                int v = visible.getValeurFaciale();
                Couleur c = visible.getCouleur();
                if (v > meilleureValeur || 
                    (v == meilleureValeur && c != null && meilleureCouleur != null && c.estPlusFortQue(meilleureCouleur))) {
                    meilleureValeur = v;
                    meilleureCouleur = c;
                    meilleur = i;
                }
            }
        }
        return meilleur;
    }
    
    @Override
    public int determinerJoueurSuivant(EtatJeu etat, Joueur cible) {
        List<Joueur> joueurs = etat.getJoueurs();
        List<Joueur> restants = etat.getJoueursNAyantPasPris();
        
        if (!cible.aPrisCarte()) {
            return joueurs.indexOf(cible);
        }
        
        Joueur prochain = null;
        int meilleureValeur = -1;
        Couleur meilleureCouleur = null;
        
        for (Joueur j : restants) {
            Carte visible = j.getOffre().getCarteFaceVisible();
            if (visible != null) {
                int v = visible.getValeurFaciale();
                Couleur c = visible.getCouleur();
                if (v > meilleureValeur || 
                    (v == meilleureValeur && c != null && meilleureCouleur != null && c.estPlusFortQue(meilleureCouleur))) {
                    meilleureValeur = v;
                    meilleureCouleur = c;
                    prochain = j;
                }
            }
        }
        return prochain != null ? joueurs.indexOf(prochain) : 0;
    }
    
    @Override
    public void attribuerTrophees(EtatJeu etat, VisiteurScore visiteur) {
        for (Carte trophee : etat.getTrophees()) {
            Joueur gagnant = determinerGagnantTrophee(etat, trophee, visiteur);
            if (gagnant != null) gagnant.ajouterAuJest(trophee);
        }
    }
    
    private Joueur determinerGagnantTrophee(EtatJeu etat, Carte trophee, VisiteurScore visiteur) {
        Carte.ConditionTrophee condition = trophee.getConditionTrophee();
        if (condition == null) return null;
        
        List<Joueur> joueurs = etat.getJoueurs();
        
        switch (condition) {
            case MEILLEUR_JEST:
                return trouverMeilleurJest(joueurs, visiteur, false);
            case MEILLEUR_JEST_SANS_JOKER:
                return trouverMeilleurJest(joueurs, visiteur, true);
            case POSSEDE_JOKER:
                for (Joueur j : joueurs) {
                    if (j.getContexteJest().possedJoker()) return j;
                }
                return null;
            case PLUS_HAUTE_COULEUR:
                return trouverPlusHauteDeCouleur(joueurs, trophee);
            case PLUS_BASSE_COULEUR:
                return trouverPlusBasseDeCouleur(joueurs, trophee);
            case MAJORITE:
                return trouverMajorite(joueurs, trophee);
            default:
                return null;
        }
    }
    
    private Joueur trouverMeilleurJest(List<Joueur> joueurs, VisiteurScore visiteur, boolean exclureJoker) {
        Joueur meilleur = null;
        int meilleurScore = Integer.MIN_VALUE;
        
        for (Joueur j : joueurs) {
            if (exclureJoker && j.getContexteJest().possedJoker()) continue;
            int score = j.calculerScore(visiteur);
            if (score > meilleurScore) {
                meilleurScore = score;
                meilleur = j;
            }
        }
        return meilleur;
    }
    
    private Joueur trouverPlusHauteDeCouleur(List<Joueur> joueurs, Carte trophee) {
        Couleur cible = determinerCouleurCible(trophee);
        if (cible == null) return null;
        
        Joueur meilleur = null;
        int plusHaute = -1;
        
        for (Joueur j : joueurs) {
            for (Carte c : j.getJest()) {
                if (c.getCouleur() == cible && c.getValeurFaciale() > plusHaute) {
                    plusHaute = c.getValeurFaciale();
                    meilleur = j;
                }
            }
        }
        return meilleur;
    }
    
    private Joueur trouverPlusBasseDeCouleur(List<Joueur> joueurs, Carte trophee) {
        Couleur cible = determinerCouleurCible(trophee);
        if (cible == null) return null;
        
        Joueur meilleur = null;
        int plusBasse = Integer.MAX_VALUE;
        
        for (Joueur j : joueurs) {
            for (Carte c : j.getJest()) {
                if (c.getCouleur() == cible && c.getValeurFaciale() < plusBasse) {
                    plusBasse = c.getValeurFaciale();
                    meilleur = j;
                }
            }
        }
        return meilleur;
    }
    
    private Joueur trouverMajorite(List<Joueur> joueurs, Carte trophee) {
        int valeurCible = trophee.getValeurFaciale();
        Joueur meilleur = null;
        int maxCount = 0;
        
        for (Joueur j : joueurs) {
            int count = 0;
            for (Carte c : j.getJest()) {
                if (c.getValeurFaciale() == valeurCible) count++;
            }
            if (count > maxCount) {
                maxCount = count;
                meilleur = j;
            }
        }
        return meilleur;
    }
    
    private Couleur determinerCouleurCible(Carte trophee) {
        Couleur c = trophee.getCouleur();
        int v = trophee.getValeurFaciale();
        
        if (c == Couleur.PIQUE) return Couleur.TREFLE;
        if (c == Couleur.TREFLE && (v == 2 || v == 3)) return Couleur.COEUR;
        if (c == Couleur.TREFLE) return Couleur.PIQUE;
        if (c == Couleur.CARREAU) return Couleur.CARREAU;
        if (c == Couleur.COEUR) return Couleur.PIQUE;
        return null;
    }
}
