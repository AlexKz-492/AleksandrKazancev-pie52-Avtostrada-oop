public class Car extends Transport {
    public Car(int idT, double pozStart, double maxS, int polosa) {
        super(idT, pozStart, maxS, polosa);
    }

    public void signal() {
        System.out.println("МАШИНА " + getId() + " СИГНАЛИТ: БИ-БИП!");
    }
}