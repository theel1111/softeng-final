package ui;

import java.util.Scanner;

/**
 * The text user interface: shows the menu, reads a command line, hands it to the CommandProcessor.
 * All the logic lives in CommandProcessor, Spreadsheet and S2VStorage, so a GUI could replace this class.
 */
public class ConsoleMenu {

    public static void main(String[] args) {
        CommandProcessor processor = new CommandProcessor(System.out);
        Scanner in = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println(CommandProcessor.MENU);
            System.out.print("> ");
            if (!in.hasNextLine()) break;
            running = processor.execute(in.nextLine());
        }
    }
}
