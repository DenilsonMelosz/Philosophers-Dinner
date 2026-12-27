package Dinner;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Filosofo extends Thread {
    private final int id;
    private final Lock primeiroGarfo;
    private final Lock segundoGarfo;
    private int contadorComida;
    private long tempoDeAlimentacaoMs;

    public Filosofo(int id, Lock primeiroGarfo, Lock segundoGarfo) {
        this.id = id;
        this.primeiroGarfo = primeiroGarfo;
        this.segundoGarfo = segundoGarfo;
    }

    public int getContadorComida() {
        return contadorComida;
    }

    public long getTempoDeAlimentacaoMs() {
        return tempoDeAlimentacaoMs;
    }

    @Override
    public void run() {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        try {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("Filosofo " + id + " esta pensando.");
                Thread.sleep(random.nextInt(1000));

                primeiroGarfo.lockInterruptibly();
                try {
                    segundoGarfo.lockInterruptibly();
                    try {
                        long inicioRefeicao = System.nanoTime();
                        try {
                            System.out.println("Filosofo " + id + " pegou ambos os garfos e esta comendo.");
                            Thread.sleep(random.nextInt(1000));
                            contadorComida++;
                        } finally {
                            long fimRefeicao = System.nanoTime();
                            tempoDeAlimentacaoMs += TimeUnit.NANOSECONDS.toMillis(fimRefeicao - inicioRefeicao);
                        }
                    } finally {
                        segundoGarfo.unlock();
                    }
                } finally {
                    primeiroGarfo.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        int n = 5;
        Filosofo[] filosofos = new Filosofo[n];
        Lock[] garfos = new ReentrantLock[n];

        for (int i = 0; i < n; i++) {
            garfos[i] = new ReentrantLock(true);
        }

        for (int i = 0; i < n; i++) {
            int garfoEsquerda = i;
            int garfoDireita = (i + 1) % n;

            Lock primeiro = garfos[Math.min(garfoEsquerda, garfoDireita)];
            Lock segundo = garfos[Math.max(garfoEsquerda, garfoDireita)];

            filosofos[i] = new Filosofo(i, primeiro, segundo);
            filosofos[i].start();
        }

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        for (Filosofo filosofo : filosofos) {
            filosofo.interrupt();
        }

        for (Filosofo filosofo : filosofos) {
            try {
                filosofo.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\nResumo do jantar:");
        int totalComida = 0;
        for (int i = 0; i < n; i++) {
            int refeicoes = filosofos[i].getContadorComida();
            long tempoMs = filosofos[i].getTempoDeAlimentacaoMs();
            totalComida += refeicoes;
            System.out.println(
                "Filosofo " + i + ": Tempo de alimentacao - " + tempoMs + " ms, Comeu - " + refeicoes + " vezes"
            );
        }
        System.out.println("Total de refeicoes servidas: " + totalComida);
    }
}
