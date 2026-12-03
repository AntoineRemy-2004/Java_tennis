import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class window extends JFrame {

	private JPanel contentPane;

	public JButton btn_finir;
	public JLabel lbl_info;

	public CBoutonPoule[] boutons_poules = new CBoutonPoule[4];
	public CBoutonMatch[] quarts = new CBoutonMatch[4];
	public CBoutonMatch[] demis = new CBoutonMatch[2];
	public CBoutonMatch finale;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					window frame = new window();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public window() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(50, 50, 1130, 560);
		contentPane = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				g.drawString("Poules", 20, 82);
				g.drawString("Quarts", 300, 82);
				g.drawString("Demies", 580, 82);
				g.drawString("Finale", 860, 82);
				// quarts -> demie 1
				g.drawLine(540, 115, 560, 115);
				g.drawLine(540, 225, 560, 225);
				g.drawLine(560, 115, 560, 225);
				g.drawLine(560, 170, 580, 170);
				// quarts -> demie 2
				g.drawLine(540, 335, 560, 335);
				g.drawLine(540, 445, 560, 445);
				g.drawLine(560, 335, 560, 445);
				g.drawLine(560, 390, 580, 390);
				// demies -> finale
				g.drawLine(820, 170, 840, 170);
				g.drawLine(820, 390, 840, 390);
				g.drawLine(840, 170, 840, 390);
				g.drawLine(840, 280, 860, 280);
			}
		};
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		btn_finir = new JButton("Finir le tournoi (rapide)");
		btn_finir.setBounds(20, 15, 220, 30);
		contentPane.add(btn_finir);

		lbl_info = new JLabel("Lancez les poules pour commencer");
		lbl_info.setBounds(260, 20, 800, 20);
		contentPane.add(lbl_info);

		for (int i = 0; i < 4; i++) {
			boutons_poules[i] = new CBoutonPoule(this, "Poule " + (char) ('A' + i));
			boutons_poules[i].setBounds(20, 90 + 110 * i, 240, 50);
			contentPane.add(boutons_poules[i]);

			quarts[i] = new CBoutonMatch(this, 1 + (i % 2), "Quart " + (i + 1));
			quarts[i].setBounds(300, 90 + 110 * i, 240, 50);
			contentPane.add(quarts[i]);
		}

		for (int i = 0; i < 2; i++) {
			demis[i] = new CBoutonMatch(this, 1 + i, "Demie " + (i + 1));
			demis[i].setBounds(580, 145 + 220 * i, 240, 50);
			contentPane.add(demis[i]);
		}

		finale = new CBoutonMatch(this, 1, "Finale");
		finale.setBounds(860, 255, 240, 50);
		contentPane.add(finale);

		btn_finir.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btn_finir.setEnabled(false);
				new Thread() {
					public void run() {
						finir_tout();
					}
				}.start();
			}
		});
	}

	// termine tout en mode rapide (hors EDT)
	public void finir_tout() {
		for (int i = 0; i < 4; i++) {
			boutons_poules[i].finir();
		}
		for (int i = 0; i < 4; i++) {
			quarts[i].finir();
		}
		for (int i = 0; i < 2; i++) {
			demis[i].finir();
		}
		finale.finir();
	}

	// prepare un quart : 1er de la poule pa contre 2e de la poule pb
	public void preparer_quart(int q, int pa, int pb) {
		if (quarts[q].etat == -1 && boutons_poules[pa].etat == 3 && boutons_poules[pb].etat == 3) {
			quarts[q].preparer(boutons_poules[pa].poule.premier, boutons_poules[pb].poule.deuxieme);
		}
	}

	// appele a la fin de chaque poule et de chaque match : remplit l'arbre
	public synchronized void maj_tableau() {
		preparer_quart(0, 0, 1);
		preparer_quart(1, 2, 3);
		preparer_quart(2, 1, 0);
		preparer_quart(3, 3, 2);

		for (int i = 0; i < 2; i++) {
			if (demis[i].etat == -1 && quarts[2 * i].etat == 3 && quarts[2 * i + 1].etat == 3) {
				demis[i].preparer(quarts[2 * i].vainqueur, quarts[2 * i + 1].vainqueur);
			}
		}

		if (finale.etat == -1 && demis[0].etat == 3 && demis[1].etat == 3) {
			finale.preparer(demis[0].vainqueur, demis[1].vainqueur);
			info("Finale prete");
		}
		if (finale.etat == 3) {
			info("Vainqueur du tournoi : " + finale.vainqueur.name);
		}
	}

	public void info(final String texte) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				lbl_info.setText(texte);
			}
		});
	}

}


