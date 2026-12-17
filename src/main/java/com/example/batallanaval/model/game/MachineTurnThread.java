
package com.example.batallanaval.model.game;

import javafx.application.Platform;

import java.util.concurrent.FutureTask;
import java.util.concurrent.ExecutionException;

/**
 * Gestiona el turno automático de la máquina
 * mediante un hilo independiente.
 *
 * Permite esperar entre disparos sin bloquear
 * la interfaz gráfica durante dicha espera.
 *
 * @author Jose Luis Valencia
 * @version 1.0
 */
public class MachineTurnThread extends Thread {

    private final Game game;
    private volatile boolean cancelled;

    /**
     * Construye el hilo asociado a una partida.
     *
     * @param game partida que administra los disparos
     */
    public MachineTurnThread(Game game) {
        this.game = game;
        setDaemon(true);
    }

    /**
     * Ejecuta los disparos de la máquina con una pausa
     * de un segundo entre cada uno.
     *
     * Delega el procesamiento del disparo al hilo
     * de JavaFX y espera su resultado.
     */
    @Override
    public void run() {

        try {

            while (!cancelled) {

                Thread.sleep(1000);

                FutureTask<Boolean> shot = new FutureTask<>(
                        () -> !cancelled && game.machineShoot()
                );

                Platform.runLater(shot);

                if (!shot.get()) {
                    break;
                }
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } catch (ExecutionException e) {

            e.getCause().printStackTrace();
        }
    }

    /**
     * Solicita la cancelación del turno
     * e interrumpe la ejecución del hilo.
     */
    public void cancelTurn() {
        cancelled = true;
        interrupt();
    }
}
