import javax.swing.JFrame;

public class CMatch {

	public CFenetre fenetre;
	
	public CEquipe equipe1;
	public CEquipe equipe2;
	public int nb_set_total;
	// pts relatif au jeu
	public int pts_equipe_1;
	public int pts_equipe_2;
	// pts au set actuel
	public int jeu_equipe_1;
	public int jeu_equipe_2;
	// nbr de sets gagner
	public int set_equipe_1;
	public int set_equipe_2;
	//
	public int gaverage1;
	public int gaverage2;
	
	public boolean fin_match = true;
	public boolean fin_set = true;
	public boolean fin_jeu = true;
	public boolean fin_echange = true;
	public int tour;
	public int cote_service;
	public int victoire;
	public volatile boolean rapide = false;
	
	
	
	public CMatch(CEquipe e1, CEquipe e2, int nb_set) {
		equipe1 = e1;
		equipe2 = e2;
		tour = 1;
		cote_service = 1;
		nb_set_total = nb_set;
		gaverage1 = 0;
		gaverage2 = 0;
	}
	
	public void jouer_echange() {
		fin_echange = true;
		tour = cote_service;
		//service 
		if (tour == 1){
				tour = 2;
				fin_echange = true; 
				f_renvoi_balle(1);
		}
		else {
				tour = 1;
				fin_echange = true;
				f_renvoi_balle(2);
		}
		
		while(fin_echange){
			fin_echange = false;
			if (tour == 1){
				if(equipe1.renvoie_balle()) {
					tour = 2;
					fin_echange = true;
					f_renvoi_balle(1);
				}
			}
			else {
				if(equipe2.renvoie_balle()) {
					tour = 1;
					fin_echange = true;
					f_renvoi_balle(2);
				}
			}
			if(fin_echange == false){
				if(tour == 1) {
					pts_equipe_2 = pts_equipe_2 +1;
					gaverage2 = gaverage2 + 1;
					gaverage1 = gaverage1 - 1;
					f_fin_echange(2); 
				}
				else {
					pts_equipe_1 = pts_equipe_1 +1;
					gaverage1 = gaverage1 + 1;
					gaverage2 = gaverage2 -1;
					f_fin_echange(1); 
				}
			}
		}
	}
	
	public void jouer_jeu() {
		pts_equipe_1 = 0;
		pts_equipe_2 = 0;
		fin_jeu = true;
		while(fin_jeu){
			jouer_echange();
			if (pts_equipe_1>=3 && pts_equipe_2>=3) {
				if (Math.abs(pts_equipe_1 - pts_equipe_2)>=2) {
					fin_jeu = false;
					if (pts_equipe_1>pts_equipe_2) {
						jeu_equipe_1 = jeu_equipe_1 + 1;
					}
					else {
						jeu_equipe_2 = jeu_equipe_2 + 1;
					}
				}
			}
			else{
				if (pts_equipe_1 == 4) {
					jeu_equipe_1 = jeu_equipe_1 + 1;
					fin_jeu = false;
				}
				if (pts_equipe_2 == 4) {
					jeu_equipe_2 = jeu_equipe_2 + 1;
					fin_jeu = false;
				}
			}
		aff_point();
		}
	}
	
	public void jouer_set(){
		jeu_equipe_1 = 0;
		jeu_equipe_2 = 0;
		fin_set = true;
		f_debut_service(1);
		while(fin_set){
			jouer_jeu();
			// changement service
			if (cote_service == 1) {
				cote_service = 2;
				f_debut_service(2);
			}
			else {
				cote_service = 1;
				f_debut_service(1);
			}
			// cas 5-6 , gerer les 2 point d'ecart et tiebreak
			if (jeu_equipe_1>=5 & jeu_equipe_2>=5) {
				//2 point d'ecart
				//cas 6-6 tiebreak
				if(jeu_equipe_2 == jeu_equipe_1  && jeu_equipe_1 == 6) {
					jouer_jeu();
					if (jeu_equipe_2 == 7) {
						set_equipe_2 = set_equipe_2 +1;
						fin_set = false;
					}
					else {
						set_equipe_1 = set_equipe_1 +1;
						fin_set = false;
					}
				}
				if (Math.abs(jeu_equipe_1 - jeu_equipe_2)>=2) {
					if (jeu_equipe_2 == 7) {
						set_equipe_2 = set_equipe_2 +1;
						fin_set = false;
					}
					else {
						set_equipe_1 = set_equipe_1 +1;
						fin_set = false;
					}
				} 
			}//cas normal un joueur a 6 et l'autre strictement moins de 5
			else {
				if (jeu_equipe_2 == 6) {
					set_equipe_2 = set_equipe_2 +1;
					fin_set = false;
				}
				if (jeu_equipe_1 == 6) {
					set_equipe_1 = set_equipe_1 +1;
					fin_set = false;
				}
			}
		}
	}
	
	public void jouer_match(){ //a finir
		set_equipe_2 = 0;
		set_equipe_1 = 0;
		fin_match = true;
		while(fin_match){
			jouer_set();
			if (set_equipe_2 == nb_set_total){
				fin_match = false;
				victoire = 2;
			}
			if (set_equipe_1 == nb_set_total){  
				fin_match = false;
				victoire = 1;
			} 
		}
	}
	
