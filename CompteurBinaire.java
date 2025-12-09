import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;

public class CompteurBinaire extends JPanel {
    // Les propriétés du compteur
    private int nbLeds;           // nombre de LEDs (entre 4 et 16)
    private int valeur;           // valeur actuelle (en binaire)
    private int delai;            // temps entre chaque changement (ms)
    private boolean timerActif;   // si le timer est en marche

    // Pour gérer le temps
    private Timer timer;

    // Pour stocker les LEDs
    private ArrayList<Led> listeLeds;

    // Pour notifier les changements
    private PropertyChangeSupport support;

    // Constructeur
    public CompteurBinaire() {
        // Valeurs par défaut
        this.nbLeds = 8;
        this.valeur = 0;
        this.delai = 500;
        this.timerActif = false;

        // Initialiser le support des notifications
        this.support = new PropertyChangeSupport(this);

        // Initialiser la liste des LEDs
        this.listeLeds = new ArrayList<>();

        // Créer le timer (ne pas le démarrer tout de suite)
        this.timer = new Timer(delai, e -> {
            // Quand le timer se déclenche, on avance le compteur
            avancer();
        });

        // Disposition des LEDs
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

        // Créer les LEDs
        creerLeds();
    }

    // Crée ou recrée les LEDs
    private void creerLeds() {
        // Enlever les anciens LEDs s'il y en a
        this.removeAll();
        listeLeds.clear();

        // Créer chaque LED
        for (int i = nbLeds - 1; i >= 0; i--) {
            Led led = new Led();
            led.setColor(Color.RED);
            led.setPreferredSize(new Dimension(40, 40));
            listeLeds.add(led);
            this.add(led);
        }

        // Mettre à jour l'affichage
        mettreAJourAffichage();

        // Redessiner
        this.revalidate();
        this.repaint();
    }

    // Met à jour les LEDs selon la valeur actuelle
    private void mettreAJourAffichage() {
        // Pour chaque LED
        for (int i = 0; i < nbLeds; i++) {
            // Calculer quel bit regarder
            // Le bit 0 est à droite (poids faible)
            // Le bit (nbLeds-1) est à gauche (poids fort)
            int bitPosition = nbLeds - 1 - i;

            // Extraire le bit à cette position
            boolean bitAllume = ((valeur >> bitPosition) & 1) == 1;

            // Mettre à jour le LED
            listeLeds.get(i).setOn(bitAllume);
        }
    }

    // Avance le compteur de 1
    private void avancer() {
        // Sauvegarder l'ancienne valeur
        int ancienneValeur = valeur;

        // Augmenter la valeur
        valeur++;

        // Si on dépasse le maximum possible avec nbLeds bits, revenir à 0
        int max = (int) Math.pow(2, nbLeds);
        if (valeur >= max) {
            valeur = 0;
        }

        // Notifier le changement
        support.firePropertyChange("valeur", ancienneValeur, valeur);

        // Mettre à jour l'affichage
        mettreAJourAffichage();
    }

    // --- GETTERS et SETTERS ---

    // Pour nbLeds
    public int getNbLeds() {
        return nbLeds;
    }

    public void setNbLeds(int nouveauNbLeds) {
        // Vérifier que c'est entre 4 et 16
        if (nouveauNbLeds < 4 || nouveauNbLeds > 16) {
            throw new IllegalArgumentException("Il faut entre 4 et 16 LEDs !");
        }

        int ancienNbLeds = this.nbLeds;
        this.nbLeds = nouveauNbLeds;

        // Notifier le changement
        support.firePropertyChange("nbLeds", ancienNbLeds, nouveauNbLeds);

        // Recréer les LEDs avec le nouveau nombre
        creerLeds();
    }

    // Pour valeur (read-only = pas de setter)
    public int getValeur() {
        return valeur;
    }

    // Pour delai
    public int getDelai() {
        return delai;
    }

    public void setDelai(int nouveauDelai) {
        // Vérifier que c'est entre 100 et 10000 ms
        if (nouveauDelai < 100 || nouveauDelai > 10000) {
            throw new IllegalArgumentException("Le délai doit être entre 100 et 10000 ms");
        }

        int ancienDelai = this.delai;
        this.delai = nouveauDelai;

        // Notifier le changement
        support.firePropertyChange("delai", ancienDelai, nouveauDelai);

        // Mettre à jour le timer
        if (timer != null) {
            timer.setDelay(nouveauDelai);
        }
    }

    // Pour timerActif (read-only = pas de setter)
    public boolean isTimerActif() {
        return timerActif;
    }

    // --- MÉTHODES PUBLIQUES ---

    // Remet le compteur à 0 et arrête le timer
    public void reset() {
        // Sauvegarder anciennes valeurs
        int ancienneValeur = valeur;
        boolean ancienTimerActif = timerActif;

        // Réinitialiser
        valeur = 0;

        // Arrêter le timer
        if (timer != null) {
            timer.stop();
        }
        timerActif = false;

        // Notifier les changements
        support.firePropertyChange("valeur", ancienneValeur, valeur);
        support.firePropertyChange("timerActif", ancienTimerActif, timerActif);

        // Mettre à jour l'affichage
        mettreAJourAffichage();
    }

    // Démarre le compteur
    public void start() {
        // Si déjà en marche, ne rien faire
        if (timerActif) {
            return;
        }

        boolean ancienTimerActif = timerActif;
        timerActif = true;

        // Démarrer le timer
        if (timer != null) {
            timer.start();
        }

        // Notifier le changement
        support.firePropertyChange("timerActif", ancienTimerActif, timerActif);
    }

    // Arrête le compteur
    public void stop() {
        // Si déjà arrêté, ne rien faire
        if (!timerActif) {
            return;
        }

        boolean ancienTimerActif = timerActif;
        timerActif = false;

        // Arrêter le timer
        if (timer != null) {
            timer.stop();
        }

        // Notifier le changement
        support.firePropertyChange("timerActif", ancienTimerActif, timerActif);
    }

    // --- POUR LES ÉCOUTEURS ---

    // Pour ajouter un écouteur
    public void ajouterEcouteur(PropertyChangeListener ecouteur) {
        support.addPropertyChangeListener(ecouteur);
    }

    // Pour enlever un écouteur
    public void enleverEcouteur(PropertyChangeListener ecouteur) {
        support.removePropertyChangeListener(ecouteur);
    }
}