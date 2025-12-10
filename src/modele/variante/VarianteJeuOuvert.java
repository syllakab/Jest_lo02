package modele.variante;

import modele.carte.Carte;
import modele.jeu.EtatJeu;
import modele.joueur.Joueur;

/**
 * Variante où toutes les cartes sont visibles.
 */
public class VarianteJeuOuvert extends VarianteStandard {
    
    @Override public String getNom() { return "Jeu Ouvert"; }
    @Override public String getDescription() { return "Toutes les cartes sont visibles"; }
    
    @Override
    public void auDebutManche(EtatJeu etat) {
        for (Joueur j : etat.getJoueurs()) {
            Carte cachee = j.getOffre().getCarteFaceCachee();
            if (cachee != null) cachee.setFaceVisible(true);
        }
    }
}
