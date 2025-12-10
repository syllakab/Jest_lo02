package modele.variante;

import modele.jeu.EtatJeu;
import modele.joueur.Joueur;
import modele.score.VisiteurScore;

/**
 * Interface pour les variantes de règles.
 */
public interface VarianteJeu {
    String getNom();
    String getDescription();
    int determinerPremierJoueur(EtatJeu etat);
    int determinerJoueurSuivant(EtatJeu etat, Joueur cible);
    void attribuerTrophees(EtatJeu etat, VisiteurScore visiteur);
    default void auDebutManche(EtatJeu etat) {}
}
