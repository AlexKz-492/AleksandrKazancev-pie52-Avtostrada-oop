import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RoadVisualizer extends JPanel {
    private Road doroga;
    private double dlinaDorogi;
    private boolean rabotaet;
    private JButton knopkaStopStart;
    private JButton knopkaStatistika;
    private JLabel labelVremeni;

    public RoadVisualizer(Road doroga, double dlinaDorogi) {
        this.doroga = doroga;
        this.dlinaDorogi = dlinaDorogi;
        this.rabotaet = true;
        setPreferredSize(new Dimension(900, 250));
        setBackground(new Color(30, 30, 30));
        setLayout(new BorderLayout());

        JPanel panelKnopok = new JPanel();
        panelKnopok.setBackground(new Color(30, 30, 30));

        knopkaStopStart = new JButton("СТОП");
        knopkaStatistika = new JButton("СТАТИСТИКА");
        labelVremeni = new JLabel("Время: 0.0 сек");
        labelVremeni.setForeground(Color.WHITE);

        knopkaStopStart.addActionListener(e -> {
            rabotaet = !rabotaet;
            knopkaStopStart.setText(rabotaet ? "СТОП" : "ПУСК");
        });

        knopkaStatistika.addActionListener(e -> {
            String stat = "========== СТАТИСТИКА ==========\n";
            stat += "АВАРИЙ: " + doroga.getSchetchikAvariaSobytiy() + "\n";
            stat += "МАШИН НА ДОРОГЕ: " + (doroga.getSpisokPolosa0().size() + doroga.getSpisokPolosa1().size()) + "\n";
            stat += "===================================";
            JOptionPane.showMessageDialog(null, stat, "СТАТИСТИКА", JOptionPane.INFORMATION_MESSAGE);
        });

        panelKnopok.add(knopkaStopStart);
        panelKnopok.add(knopkaStatistika);
        panelKnopok.add(labelVremeni);

        add(panelKnopok, BorderLayout.SOUTH);
    }

    public void obnovitVremya(double vremya) {
        labelVremeni.setText("Время: " + String.format("%.1f", vremya) + " сек");
    }

    public boolean isRabotaet() {
        return rabotaet;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        int width = getWidth();
        int yPolosa0 = 50;
        int yPolosa1 = 110;
        int vysotaMash = 30;
        int shirinaMash = 25;
        int rasstMezhduPolosami = yPolosa1 - yPolosa0;

        g2.setColor(Color.GRAY);
        g2.fillRect(0, yPolosa0 - 5, width, 5);
        g2.fillRect(0, yPolosa1 - 5, width, 5);
        g2.fillRect(0, yPolosa1 + vysotaMash, width, 5);

        g2.setColor(Color.WHITE);
        for (int x = 0; x < width; x += 40) {
            g2.fillRect(x, yPolosa0 + vysotaMash / 2, 20, 2);
            g2.fillRect(x, yPolosa1 + vysotaMash / 2, 20, 2);
        }

        risovatPolosu(g2, doroga.getSpisokPolosa0(), yPolosa0, yPolosa1, shirinaMash, vysotaMash, rasstMezhduPolosami, width);
        risovatPolosu(g2, doroga.getSpisokPolosa1(), yPolosa0, yPolosa1, shirinaMash, vysotaMash, rasstMezhduPolosami, width);
    }

    private void risovatPolosu(Graphics2D g2, List<Transport> spisok, int y0, int y1, int shirina, int vysota, int rasst, int width) {
        for (Transport t : spisok) {
            double xRel = t.getPozicia() / dlinaDorogi;
            int x = (int) (xRel * width) - shirina / 2;
            if (x < 0) x = 0;
            if (x > width - shirina) x = width - shirina;

            int baseY = (t.getPolosa() == 0) ? y0 : y1;
            int smechY = (int)(t.getSmechY() * rasst);
            int y = baseY + smechY;

            if (t.getSostoianie().equals("АВАРИЯ")) g2.setColor(Color.RED);
            else if (t.getSostoianie().equals("ТОРМОЖЕНИЕ")) g2.setColor(Color.ORANGE);
            else if (t.getSostoianie().equals("РАЗГОН")) g2.setColor(Color.GREEN);
            else g2.setColor(Color.CYAN);

            g2.fillRect(x, y, shirina, vysota);
            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, shirina, vysota);
            g2.drawString(String.valueOf(t.getId()), x + 5, y + 15);
        }
    }
}