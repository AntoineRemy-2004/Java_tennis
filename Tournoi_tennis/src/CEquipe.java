import java.util.Random;

public class CEquipe {
	
	public int m_gagne = 0;
	public int m_perdu = 0;
	public String name;
	public int classement;
	
	public int proba_renvoie;
	public int variance;
	

	public CEquipe(int nb_equipe) {
		classement = nb_equipe;
		String[] prenoms = {"Antoine", "Sacha", "Bastien", "Jeyson", "Gabriel" , "Paul", "Brian", "Alex","laelien","Mike","Mandy"};
		String[] noms = {"REMY", "FOUGEROUSE", "COUPEAUX", "PHIM", "BOGLYAS" , "FOURNERIE", "GAUCHER", "NN","leN","MONY","PRIMO","MBAPPE","DYNA","BIRDY","CANDY"};
        Random random = new Random();
        int indice1 = random.nextInt(prenoms.length);
        int indice2 = random.nextInt(noms.length);
        name = prenoms[indice1] + " " + noms[indice2];
        indice1 = random.nextInt(20);
        indice2 = random.nextInt(10);
        proba_renvoie = 60 + indice1;
        variance = 1 + indice2;
	}
	
	public boolean renvoie_balle() {
		Random random = new Random();
		int envoie = random.nextInt(100);
		int alea = random.nextInt(2*variance);
		if (envoie> proba_renvoie + (alea - variance)) {
			return false;
		}
		return true;
	}

	public static void main(String[] args) {
	    CEquipe e1 = new CEquipe(1);
	    CEquipe e2 = new CEquipe(2);

	    System.out.println(e1.name + " (renvoi " + e1.proba_renvoie + "%, variance " + e1.variance + ")");
	    System.out.println("   VS");
	    System.out.println(e2.name + " (renvoi " + e2.proba_renvoie + "%, variance " + e2.variance + ")");
	    System.out.println();

	    CMatch match = new CMatch(e1, e2, 2);
	    match.nb_set_total = 2;   // 2 sets gagnants (meilleur des 3)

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
