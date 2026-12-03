import javax.swing.*;
import java.awt.*;

class CFenetre extends JFrame
{
	// images (dossier src/image du projet)
	Image fond    = new ImageIcon(CFenetre.class.getResource("/image/tennis.jpg")).getImage();
	Image balle   = new ImageIcon(CFenetre.class.getResource("/image/balle.png")).getImage();
	Image joueur1 = new ImageIcon(CFenetre.class.getResource("/image/tennisman.png")).getImage();
	Image joueur2 = new ImageIcon(CFenetre.class.getResource("/image/tennisman1.png")).getImage();

	// nouvelles images
	Image service    = new ImageIcon(CFenetre.class.getResource("/image/service.png")).getImage();
	Image j1_bon     = new ImageIcon(CFenetre.class.getResource("/image/ten_bon.png")).getImage();
	Image j1_bad     = new ImageIcon(CFenetre.class.getResource("/image/ten_bad.png")).getImage();
	Image j2_bon     = new ImageIcon(CFenetre.class.getResource("/image/ten1_bon.png")).getImage();
	Image j2_bad     = new ImageIcon(CFenetre.class.getResource("/image/ten1_bad.png")).getImage();

	// textes affiches en bas
	String nom_match = "";
	String score = "0 - 0";

	// position de la balle
	int balle_x = 190;
	int balle_y = 180;

	// points de depart/arrivee de la balle (a cote de chaque joueur)
	int x_balle_1 = 190;
	int x_balle_2 = 410;

	// vitesse : nombre de pas et pause (ms) entre 2 pas
	int nb_pas = 20;
	int pause = 5;

	// etat des joueurs : 0 = normal, 1 = a gagne le point, 2 = a perdu le point
	int etat_j1 = 0;
	int etat_j2 = 0;

	// joueur qui sert : 0 = personne, 1 ou 2
	int serveur = 0;

	// duree d'affichage des images de fin d'echange (ms)
	int pause_fin_echange = 200;

	JPanel panneau;

	CFenetre()
	{
		panneau = new JPanel()
		{
			public void paintComponent(Graphics g)
			{
				g.drawImage(fond, 0, 0, 600, 350, null);

				// joueur 1 : image selon l'etat
				Image img1 = joueur1;
				if (etat_j1 == 1) img1 = j1_bon;
				if (etat_j1 == 2) img1 = j1_bad;
				g.drawImage(img1, 10, 45, 150, 150, null);

				// joueur 2 : image selon l'etat
				Image img2 = joueur2;
				if (etat_j2 == 1) img2 = j2_bon;
				if (etat_j2 == 2) img2 = j2_bad;
				g.drawImage(img2, 395, 41, 200, 200, null);

				// image "service" a cote du joueur qui sert
				if (serveur == 1)
					g.drawImage(service, 165, 60, 50, 50, null);
				else if (serveur == 2)
					g.drawImage(service, 345, 60, 50, 50, null);

				g.drawImage(balle, balle_x - 10, balle_y - 10, 20, 20, null);

				// bandeau du bas
				g.setColor(Color.BLACK);
				g.fillRect(0, 350, 600, 50);
				g.setColor(Color.WHITE);
				g.setFont(new Font("Arial", Font.BOLD, 14));
				g.drawString(nom_match, 10, 372);
				g.drawString(score, 10, 392);
			}
		};
		panneau.setPreferredSize(new Dimension(600, 400));

		add(panneau);
		pack();
		setResizable(false);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setVisible(true);
	}

	// affiche l'image "service" du cote du joueur qui sert (1 ou 2)
	public void debut_service(int joueur)
	{
		serveur = joueur;
	}

	// joueur = 1 ou 2 : celui qui frappe, la balle va vers l'autre
	public void renvoi_balle(int joueur)
	{
		int x_depart   = (joueur == 1) ? x_balle_1 : x_balle_2;
		int x_arrivee  = (joueur == 1) ? x_balle_2 : x_balle_1;
		int y_depart   = balle_y;
		int y_arrivee  = 100 + (int)(Math.random() * 50);

		for (int i = 0; i <= nb_pas; i++)
		{
			balle_x = x_depart + (x_arrivee - x_depart) * i / nb_pas;
			balle_y = y_depart + (y_arrivee - y_depart) * i / nb_pas;
			panneau.repaint();
			try
			{
				Thread.sleep(pause);
			}
			catch (InterruptedException e)
			{
			}
		}
	}

	// fin d'echange : gagnant = 1 ou 2
	// le gagnant prend l'image "bon", le perdant l'image "bad"
	public void fin_echange(int gagnant)
	{
		etat_j1 = (gagnant == 1) ? 1 : 2;
		etat_j2 = (gagnant == 2) ? 1 : 2;
		panneau.repaint();

		try
		{
			Thread.sleep(pause_fin_echange);
		}
		catch (InterruptedException e)
		{
		}

		// retour aux images normales
		etat_j1 = 0;
		etat_j2 = 0;
		panneau.repaint();
	}

	public void change_score(int set1, int set2)
	{
		score = set1 + " - " + set2;
		panneau.repaint();
	}

	public void change_score(String texte)
	{
		score = texte;
		panneau.repaint();
	}

	public void change_nom_match(String texte)
	{
		nom_match = texte;
		panneau.repaint();
	}

	public void fermer()
	{
		dispose();
	}
	
	// quart : 1 = haut gauche, 2 = haut droite, 3 = bas gauche, 4 = bas droite
	public void positionner(int quart)
	{
		Rectangle zone = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();

		int demi_l = zone.width / 2;
		int demi_h = zone.height / 2;
		int x = zone.x + ((quart == 2 || quart == 4) ? demi_l : 0);
		int y = zone.y + ((quart == 3 || quart == 4) ? demi_h : 0);
		x += (demi_l - getWidth()) / 2;
		y += (demi_h - getHeight()) / 2;

		setLocation(x, y);
	}
	
}