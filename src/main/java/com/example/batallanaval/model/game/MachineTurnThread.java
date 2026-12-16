
package com.example.batallanaval.model.game;

import javafx.application.Platform;

import java.util.concurrent.FutureTask;
import java.util.concurrent.ExecutionException;

public class MachineTurnThread extends Thread {

    private final Game game;
    private volatile boolean cancelled;

    public MachineTurnThread(Game game) {
        this.game = game;
        setDaemon(true);
    }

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

    public void cancelTurn() {
        cancelled = true;
        interrupt();
    }
}
