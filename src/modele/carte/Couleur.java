package modele.carte;

/**
 * Couleurs des cartes du jeu Jest.
 */
public enum Couleur {
    PIQUE("♠", "Pique", 1, true),
    TREFLE("♣", "Trèfle", 2, true),
    CARREAU("♦", "Carreau", 3, false),
    COEUR("♥", "Coeur", 4, false);
    
    private final String symbole;
    private final String nom;
    private final int rang;
    private final boolean positive;
    
    Couleur(String symbole, String nom, int rang, boolean positive) {
        this.symbole = symbole;
        this.nom = nom;
        this.rang = rang;
        this.positive = positive;
    }
    
    public String getSymbole() { return symbole; }
    public String getNom() { return nom; }
    public int getRang() { return rang; }
    public boolean estPositive() { return positive; }
    public boolean estPlusFortQue(Couleur autre) { return this.rang < autre.rang; }
    @Override public String toString() { return symbole; }
}
