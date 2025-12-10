package vue;

import controleur.ControleurJeu;
import modele.carte.Carte;
import modele.jeu.*;
import modele.joueur.Joueur;
import modele.strategie.*;
import modele.variante.*;
import java.util.*;

/**
 * Vue console pour le jeu Jest.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class VueConsole implements ObservateurJeu {
    
    private final Scanner scanner;
    private ControleurJeu controleur;
    private boolean enCours;
    
    public VueConsole() {
        this.scanner = new Scanner(System.in);
        this.enCours = false;
    }
    
    public void demarrer() {
        enCours = true;
        afficherBienvenue();
        
        while (enCours) {
            afficherMenu();
            int choix = lireEntier("Votre choix : ", 1, 5);
            
            switch (choix) {
                case 1: nouvellePartie(); break;
                case 2: chargerPartie(); break;
                case 3: afficherRegles(); break;
                case 4: afficherAideSauvegarde(); break;
                case 5: enCours = false; System.out.println("Au revoir !"); break;
            }
        }
    }
    
    private void afficherBienvenue() {
        System.out.println("\n╔═══════════════════════════════════════╗");
        System.out.println("║           BIENVENUE DANS JEST         ║");
        System.out.println("║         ♠  ♣  ♦  ♥  JOKER             ║");
        System.out.println("╚═══════════════════════════════════════╝\n");
    }
    
    private void afficherMenu() {
        System.out.println("\n=== MENU PRINCIPAL ===");
        System.out.println("1. Nouvelle partie");
        System.out.println("2. Charger une partie");
        System.out.println("3. Règles du jeu");
        System.out.println("4. Comment sauvegarder");
        System.out.println("5. Quitter");
    }
    
    private void afficherAideSauvegarde() {
        System.out.println("\n=== SAUVEGARDE ===");
        System.out.println("Pendant la partie, tapez 'S' quand c'est votre tour.");
        System.out.println("La partie sera sauvegardée dans 'sauvegarde.jest'.");
    }
    
    private void nouvellePartie() {
        System.out.println("\n=== CONFIGURATION ===");
        
        int nbJoueurs = lireEntier("Nombre de joueurs (3-4) : ", 3, 4);
        int nbHumains = lireEntier("Nombre de joueurs humains (0-" + nbJoueurs + ") : ", 0, nbJoueurs);
        
        List<Joueur> joueurs = new ArrayList<>();
        
        for (int i = 0; i < nbHumains; i++) {
            System.out.print("Nom du joueur " + (i + 1) + " : ");
            String nom = scanner.nextLine().trim();
            if (nom.isEmpty()) nom = "Joueur" + (i + 1);
            joueurs.add(new Joueur(nom));
        }
        
        for (int i = nbHumains; i < nbJoueurs; i++) {
            String nom = "Bot" + (i - nbHumains + 1);
            System.out.println("\nStratégie pour " + nom + " :");
            System.out.println("1. Simple");
            System.out.println("2. Agressive");
            int choix = lireEntier("Choix : ", 1, 2);
            StrategieJoueur strategie = (choix == 2) ? new StrategieAgressive() : new StrategieSimple();
            joueurs.add(new Joueur(nom, strategie));
        }
        
        System.out.println("\nVariante :");
        System.out.println("1. Standard");
        System.out.println("2. Ordre Aléatoire");
        System.out.println("3. Jeu Ouvert");
        int choixVariante = lireEntier("Choix : ", 1, 3);
        
        VarianteJeu variante;
        switch (choixVariante) {
            case 2: variante = new VarianteOrdreAleatoire(); break;
            case 3: variante = new VarianteJeuOuvert(); break;
            default: variante = new VarianteStandard(); break;
        }
        
        System.out.println("\nActiver les extensions ?");
        System.out.println("1. Non");
        System.out.println("2. Oui");
        boolean extensions = lireEntier("Choix : ", 1, 2) == 2;
        
        controleur = new ControleurJeu();
        controleur.ajouterObservateur(this);
        controleur.setVariante(variante);
        controleur.initialiserPartie(joueurs, extensions);
        controleur.demarrerPartie();
        
        boucleJeu();
    }
    
    private void boucleJeu() {
        while (!controleur.getEtat().estPartieTerminee()) {
            EtatJeu etat = controleur.getEtat();
            
            switch (etat.getPhaseActuelle()) {
                case CREATION_OFFRES: gererPhaseOffres(); break;
                case PRISE_CARTES: gererPhasePrise(); break;
                default: break;
            }
            pause(300);
        }
        
        System.out.println("\n1. Nouvelle partie");
        System.out.println("2. Retour au menu");
        if (lireEntier("Choix : ", 1, 2) == 1) {
            nouvellePartie();
        }
    }
    
    private void gererPhaseOffres() {
        for (Joueur j : controleur.getEtat().getJoueurs()) {
            if (!j.getOffre().estComplete() && j.getMain().size() == 2) {
                if (j.estVirtuel()) {
                    Carte cachee = j.getStrategie().choisirCarteFaceCachee(j.getMain(), controleur.getEtat());
                    controleur.getMoteur().creerOffre(j, cachee);
                } else {
                    gererOffreHumain(j);
                }
            }
        }
    }
    
    private void gererOffreHumain(Joueur joueur) {
        List<Carte> main = joueur.getMain();
        
        System.out.println("\n" + joueur.getNom() + ", votre main :");
        for (int i = 0; i < main.size(); i++) {
            System.out.println((i + 1) + ". " + main.get(i).getAffichage());
        }
        System.out.println("(Tapez 'S' pour sauvegarder)");
        
        String entree = lireEntreeOuSauvegarde("Carte à mettre FACE CACHÉE (1-2) : ");
        if (entree == null) {
            gererOffreHumain(joueur);
            return;
        }
        
        int choix = Integer.parseInt(entree);
        if (choix >= 1 && choix <= 2) {
            controleur.creerOffreHumain(joueur, choix - 1);
        }
    }
    
    private void gererPhasePrise() {
        EtatJeu etat = controleur.getEtat();
        
        while (etat.getPhaseActuelle() == PhaseJeu.PRISE_CARTES) {
            Joueur actuel = etat.getJoueurActuel();
            if (actuel == null || actuel.aPrisCarte()) break;
            
            if (actuel.estVirtuel()) {
                fairePriseIA(actuel);
            } else {
                gererPriseHumain(actuel);
            }
            
            etat = controleur.getEtat();
            pause(300);
        }
    }
    
    private void fairePriseIA(Joueur joueur) {
        EtatJeu etat = controleur.getEtat();
        StrategieJoueur strategie = joueur.getStrategie();
        
        List<Joueur> disponibles = etat.getJoueursAvecOffresCompletes();
        if (disponibles.isEmpty()) return;
        
        Joueur cible = strategie.choisirOffreAPrendre(joueur, disponibles, etat);
        if (cible == null) cible = disponibles.get(0);
        
        boolean prendreFaceVisible = strategie.choisirCarteFaceVisible(
            cible.getOffre().getCartes(), cible, etat);
        
        controleur.prendreCarte(joueur, cible, prendreFaceVisible);
    }
    
    private void gererPriseHumain(Joueur joueur) {
        EtatJeu etat = controleur.getEtat();
        List<Joueur> disponibles = etat.getJoueursAvecOffresCompletes();
        
        List<Joueur> valides = new ArrayList<>();
        for (Joueur j : disponibles) {
            if (!j.equals(joueur) || disponibles.size() == 1) valides.add(j);
        }
        if (valides.isEmpty()) return;
        
        System.out.println("\n" + joueur.getNom() + ", c'est votre tour !");
        System.out.println("Offres disponibles :");
        for (int i = 0; i < valides.size(); i++) {
            Joueur j = valides.get(i);
            System.out.println((i + 1) + ". " + j.getNom() + " : " + j.getOffre());
        }
        System.out.println("(Tapez 'S' pour sauvegarder)");
        
        String entree = lireEntreeOuSauvegarde("De quelle offre prendre (1-" + valides.size() + ") : ");
        if (entree == null) {
            gererPriseHumain(joueur);
            return;
        }
        
        int choixOffre = Integer.parseInt(entree);
        if (choixOffre < 1 || choixOffre > valides.size()) {
            gererPriseHumain(joueur);
            return;
        }
        
        Joueur cible = valides.get(choixOffre - 1);
        
        System.out.println("1. Carte face visible (" + cible.getOffre().getCarteFaceVisible().getAffichage() + ")");
        System.out.println("2. Carte face cachée (???)");
        
        int choixCarte = lireEntier("Quelle carte (1-2) : ", 1, 2);
        controleur.prendreCarte(joueur, cible, choixCarte == 1);
    }
    
    private String lireEntreeOuSauvegarde(String invite) {
        System.out.print(invite);
        String entree = scanner.nextLine().trim().toUpperCase();
        
        if (entree.equals("S")) {
            try {
                controleur.sauvegarderPartie("sauvegarde.jest");
                System.out.println("✓ Partie sauvegardée");
            } catch (Exception e) {
                System.out.println("✗ Erreur : " + e.getMessage());
            }
            return null;
        }
        
        try {
            Integer.parseInt(entree);
            return entree;
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private void chargerPartie() {
        System.out.print("Nom du fichier (défaut: sauvegarde.jest) : ");
        String nom = scanner.nextLine().trim();
        if (nom.isEmpty()) nom = "sauvegarde.jest";
        
        try {
            controleur = new ControleurJeu();
            controleur.ajouterObservateur(this);
            controleur.chargerPartie(nom);
            
            // Afficher l'historique des étapes
            afficherHistorique();
            
            System.out.println("\nAppuyez sur Entrée pour reprendre...");
            scanner.nextLine();
            
            afficherEtatActuel();
            boucleJeu();
            
        } catch (Exception e) {
            System.out.println("✗ Erreur : " + e.getMessage());
        }
    }
    
    private void afficherHistorique() {
        HistoriquePartie historique = controleur.getMoteur().getHistorique();
        
        if (historique == null || historique.taille() == 0) {
            System.out.println("\nAucun historique.");
            return;
        }
        
        System.out.println("\n══════════════════════════════════════");
        System.out.println("         ÉTAPES DE LA PARTIE");
        System.out.println("══════════════════════════════════════\n");
        
        for (String etape : historique.getEtapes()) {
            System.out.println("  " + etape);
        }
        
        System.out.println("\n══════════════════════════════════════");
    }
    
    private void afficherEtatActuel() {
        EtatJeu etat = controleur.getEtat();
        
        System.out.println("\n=== ÉTAT ACTUEL ===");
        System.out.println("Manche : " + etat.getMancheActuelle());
        System.out.println("Phase : " + etat.getPhaseActuelle().getDescription());
        
        System.out.println("\nJests :");
        for (Joueur j : etat.getJoueurs()) {
            StringBuilder jest = new StringBuilder("  " + j.getNom() + " : ");
            if (j.getJest().isEmpty()) {
                jest.append("(vide)");
            } else {
                for (Carte c : j.getJest()) jest.append(c.getAffichage()).append(" ");
            }
            System.out.println(jest);
        }
        
        Joueur actuel = etat.getJoueurActuel();
        if (actuel != null && !etat.estPartieTerminee()) {
            System.out.println("\nTour de : " + actuel.getNom());
        }
    }
    
    private void afficherRegles() {
        System.out.println("\n=== RÈGLES DE JEST ===");
        System.out.println("OBJECTIF : Avoir le meilleur Jest");
        System.out.println("\nVALEURS :");
        System.out.println("  ♠ Pique / ♣ Trèfle : positif");
        System.out.println("  ♦ Carreau : négatif");
        System.out.println("  ♥ Coeur : dépend du Joker");
        System.out.println("  Joker sans Coeur : +4");
        System.out.println("  As seul : vaut 5");
        System.out.println("  Paire noire : +2");
        System.out.println("\nAppuyez sur Entrée...");
        scanner.nextLine();
    }
    
    private int lireEntier(String invite, int min, int max) {
        while (true) {
            System.out.print(invite);
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) {}
            System.out.println("Entrez un nombre entre " + min + " et " + max);
        }
    }
    
    private void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    
    @Override
    public void surEvenementJeu(EvenementJeu evt) {
        switch (evt.getType()) {
            case PARTIE_DEMARREE:
            case MANCHE_DEMARREE:
            case MANCHE_TERMINEE:
            case PARTIE_TERMINEE:
            case SCORES_CALCULES:
                System.out.println("\n" + evt.getMessage());
                break;
            default:
                System.out.println(evt.getMessage());
                break;
        }
    }
    
        public static void main(String[] args) {
        // Créer la vue console
        VueConsole vue = new VueConsole();
        
        // Démarrer l'interface utilisateur
        vue.demarrer();
    }
}
