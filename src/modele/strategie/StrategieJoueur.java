package modele.strategie;

import modele.carte.Carte;
import modele.jeu.EtatJeu;
import modele.joueur.Joueur;
import java.util.List;

/**
 * Interface Strategy pour les joueurs virtuels.
 */
public interface StrategieJoueur {
    Carte choisirCarteFaceCachee(List<Carte> main, EtatJeu etat);
    Joueur choisirOffreAPrendre(Joueur joueurActuel, List<Joueur> offresDisponibles, EtatJeu etat);
    boolean choisirCarteFaceVisible(List<Carte> offre, Joueur proprietaire, EtatJeu etat);
    String getNom();
}