	public String texte_pts() {
	    if (pts_equipe_1 >= 3 && pts_equipe_2 >= 3) {  
	        if (pts_equipe_1 == pts_equipe_2) return "Egalite";
	        // jeu terminé (écart >= 2) ou avantage
	        int ecart = Math.abs(pts_equipe_1 - pts_equipe_2);
	        String qui = (pts_equipe_1 > pts_equipe_2) ? "j1" : "j2";
	        return (ecart >= 2) ? "Jeu " + qui : "Avantage " + qui;
	    }
	    if (pts_equipe_1 == 4) return "Jeu j1";
	    if (pts_equipe_2 == 4) return "Jeu j2";
	    return transfo_pts(pts_equipe_1) + "-" + transfo_pts(pts_equipe_2);
	}

	public int transfo_pts(int pts) {
	        if (pts == 0) return 0;
	        if (pts == 1) return 15;
	        if (pts == 2) return 30;
	        if (pts == 3) return 40;
	        return 0;
	}
  
	public void aff_point() {
		if (rapide) return;
		fenetre.change_score("set j1-j2 : " + set_equipe_1 + "-" + set_equipe_2
	            + "  jeu j1-j2 : " + jeu_equipe_1 + "-" + jeu_equipe_2
	            + "  pts : " + texte_pts());
	    try {
	        Thread.sleep(100);
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	    }
	}


	public void f_renvoi_balle(int cote) {
		if (!rapide) fenetre.renvoi_balle(cote);
	}

	public void f_fin_echange(int cote) {
		if (!rapide) fenetre.fin_echange(cote);
	}

	public void f_debut_service(int cote) {
		if (!rapide) fenetre.debut_service(cote);
	}
		
		
	public static void main(String[] args) {
	    CEquipe e1 = new CEquipe(1);
	    CEquipe e2 = new CEquipe(2);

	    System.out.println(e1.name + " (renvoi " + e1.proba_renvoie + "%, variance " + e1.variance + ")");
	    System.out.println("   VS");
	    System.out.println(e2.name + " (renvoi " + e2.proba_renvoie + "%, variance " + e2.variance + ")");
	    System.out.println();

	    CMatch match = new CMatch(e1, e2, 2);

	    CFenetre fen = new CFenetre();
	    fen.change_nom_match(e1.name + " VS " + e2.name);
	    match.fenetre = fen;
	    match.jouer_match();
	    CEquipe gagnant = (match.victoire == 1) ? e1 : e2;
	    CEquipe perdant = (match.victoire == 1) ? e2 : e1;
	    gagnant.m_gagne++;
	    perdant.m_perdu++;

	    System.out.println("=== FIN DU MATCH ===");
	    System.out.println("Sets : " + match.set_equipe_1 + "-" + match.set_equipe_2);
	    System.out.println("Vainqueur : " + gagnant.name);
	} 

}


class MonThread1 extends Thread
{
    public CEquipe e1;
    public CEquipe e2;
    private volatile boolean running = true;
    public int nb_set;
    public volatile boolean fini = false;
    public volatile boolean rapide = false;
    public volatile CMatch match;
    public int pos_fen;

    public MonThread1(CEquipe eq1, CEquipe eq2,int set,int pos)
	{
    	e1 = eq1;
        e2 = eq2;
        nb_set = set;
        pos_fen = pos;
	}
    
    public void arret()
    {
        running = false;
    }

    // passe le match en mode rapide : ferme la fenetre et supprime les attentes
    public void accelerer()
    {
        rapide = true;
        if (match != null) {
            match.rapide = true;
            if (match.fenetre != null) {
                match.fenetre.fermer();
            }
        }
    }

    @Override
    public void run()
    {
        CFenetre fen = null;
        if (!rapide) {
            fen = new CFenetre();
            fen.positionner(pos_fen);
            fen.change_nom_match(e1.name + " VS " + e2.name);
        }

        match = new CMatch(e1, e2, nb_set);   
        match.fenetre = fen;
        match.rapide = rapide;
        // accelerer() a pu etre appele pendant la creation de la fenetre
        if (rapide && fen != null) {
            fen.fermer();
        }

        if (!running) {
            System.out.println("Match annulé.");
            if (fen != null) fen.fermer();
            return;
        }

        match.jouer_match();   

        if (!running) {
            System.out.println("Match interrompu, résultat non comptabilisé.");
            if (fen != null) fen.fermer();
            return;
        }
        CEquipe gagnant = (match.victoire == 1) ? e1 : e2;
        CEquipe perdant = (match.victoire == 1) ? e2 : e1;
        gagnant.m_gagne++;
        perdant.m_perdu++;
        fini = true;
        if (fen != null) fen.fermer();
    }
    
    public CEquipe gagnant(){
    	return (match.victoire == 1) ? e1 : e2;
    }
    
    public String score(){
    	return match.set_equipe_1 + "-" + match.set_equipe_2;
    }
    
    public int point_1(){
    	if (match == null) return 0;
    	return match.gaverage1;
    }
    
    public int point_2(){
    	if (match == null) return 0;
    	return match.gaverage2;
    }
    
}