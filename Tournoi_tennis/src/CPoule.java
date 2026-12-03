import java.util.Arrays;

public class CPoule {

    public CEquipe e1, e2, e3, e4;
    public int m_g_1, m_g_2, m_g_3, m_g_4;
    public CEquipe premier;
    public CEquipe deuxieme;
    public volatile MonThread1 match1, match2;
    public volatile boolean rapide = false;
    public volatile boolean fini = false;

    public CPoule() {
    }

    // passe la poule en rapide : les matchs en cours et ceux a venir
    public void accelerer() {
        rapide = true;
        MonThread1 a = match1;
        MonThread1 b = match2;
        if (a != null) a.accelerer();
        if (b != null) b.accelerer();
    }

    // Lance deux matchs en parallèle et attend la fin des deux
    private void jouerEnParallele(MonThread1 a, MonThread1 b) {
        match1 = a;
        match2 = b;
        a.rapide = rapide;
        b.rapide = rapide;
        a.start();
        b.start();
        try {
            a.join();
            b.join();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            ex.printStackTrace();
        }
    }

    public void jouer_match_poule() {
        e1 = new CEquipe(4);
        e2 = new CEquipe(4);
        e3 = new CEquipe(4);
        e4 = new CEquipe(4);

        // étape 1 : e1-e2 et e3-e4
        jouerEnParallele(new MonThread1(e1, e2, 2, 3), new MonThread1(e3, e4, 2, 4));

        m_g_1 = match1.point_1();
        m_g_2 = match1.point_2();
        m_g_3 = match2.point_1();
        m_g_4 = match2.point_2();

        // étape 2 : e1-e4 et e2-e3
        jouerEnParallele(new MonThread1(e1, e4, 2, 3), new MonThread1(e2, e3, 2, 4));

        m_g_1 += match1.point_1();
        m_g_4 += match1.point_2();
        m_g_2 += match2.point_1();
        m_g_3 += match2.point_2();

        // étape 3 : e1-e3 et e2-e4
        jouerEnParallele(new MonThread1(e1, e3, 2, 3), new MonThread1(e2, e4, 2, 4));

        m_g_1 += match1.point_1();
        m_g_3 += match1.point_2();
        m_g_2 += match2.point_1();
        m_g_4 += match2.point_2();

        CEquipe[] qualifies = deux_meilleures();
        premier = qualifies[0];
        deuxieme = qualifies[1];
        System.out.println(premier.name);
        System.out.println(deuxieme.name);
        fini = true;
    }

    public CEquipe[] deux_meilleures() {
        CEquipe[] equipes = { e1, e2, e3, e4 };
        int[] pts  = { e1.m_gagne, e2.m_gagne, e3.m_gagne, e4.m_gagne };
        int[] buts = { m_g_1, m_g_2, m_g_3, m_g_4 };

        Integer[] idx = { 0, 1, 2, 3 };
        Arrays.sort(idx, (a, b) -> {
            if (pts[a] != pts[b])   return pts[b] - pts[a];
            if (buts[a] != buts[b]) return buts[b] - buts[a];
            return a - b;
        });

        return new CEquipe[] { equipes[idx[0]], equipes[idx[1]] };
    }

    public static void main(String[] args) {
        CPoule test = new CPoule();
        test.jouer_match_poule();
    }
}