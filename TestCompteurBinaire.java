import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class TestCompteurBinaire extends JFrame {

    // Le compteur qu'on va tester
    private CompteurBinaire compteur;

    // Les boutons
    private JButton btnReset;
    private JButton btnStart;
    private JButton btnStop;

    // Les curseurs (sliders)
    private JSlider sliderLeds;
    private JSlider sliderDelai;

    // Les labels pour afficher les valeurs
    private JLabel lblNbLeds;
    private JLabel lblDelai;
    private JLabel lblValeur;
    private JLabel lblTimer;

    public TestCompteurBinaire() {
        // Configuration de la fenêtre
        super("Test du Compteur Binaire");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Créer le compteur
        compteur = new CompteurBinaire();

        // Créer l'interface
        creerInterface();

        // Configurer les écouteurs
        configurerEcouteurs();

        // Afficher la fenêtre
        this.pack();
        this.setLocationRelativeTo(null); // Centre la fenêtre
        this.setVisible(true);
    }

    private void creerInterface() {
        // Utiliser un BorderLayout pour la fenêtre principale
        this.setLayout(new BorderLayout(10, 10));

        // Ajouter une marge autour
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // === PARTIE HAUTE : le compteur ===
        JPanel panelCompteur = new JPanel();
        panelCompteur.add(compteur);
        panelPrincipal.add(panelCompteur, BorderLayout.NORTH);

        // === PARTIE CENTRALE : les contrôles ===
        JPanel panelControles = new JPanel();
        panelControles.setLayout(new BoxLayout(panelControles, BoxLayout.Y_AXIS));

        // 1. Les boutons
        JPanel panelBoutons = new JPanel();
        panelBoutons.setBorder(BorderFactory.createTitledBorder("Commandes"));

        btnReset = new JButton("Reset");
        btnStart = new JButton("Start");
        btnStop = new JButton("Stop");

        // Au début, Start est actif, Stop ne l'est pas
        btnStop.setEnabled(false);

        panelBoutons.add(btnReset);
        panelBoutons.add(btnStart);
        panelBoutons.add(btnStop);

        // 2. Les curseurs
        JPanel panelCurseurs = new JPanel(new GridLayout(2, 2, 5, 5));
        panelCurseurs.setBorder(BorderFactory.createTitledBorder("Réglages"));

        // Curseur pour le nombre de LEDs
        JLabel labelLeds = new JLabel("Nombre de LEDs:");
        sliderLeds = new JSlider(4, 16, 8);
        sliderLeds.setMajorTickSpacing(4);
        sliderLeds.setMinorTickSpacing(1);
        sliderLeds.setPaintTicks(true);
        sliderLeds.setPaintLabels(true);

        // Curseur pour le délai
        JLabel labelDelai = new JLabel("Délai (ms):");
        sliderDelai = new JSlider(100, 10000, 500);
        sliderDelai.setMajorTickSpacing(2000);
        sliderDelai.setMinorTickSpacing(500);
        sliderDelai.setPaintTicks(true);
        sliderDelai.setPaintLabels(true);

        panelCurseurs.add(labelLeds);
        panelCurseurs.add(sliderLeds);
        panelCurseurs.add(labelDelai);
        panelCurseurs.add(sliderDelai);

        // 3. Affichage des propriétés
        JPanel panelInfos = new JPanel(new GridLayout(4, 2, 5, 5));
        panelInfos.setBorder(BorderFactory.createTitledBorder("Propriétés du compteur"));

        // Labels fixes
        panelInfos.add(new JLabel("nbLeds:"));
        lblNbLeds = new JLabel("8");
        panelInfos.add(lblNbLeds);

        panelInfos.add(new JLabel("delai:"));
        lblDelai = new JLabel("500 ms");
        panelInfos.add(lblDelai);

        panelInfos.add(new JLabel("valeur:"));
        lblValeur = new JLabel("0");
        panelInfos.add(lblValeur);

        panelInfos.add(new JLabel("timerActif:"));
        lblTimer = new JLabel("false");
        panelInfos.add(lblTimer);

        // Ajouter tous les panneaux au panneau de contrôles
        panelControles.add(panelBoutons);
        panelControles.add(Box.createVerticalStrut(10));
        panelControles.add(panelCurseurs);
        panelControles.add(Box.createVerticalStrut(10));
        panelControles.add(panelInfos);

        panelPrincipal.add(panelControles, BorderLayout.CENTER);

        // Ajouter le panel principal à la fenêtre
        this.add(panelPrincipal);

        // Taille minimale
        this.setMinimumSize(new Dimension(500, 400));
    }

    private void configurerEcouteurs() {
        // === BOUTONS ===

        // Bouton Reset
        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                compteur.reset();
                mettreAJourInfos();
                // Réactiver Start, désactiver Stop
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
            }
        });

        // Bouton Start
        btnStart.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                compteur.start();
                mettreAJourInfos();
                // Désactiver Start, activer Stop
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
            }
        });

        // Bouton Stop
        btnStop.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                compteur.stop();
                mettreAJourInfos();
                // Activer Start, désactiver Stop
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
            }
        });

        // === CURSEURS ===

        // Curseur nombre de LEDs
        sliderLeds.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                // Ne faire quelque chose que quand l'utilisateur a fini de déplacer
                if (!sliderLeds.getValueIsAdjusting()) {
                    try {
                        int nouvelleValeur = sliderLeds.getValue();
                        compteur.setNbLeds(nouvelleValeur);
                        mettreAJourInfos();
                    } catch (IllegalArgumentException ex) {
                        // Si erreur, remettre la valeur précédente
                        JOptionPane.showMessageDialog(
                                TestCompteurBinaire.this,
                                ex.getMessage(),
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE
                        );
                        sliderLeds.setValue(compteur.getNbLeds());
                    }
                }
            }
        });

        // Curseur délai
        sliderDelai.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                // Ne faire quelque chose que quand l'utilisateur a fini de déplacer
                if (!sliderDelai.getValueIsAdjusting()) {
                    try {
                        int nouvelleValeur = sliderDelai.getValue();
                        compteur.setDelai(nouvelleValeur);
                        mettreAJourInfos();
                    } catch (IllegalArgumentException ex) {
                        // Si erreur, remettre la valeur précédente
                        JOptionPane.showMessageDialog(
                                TestCompteurBinaire.this,
                                ex.getMessage(),
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE
                        );
                        sliderDelai.setValue(compteur.getDelai());
                    }
                }
            }
        });

        // === ÉCOUTEUR DU COMPTEUR ===

        // Écouter les changements de propriétés du compteur
        compteur.ajouterEcouteur(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                // Quand une propriété change, mettre à jour l'affichage
                mettreAJourInfos();
            }
        });
    }

    // Met à jour les labels avec les valeurs actuelles
    private void mettreAJourInfos() {
        // Utiliser SwingUtilities pour être sûr de mettre à jour dans le bon thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                lblNbLeds.setText(String.valueOf(compteur.getNbLeds()));
                lblDelai.setText(compteur.getDelai() + " ms");
                lblValeur.setText(String.valueOf(compteur.getValeur()));
                lblTimer.setText(compteur.isTimerActif() ? "true" : "false");
            }
        });
    }

    // Point d'entrée du programme
    public static void main(String[] args) {
        // Lancer l'interface dans le bon thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TestCompteurBinaire();
            }
        });
    }
}