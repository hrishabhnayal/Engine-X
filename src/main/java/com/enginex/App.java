package com.enginex;

import com.enginex.dto.MoveResponse;
import com.enginex.error.EngineException;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        GameController gameController = new GameController();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            gameController.printBoard();

            System.out.print("Enter move: ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String inputMove = scanner.nextLine().trim();
            if (inputMove.isEmpty()) {
                System.out.println("Please enter a move.");
                continue;
            }

            try {
                MoveResponse response = gameController.process(inputMove);
                if (response.isGameOver()) {
                    System.out.println();
                    gameController.printBoard();
                    System.out.println("Game over: " + response.getStatusMessage());
                    break;
                }
                System.out.println(response.formatForConsole());
            } catch (EngineException exception) {
                System.err.println("Error: " + exception.getMessage());
                System.exit(1);
            }
        }

        scanner.close();
    }
}
