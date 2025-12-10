package modele.variante;

import modele.jeu.EtatJeu;
import modele.joueur.Joueur;
import java.util.*;

/**
 * Variante avec ordre de jeu aléatoire.
 */
public class VarianteOrdreAleatoire extends VarianteStandard {
    
    private final Random aleatoire = new Random();
    
    @Override public String getNom() { return "Ordre Aléatoire"; }
    @Override public String getDescription() { return "Ordre de jeu aléatoire"; }
    
    @Override
    public int determinerPremierJoueur(EtatJeu etat) {
        return aleatoire.nextInt(etat.getNombreJoueurs());
    }
    
    @Override
    public int determinerJoueurSuivant(EtatJeu etat, Joueur cible) {
        List<Joueur> restants = etat.getJoueursNAyantPasPris();
        if (restants.isEmpty()) return 0;
        Joueur choisi = restants.get(aleatoire.nextInt(restants.size()));
        return etat.getJoueurs().indexOf(choisi);
    }
}
