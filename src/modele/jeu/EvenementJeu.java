package modele.jeu;

import modele.joueur.Joueur;

/**
 * Événement du jeu pour le pattern Observer.
 * Contient aussi l'énumération des types d'événements.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class EvenementJeu {
    
    /** Types d'événements possibles */
    public enum Type {
        PARTIE_DEMARREE, MANCHE_DEMARREE, CARTES_DISTRIBUEES,
        OFFRE_CREEE, PHASE_PRISE_DEMARREE, CARTE_PRISE, TOUR_CHANGE,
        MANCHE_TERMINEE, TROPHEES_ATTRIBUES, SCORES_CALCULES,
        PARTIE_TERMINEE, PARTIE_SAUVEGARDEE, PARTIE_CHARGEE, INFO, ERREUR
    }
    
    private final Type type;
    private final Joueur joueur;
    private final String message;
    
    public EvenementJeu(Type type, Joueur joueur, String message) {
        this.type = type;
        this.joueur = joueur;
        this.message = message;
    }
    
    public Type getType() { return type; }
    public Joueur getJoueur() { return joueur; }
    public String getMessage() { return message; }
}
