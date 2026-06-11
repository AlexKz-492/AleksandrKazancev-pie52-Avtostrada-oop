import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        double dlDor = 500.0;
        double shag = 0.1;
        double vremaSim = 999999.0;
        double minSkm = 50.0;
        double maxSkm = 100.0;
        double bezopDist = 10.0;
        double interGen = 2.0;

        Road dor = new Road(dlDor, bezopDist, interGen, minSkm, maxSkm);

        JFrame frame = new JFrame("Моделирование дороги - 2 полосы");
        RoadVisualizer viz = new RoadVisualizer(dor, dlDor);
        frame.add(viz);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        double tekVrem = 0;
        int nomShag = 0;

        while (tekVrem <= vremaSim) {
            if (!viz.isRabotaet()) {
                try { Thread.sleep(100); } catch (Exception e) {}
                viz.obnovitVremya(tekVrem);
                continue;
            }

            nomShag++;
            tekVrem = tekVrem + shag;

            if (nomShag % 5 == 0) {
                System.out.println("=== ШАГ " + nomShag + " | ВРЕМЯ: " + String.format("%.1f", tekVrem) + " сек ===");
            }

            dor.generPoVremeni(shag);
            dor.sluchTormoz();
            dor.obnovPozicii(shag);
            dor.proverDist();

            if (nomShag % 5 == 0) {
                dor.vivod();
            }

            viz.obnovitVremya(tekVrem);
            viz.repaint();

            try { Thread.sleep(20); } catch (Exception e) {}
        }

        System.out.println("\n========== СТАТИСТИКА ==========");
        System.out.println("КОЛИЧЕСТВО АВАРИЙ (СОБЫТИЙ): " + dor.getSchetchikAvariaSobytiy());
        System.out.println("СИМУЛЯЦИЯ ЗАВЕРШЕНА");
        System.out.println("================================\n");
    }
}