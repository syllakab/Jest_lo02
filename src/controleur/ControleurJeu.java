package controleur;

import modele.carte.Carte;
import modele.jeu.*;
import modele.joueur.Joueur;
import modele.variante.VarianteJeu;
import java.io.IOException;
import java.util.List;

/**
 * Contrôleur MVC pour le jeu Jest.
 */
public class ControleurJeu {
    
    private final MoteurJeu moteur;
    
    public ControleurJeu() {
        this.moteur = new MoteurJeu();
    }
    
    public void ajouterObservateur(ObservateurJeu obs) { moteur.ajouterObservateur(obs); }
    public void setVariante(VarianteJeu variante) { moteur.setVariante(variante); }
    public void initialiserPartie(List<Joueur> joueurs, boolean extensions) { moteur.initialiser(joueurs, extensions); }
    public void demarrerPartie() { moteur.demarrer(); }
    
    public void creerOffreHumain(Joueur joueur, int indexCarte) {
        List<Carte> main = joueur.getMain();
        if (indexCarte >= 0 && indexCarte < main.size()) {
            moteur.creerOffre(joueur, main.get(indexCarte));
        }
    }
    
    public void prendreCarte(Joueur preneur, Joueur cible, boolean prendreFaceVisible) {
        moteur.prendreCarte(preneur, cible, prendreFaceVisible);
    }
    
    public EtatJeu getEtat() { return moteur.getEtat(); }
    public MoteurJeu getMoteur() { return moteur; }
    
    public void sauvegarderPartie(String nomFichier) throws IOException { moteur.sauvegarderPartie(nomFichier); }
    public void chargerPartie(String nomFichier) throws IOException, ClassNotFoundException { moteur.chargerPartie(nomFichier); }
}
