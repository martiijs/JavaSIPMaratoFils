import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

//Classe per a cada corredor, cada fil n'és un
class Corredor extends Thread {
    //Variables per als fils
    private String nom;
    private int velocitat; //Temps de pausa per a cada km
    private int kmActual = 0;
    private static final int meta = 42;

    //Variable compartida per comptar l'ordre d'arribada
    private static AtomicInteger posicioArribada = new AtomicInteger(0);

    //Referència per a poder saber el corredor que va primer
    private static volatile Corredor liderActual = null;

    //Constructor que inicialitza el nom i la velocitat del corredor
    public Corredor(String nom, int velocitat) {
        this.nom = nom;
        this.velocitat = velocitat;
        setName(nom); //Assignem un nom al fil
    }

    public int getKmActual() {
        return kmActual;
    }

    public String getNom() {
        return nom;
    }


    //Mètode per actualitzar el fil que va primer a la cursa
    public static synchronized void actualitzaLider(Corredor c) {
        if (liderActual == null || c.kmActual > liderActual.kmActual) { //Només es pot executar un cop alhora
            liderActual = c;
            System.out.println(c.nom + " es el primer amb " + c.kmActual + " km!");
        }
    }

    //Mètode que s'executa en iniciar el fil, simula la cursa
    @Override
    public void run() {
        System.out.println(nom + " comença la cursa.");
        for (kmActual = 1; kmActual <= meta; kmActual++) {
            try {
                //Restràs per simular el temps que tarda el fil en córrer
                Thread.sleep(velocitat);
                System.out.println(nom + " ha completat " + kmActual + " km.");
                //Es comprova si és el fil que va primer
                actualitzaLider(this);
            } catch (InterruptedException e) {
                //En cas d'interrupció surt de la cursa
                System.out.println(nom + " ha estat interromput.");
                return;
            }
        }
        //Quan el fil arriba a la meta, incrementa el comptador de posicións.
        int pos = posicioArribada.incrementAndGet();
        System.out.println(nom + " ha acabat la cursa, posició: " + pos);
    }
}

//Classe principal, mètode main
public class Main {
    public static void main(String[] args) {
        System.out.println("===== INICI DE LA MARATÓ =====");

        //Creem un array de 5 corredors, els hi assignem velocitats aleatòries
        Random rand = new Random();
        Corredor[] corredors = new Corredor[5];
        corredors[0] = new Corredor("Javi", 200 + rand.nextInt(200));
        corredors[1] = new Corredor("Pol", 200 + rand.nextInt(200));
        corredors[2] = new Corredor("Nil", 200 + rand.nextInt(200));
        corredors[3] = new Corredor("Alex", 200 + rand.nextInt(200));
        corredors[4] = new Corredor("Anton", 200 + rand.nextInt(200));

        //Assignem diferents prioritats als fils
        corredors[0].setPriority(Thread.MAX_PRIORITY);
        corredors[1].setPriority(Thread.NORM_PRIORITY);
        corredors[2].setPriority(Thread.MIN_PRIORITY);
        corredors[3].setPriority(Thread.NORM_PRIORITY);
        corredors[4].setPriority(Thread.NORM_PRIORITY);

        //Inicialitzem de tots els fils
        for (Corredor c : corredors) c.start();

        //S'espera a que tots els corredors acabin la cursa
        for (Corredor c : corredors) {
            try {
                c.join();
            } catch (InterruptedException e) { //El fil principal espera que acabi
                System.out.println("El fil principal ha estat interromput.");
            }
        }

        System.out.println("===== FI DE LA MARATÓ =====");
    }
}