class CBoutonPoule extends JButton {

	public CPoule poule;
	public Thread suivi;
	public window fen;
	public String nom;
	// 0 : pret, 1 : lance, 2 : rapide, 3 : fini
	public volatile int etat = 0;

	public CBoutonPoule(window f, String n) {
		fen = f;
		nom = n;
		setText(nom + " : lancer");
		addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				clic();
			}
		});
	}

	// premier clic : lance, deuxieme clic : accelere le match
	public void clic() {
		if (etat == 0) {
			lancer(false);
		}
		else if (etat == 1) {
			accelerer();
		}
	}

	public void lancer(boolean rapide) {
		poule = new CPoule();
		poule.rapide = rapide;
		if (rapide) {
			etat = 2;
		}
		else {
			etat = 1;
		}
		maj_texte();
		// thread qui joue la poule puis met a jour l'arbre
		suivi = new Thread() {
			public void run() {
				poule.jouer_match_poule();
				fin_poule();
			}
		};
		suivi.start();
	}

	public void accelerer() {
		etat = 2;
		poule.accelerer();
		maj_texte();
	}

	// joue la poule en rapide
	public void finir() {
		if (etat == 0) {
			lancer(true);
		}
		else if (etat == 1) {
			accelerer();
		}
		try {
			if (suivi != null) suivi.join();
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	public void fin_poule() {
		etat = 3;
		fen.maj_tableau();
		maj_texte();
	}

	public void maj_texte() {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				if (etat == 0) {
					setText(nom + " : lancer");
					setEnabled(true);
				}
				if (etat == 1) {
					setText(nom + " : accelerer");
					setEnabled(true);
				}
				if (etat == 2) {
					setText(nom + " : en cours...");
					setEnabled(false);
				}
				if (etat == 3) {
					setText(nom + " : " + poule.premier.name + " / " + poule.deuxieme.name);
					setEnabled(false);
				}
			}
		});
	}

}


class CBoutonMatch extends JButton {

	public CEquipe e1, e2;
	public CEquipe vainqueur;
	public MonThread1 th;
	public Thread suivi;
	public window fen;
	public int pos_fen;
	// -1 : pas pret, 0 : pret, 1 : lance, 2 : rapide, 3 : fini
	public volatile int etat = -1;

	public CBoutonMatch(window f, int pos, String texte) {
		fen = f;
		pos_fen = pos;
		setText(texte);
		setEnabled(false);
		addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				clic();
			}
		});
	}

	// definit les 2 equipes et rend le bouton cliquable
	public void preparer(CEquipe a, CEquipe b) {
		e1 = a;
		e2 = b;
		etat = 0;
		maj_texte();
	}

	// premier clic : lance, deuxieme clic : rapide
	public void clic() {
		if (etat == 0) {
			lancer(false);
		}
		else if (etat == 1) {
			accelerer();
		}
	}

	public void lancer(boolean rapide) {
		th = new MonThread1(e1, e2, 2, pos_fen);
		th.rapide = rapide;
		if (rapide) {
			etat = 2;
		}
		else {
			etat = 1;
		}
		maj_texte();
		th.start();
		// thread qui attend la fin du match puis met a jour le bouton
		suivi = new Thread() {
			public void run() {
				try {
					th.join();
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				}
				fin_match();
			}
		};
		suivi.start();
	}

	public void accelerer() {
		etat = 2;
		th.accelerer();
		maj_texte();
	}

	// joue le match en rapide (a appeler hors EDT) et attend la fin
	public void finir() {
		if (etat == 0) {
			lancer(true);
		}
		else if (etat == 1) {
			accelerer();
		}
		try {
			if (suivi != null) suivi.join();
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	public void fin_match() {
		vainqueur = th.gagnant();
		etat = 3;
		fen.maj_tableau();
		maj_texte();
	}

	public void maj_texte() {
		SwingUtilities.invokeLater(new Runnable() { 
			public void run() {
				if (etat == 0) {
					setText(e1.name + " VS " + e2.name + " : lancer");
					setEnabled(true);
				}
				if (etat == 1) {
					setText(e1.name + " VS " + e2.name + " : accelerer");
					setEnabled(true);
				}
				if (etat == 2) {
					setText(e1.name + " VS " + e2.name + " : en cours...");
					setEnabled(false);
				}
				if (etat == 3) {
					setText(e1.name + " " + th.score() + " " + e2.name);
					setEnabled(false);
				}
			}
		});
	}

}