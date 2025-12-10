package modele.jeu;

import modele.carte.*;
import modele.joueur.Joueur;
import java.io.Serializable;
import java.util.*;

/**
 * État complet d'une partie de Jest (sérialisable pour sauvegarde).
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class EtatJeu implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private List<Joueur> joueurs;
    private transient Pioche pioche;
    private List<Carte> trophees;
    private int mancheActuelle;
    private int indexJoueurActuel;
    private PhaseJeu phaseActuelle;
    private boolean partieTerminee;
    private boolean extensionsActivees;
    private String nomVariante;
    private HistoriquePartie historique;
    
    public EtatJeu() {
        this.joueurs = new ArrayList<>();
        this.trophees = new ArrayList<>();
        this.mancheActuelle = 0;
        this.indexJoueurActuel = 0;
        this.phaseActuelle = PhaseJeu.CONFIGURATION;
        this.partieTerminee = false;
        this.extensionsActivees = false;
        this.nomVariante = "Standard";
        this.historique = new HistoriquePartie();
    }
    
    // === HISTORIQUE ===
    
    public HistoriquePartie getHistorique() { return historique; }
    
    public void ajouterEtape(String message) {
        if (historique == null) historique = new HistoriquePartie();
        historique.ajouter(message);
    }
    
    // === JOUEURS ===
    
    public List<Joueur> getJoueurs() { return new ArrayList<>(joueurs); }
    public void setJoueurs(List<Joueur> j) { this.joueurs = new ArrayList<>(j); }
    public void ajouterJoueur(Joueur j) { joueurs.add(j); }
    public int getNombreJoueurs() { return joueurs.size(); }
    
    public Joueur getJoueurActuel() {
        if (joueurs.isEmpty() || indexJoueurActuel < 0 || indexJoueurActuel >= joueurs.size()) {
            return null;
        }
        return joueurs.get(indexJoueurActuel);
    }
    
    // === PIOCHE ET TROPHÉES ===
    
    public Pioche getPioche() { return pioche; }
    public void setPioche(Pioche p) { this.pioche = p; }
    public List<Carte> getTrophees() { return new ArrayList<>(trophees); }
    public void setTrophees(List<Carte> t) { this.trophees = new ArrayList<>(t); }
    
    // === MANCHE ET PHASE ===
    
    public int getMancheActuelle() { return mancheActuelle; }
    public void setMancheActuelle(int m) { this.mancheActuelle = m; }
    public void mancheSuivante() { mancheActuelle++; }
    
    public int getIndexJoueurActuel() { return indexJoueurActuel; }
    public void setIndexJoueurActuel(int i) { this.indexJoueurActuel = i; }
    
    public PhaseJeu getPhaseActuelle() { return phaseActuelle; }
    public void setPhaseActuelle(PhaseJeu p) { this.phaseActuelle = p; }
    
    // === FIN DE PARTIE ===
    
    public boolean estPartieTerminee() { return partieTerminee; }
    public void terminerPartie() {
        this.partieTerminee = true;
        this.phaseActuelle = PhaseJeu.PARTIE_TERMINEE;
    }
    
    // === OPTIONS ===
    
    public boolean getExtensionsActivees() { return extensionsActivees; }
    public void setExtensionsActivees(boolean v) { this.extensionsActivees = v; }
    public String getNomVariante() { return nomVariante; }
    public void setNomVariante(String n) { this.nomVariante = n; }
    
    // === UTILITAIRES ===
    
    public List<Joueur> getJoueursAvecOffresCompletes() {
        List<Joueur> result = new ArrayList<>();
        for (Joueur j : joueurs) {
            if (j.getOffre().estComplete()) result.add(j);
        }
        return result;
    }
    
    public List<Joueur> getJoueursNAyantPasPris() {
        List<Joueur> result = new ArrayList<>();
        for (Joueur j : joueurs) {
            if (!j.aPrisCarte()) result.add(j);
        }
        return result;
    }
    
    public void reinitialiserStatutTousJoueurs() {
        for (Joueur j : joueurs) j.reinitialiserStatutTour();
    }
}
