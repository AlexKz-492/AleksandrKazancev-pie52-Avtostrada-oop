public abstract class Transport {
    private int id;
    private double pozicia;
    private double skorostTek;
    private double skorostMax;
    private String sostoianie;
    private int vremaTormoza;
    private boolean iskusTormoz;
    private int vremaVosstanov;
    private int polosa;
    private double smechY;

    public Transport(int idT, double pozStart, double maxS, int polosa) {
        this.id = idT;
        this.pozicia = pozStart;
        this.skorostMax = maxS;
        this.skorostTek = maxS;
        this.sostoianie = "НОРМАЛЬНО";
        this.vremaTormoza = 0;
        this.iskusTormoz = false;
        this.vremaVosstanov = 0;
        this.polosa = polosa;
        this.smechY = 0;
    }

    public int getId() { return id; }
    public double getPozicia() { return pozicia; }
    public double getSkorost() { return skorostTek; }
    public String getSostoianie() { return sostoianie; }
    public boolean getIskusTormoz() { return iskusTormoz; }
    public int getPolosa() { return polosa; }
    public boolean isAvaria() { return sostoianie.equals("АВАРИЯ"); }
    public double getSmechY() { return smechY; }

    public void setPozicia(double novPoz) { this.pozicia = novPoz; }
    public void setIskusTormoz(boolean znach) { this.iskusTormoz = znach; }
    public void setPolosa(int polosa) { this.polosa = polosa; }
    public void setSmechY(double smechY) { this.smechY = smechY; }

    public void nachatPerestroenie(int targetPolosa) {
        this.polosa = targetPolosa;
        this.smechY = (targetPolosa == 0) ? -1 : 1;
    }

    public void obnovitPerestroenie(double shag) {
        if (Math.abs(smechY) > 0.01) {
            double delta = 3.0 * shag;
            if (smechY > 0) {
                smechY = smechY - delta;
                if (smechY < 0) smechY = 0;
            } else if (smechY < 0) {
                smechY = smechY + delta;
                if (smechY > 0) smechY = 0;
            }
        }
    }

    public void nachatTormoz(int dlit) {
        if (!sostoianie.equals("АВАРИЯ")) {
            this.sostoianie = "ТОРМОЖЕНИЕ";
            this.vremaTormoza = dlit;
        }
    }

    public void obnovit(double shag) {
        obnovitPerestroenie(shag);

        if (sostoianie.equals("АВАРИЯ")) {
            if (vremaVosstanov > 0) {
                vremaVosstanov--;
                if (vremaVosstanov == 0) {
                    sostoianie = "НОРМАЛЬНО";
                    skorostTek = skorostMax;
                    System.out.println("МАШИНА " + id + " ВОССТАНОВИЛАСЬ ПОСЛЕ АВАРИИ");
                }
            }
            return;
        }

        if (sostoianie.equals("ТОРМОЖЕНИЕ")) {
            skorostTek = skorostTek - 5.0 * shag;
            if (skorostTek < 0) skorostTek = 0;
            vremaTormoza--;
            if (vremaTormoza <= 0) {
                sostoianie = "РАЗГОН";
            }
        }
        else if (sostoianie.equals("РАЗГОН")) {
            skorostTek = skorostTek + 3.0 * shag;
            if (skorostTek > skorostMax) skorostTek = skorostMax;
            if (skorostTek >= skorostMax) {
                sostoianie = "НОРМАЛЬНО";
            }
        }

        pozicia = pozicia + skorostTek * shag;
    }

    public void sdelatAvaria() {
        if (!sostoianie.equals("АВАРИЯ")) {
            this.sostoianie = "АВАРИЯ";
            this.skorostTek = 0;
            this.vremaVosstanov = 50;
            System.out.println("АВАРИЯ! МАШИНА " + id + " РАЗБИЛАСЬ НА ПОЛОСЕ " + polosa);
        }
    }

    public abstract void signal();
}