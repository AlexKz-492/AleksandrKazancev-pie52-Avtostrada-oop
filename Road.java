import java.util.*;

public class Road {
    private double dlina;
    private List<Transport> spisokPolosa0;
    private List<Transport> spisokPolosa1;
    private int sledId;
    private double distBezop;
    private double intervalGen;
    private double vremPosleGen;
    private double minSkor;
    private double maxSkor;
    private int schetchikAvariaSobytiy;
    private double radiusVidimosti;

    public Road(double dlDor, double bezopDist, double interGen, double minS, double maxS) {
        this.dlina = dlDor;
        this.distBezop = bezopDist;
        this.spisokPolosa0 = new ArrayList<>();
        this.spisokPolosa1 = new ArrayList<>();
        this.sledId = 1;
        this.intervalGen = interGen;
        this.vremPosleGen = 0;
        this.minSkor = minS / 3.6;
        this.maxSkor = maxS / 3.6;
        this.schetchikAvariaSobytiy = 0;
        this.radiusVidimosti = 80.0;
    }

    public List<Transport> getSpisokPolosa0() { return spisokPolosa0; }
    public List<Transport> getSpisokPolosa1() { return spisokPolosa1; }
    public int getSchetchikAvariaSobytiy() { return schetchikAvariaSobytiy; }

    private void dobavitMashinu() {
        double randS = minSkor + (Math.random() * (maxSkor - minSkor));
        int polosa = Math.random() < 0.5 ? 0 : 1;
        Car nov = new Car(sledId, 0, randS, polosa);
        if (polosa == 0) spisokPolosa0.add(nov);
        else spisokPolosa1.add(nov);
        System.out.println("НОВАЯ МАШИНА " + sledId + " ВЫЕХАЛА НА ПОЛОСУ " + polosa);
        sledId++;
    }

    private void sortPolosy() {
        spisokPolosa0.sort((a, b) -> Double.compare(a.getPozicia(), b.getPozicia()));
        spisokPolosa1.sort((a, b) -> Double.compare(a.getPozicia(), b.getPozicia()));
    }

    private Transport smotretVpered(List<Transport> polosa, Transport tek, int startIndex) {
        double maxRass = radiusVidimosti;
        Transport samiyBlizky = null;

        for (int j = startIndex + 1; j < polosa.size(); j++) {
            Transport vp = polosa.get(j);
            double rass = vp.getPozicia() - tek.getPozicia();
            if (rass < maxRass && rass > 0) {
                maxRass = rass;
                samiyBlizky = vp;
            }
        }
        return samiyBlizky;
    }

    private boolean estOpasnostVperedi(List<Transport> polosa, Transport tek, int startIndex) {
        for (int j = startIndex + 1; j < polosa.size(); j++) {
            Transport vp = polosa.get(j);
            double rass = vp.getPozicia() - tek.getPozicia();
            if (rass < radiusVidimosti && rass > 0) {
                if (vp.isAvaria()) return true;
                if (vp.getSostoianie().equals("ТОРМОЖЕНИЕ")) return true;
                if (rass < distBezop * 4) return true;
            }
        }
        return false;
    }

    private void proverkaPerestroeniya(List<Transport> polosaTek, List<Transport> polosaSosed, int nomerTekPolosy) {
        for (int i = 0; i < polosaTek.size(); i++) {
            Transport t = polosaTek.get(i);
            if (t.isAvaria()) continue;
            if (Math.abs(t.getSmechY()) > 0.01) continue;

            boolean opasnost = estOpasnostVperedi(polosaTek, t, i);

            if (opasnost) {
                Transport sosedZad = null;
                Transport sosedVpered = null;

                for (Transport s : polosaSosed) {
                    if (s.isAvaria()) continue;
                    if (Math.abs(s.getSmechY()) > 0.01) continue;
                    if (s.getPozicia() < t.getPozicia() && (sosedZad == null || s.getPozicia() > sosedZad.getPozicia()))
                        sosedZad = s;
                    if (s.getPozicia() >= t.getPozicia() && (sosedVpered == null || s.getPozicia() < sosedVpered.getPozicia()))
                        sosedVpered = s;
                }

                boolean svobodno = true;
                if (sosedZad != null && Math.abs(sosedZad.getPozicia() - t.getPozicia()) < distBezop) svobodno = false;
                if (sosedVpered != null && Math.abs(sosedVpered.getPozicia() - t.getPozicia()) < distBezop) svobodno = false;

                if (svobodno && !t.getSostoianie().equals("ТОРМОЖЕНИЕ")) {
                    System.out.println("МАШИНА " + t.getId() + " ПЕРЕСТРАИВАЕТСЯ С ПОЛОСЫ " + nomerTekPolosy + " НА " + (1 - nomerTekPolosy));
                    t.nachatPerestroenie(1 - nomerTekPolosy);
                    polosaSosed.add(t);
                    polosaTek.remove(i);
                    i--;
                }
            }
        }
    }

