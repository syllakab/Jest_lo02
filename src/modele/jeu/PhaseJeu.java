package modele.jeu;

/**
 * Phases du jeu Jest.
 */
public enum PhaseJeu {
    CONFIGURATION("Configuration"),
    DISTRIBUTION("Distribution"),
    CREATION_OFFRES("Création des offres"),
    PRISE_CARTES("Prise des cartes"),
    FIN_MANCHE("Fin de manche"),
    ATTRIBUTION_TROPHEES("Attribution des trophées"),
    CALCUL_SCORES("Calcul des scores"),
    PARTIE_TERMINEE("Partie terminée");
    
    private final String description;
    
    PhaseJeu(String description) { this.description = description; }
    public String getDescription() { return description; }
    @Override public String toString() { return description; }
}
