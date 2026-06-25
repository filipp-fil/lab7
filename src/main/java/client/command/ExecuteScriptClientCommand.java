package client.command;

import client.console.ConsoleReader;
import common.request.ExecuteScriptRequest;
import common.request.Request;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class ExecuteScriptClientCommand implements ClientCommand {
    private static final int MAX_DEPTH = 10;
    private static final Set<String> runningScripts = new HashSet<>();

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args == null || args.isEmpty()) {
            System.err.println("Specify file name");
            return null;
        }

        // Проверка на рекурсию
        String absolutePath = new File(args).getAbsolutePath();
        if (runningScripts.contains(absolutePath)) {
            System.err.println("ERROR: Recursive script call detected! Skipping: " + args);
            return null;
        }

        runningScripts.add(absolutePath);
        String content = readScriptFile(args);
        runningScripts.remove(absolutePath);

        if (content.isEmpty()) {
            return null;
        }

        return new ExecuteScriptRequest(content, args, 0);
    }

    private String readScriptFile(String fileName) {
        StringBuilder content = new StringBuilder();
        try (Scanner fileScanner = new Scanner(new File(fileName))) {
            while (fileScanner.hasNextLine()) {
                content.append(fileScanner.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + fileName);
            return "";
        }
        return content.toString();
    }

    @Override
    public String getName() { return "execute_script"; }

    @Override
    public String getDescription() { return "execute script from file"; }
}