    public void obnovPozicii(double shag) {
        for (Transport t : spisokPolosa0) t.obnovit(shag);
        for (Transport t : spisokPolosa1) t.obnovit(shag);

        Iterator<Transport> it0 = spisokPolosa0.iterator();
        while (it0.hasNext()) {
            Transport t = it0.next();
            if (t.getPozicia() >= dlina) {
                System.out.println("МАШИНА " + t.getId() + " УЕХАЛА С ДОРОГИ С ПОЛОСЫ 0");
                it0.remove();
            }
        }

        Iterator<Transport> it1 = spisokPolosa1.iterator();
        while (it1.hasNext()) {
            Transport t = it1.next();
            if (t.getPozicia() >= dlina) {
                System.out.println("МАШИНА " + t.getId() + " УЕХАЛА С ДОРОГИ С ПОЛОСЫ 1");
                it1.remove();
            }
        }

        proverkaPerestroeniya(spisokPolosa0, spisokPolosa1, 0);
        proverkaPerestroeniya(spisokPolosa1, spisokPolosa0, 1);

        sortPolosy();
    }

    public void proverDist() {
        proverDistNaPolose(spisokPolosa0);
        proverDistNaPolose(spisokPolosa1);
    }

    private void proverDistNaPolose(List<Transport> polosa) {
        for (int i = 0; i < polosa.size(); i++) {
            Transport tek = polosa.get(i);
            if (tek.isAvaria()) continue;

            Transport samiyBlizky = smotretVpered(polosa, tek, i);

            if (samiyBlizky != null) {
                double rass = samiyBlizky.getPozicia() - tek.getPozicia();

                if (rass < distBezop) {
                    if (!tek.isAvaria() && !samiyBlizky.isAvaria()) {
                        schetchikAvariaSobytiy++;
                    }
                    tek.sdelatAvaria();
                    samiyBlizky.sdelatAvaria();
                }
                else if (rass < distBezop * 3 || samiyBlizky.isAvaria() || samiyBlizky.getSostoianie().equals("ТОРМОЖЕНИЕ")) {
                    if (!tek.getSostoianie().equals("ТОРМОЖЕНИЕ") && !tek.isAvaria()) {
                        System.out.println("МАШИНА " + tek.getId() + " НАЧАЛА ТОРМОЗИТЬ");
                        tek.nachatTormoz(2);
                    }
                }
            }
        }
    }

    public void iskusTormoz(int idMash, int dlit) {
        for (Transport t : spisokPolosa0) {
            if (t.getId() == idMash && !t.isAvaria()) {
                System.out.println("!!! ИСКУССТВЕННОЕ ТОРМОЖЕНИЕ МАШИНЫ " + idMash + " !!!");
                t.nachatTormoz(dlit);
                t.setIskusTormoz(true);
                return;
            }
        }
        for (Transport t : spisokPolosa1) {
            if (t.getId() == idMash && !t.isAvaria()) {
                System.out.println("!!! ИСКУССТВЕННОЕ ТОРМОЖЕНИЕ МАШИНЫ " + idMash + " !!!");
                t.nachatTormoz(dlit);
                t.setIskusTormoz(true);
                return;
            }
        }
    }

    public void generPoVremeni(double shag) {
        vremPosleGen += shag;
        if (vremPosleGen >= intervalGen) {
            dobavitMashinu();
            vremPosleGen = 0;
            intervalGen = 1 + Math.random() * 4;
        }
    }

    public void sluchTormoz() {
        if (Math.random() < 0.02) {
            List<Transport> vse = new ArrayList<>();
            vse.addAll(spisokPolosa0);
            vse.addAll(spisokPolosa1);
            if (vse.size() > 0) {
                int rndInd = (int)(Math.random() * vse.size());
                Transport rndT = vse.get(rndInd);
                if (!rndT.isAvaria() && !rndT.getIskusTormoz()) {
                    iskusTormoz(rndT.getId(), 4);
                }
            }
        }
    }

    public void vivod() {
        System.out.println("\n----- СОСТОЯНИЕ ДОРОГИ (ПОЛОСА 0) -----");
        if (spisokPolosa0.isEmpty()) {
            System.out.println("МАШИН НЕТ");
        } else {
            for (Transport t : spisokPolosa0) {
                String status = t.isAvaria() ? "АВАРИЯ" : t.getSostoianie();
                System.out.println("Машина " + t.getId() + " | поз " + String.format("%.1f", t.getPozicia()) + " м | скор " + String.format("%.1f", t.getSkorost()) + " м/с | " + status);
            }
        }
        System.out.println("----- ПОЛОСА 1 -----");
        if (spisokPolosa1.isEmpty()) {
            System.out.println("МАШИН НЕТ");
        } else {
            for (Transport t : spisokPolosa1) {
                String status = t.isAvaria() ? "АВАРИЯ" : t.getSostoianie();
                System.out.println("Машина " + t.getId() + " | поз " + String.format("%.1f", t.getPozicia()) + " м | скор " + String.format("%.1f", t.getSkorost()) + " м/с | " + status);
            }
        }
        System.out.println("ВСЕГО МАШИН: " + (spisokPolosa0.size() + spisokPolosa1.size()));
        System.out.println("-----------------------------\n");
    }
}