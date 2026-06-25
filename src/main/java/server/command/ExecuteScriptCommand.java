package server.command;

import common.registry.CommandRegistry;
import common.request.ExecuteScriptRequest;
import common.request.Request;
import common.response.Response;

import java.util.HashSet;
import java.util.Set;

public class ExecuteScriptCommand implements Command {
    private final CommandRegistry registry;
    private static final int MAX_DEPTH = 10;
    private static final Set<String> executingScripts = new HashSet<>();

    public ExecuteScriptCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof ExecuteScriptRequest req)) {
            return Response.error("Invalid request type");
        }

        String scriptContent = req.getContent();
        if (scriptContent == null || scriptContent.isEmpty()) {
            return Response.error("Script content is empty");
        }

        int currentDepth = req.getDepth();
        String currentFile = req.getFileName();

        // Проверка глубины рекурсии
        if (currentDepth >= MAX_DEPTH) {
            return Response.error("Max script depth exceeded (" + MAX_DEPTH + ")");
        }

        // Проверка на циклический вызов
        if (currentFile != null) {
            if (executingScripts.contains(currentFile)) {
                return Response.error("Circular script call detected: " + currentFile);
            }
            executingScripts.add(currentFile);
        }

        String[] lines = scriptContent.split("\n");
        int executed = 0;
        int errors = 0;
        StringBuilder output = new StringBuilder();

        try {
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                System.out.println("[script:" + (i + 1) + "] > " + line);

                try {
                    // Парсим команду
                    String[] parts = line.split(" ", 2);
                    String cmd = parts[0].toLowerCase();
                    String args = parts.length > 1 ? parts[1] : "";

                    // Особый случай для execute_script - увеличиваем глубину
                    if (cmd.equals("execute_script")) {
                        String scriptFile = args.trim();
                        if (scriptFile.isEmpty()) {
                            errors++;
                            output.append("  Error: No script file specified\n");
                            continue;
                        }

                        // Читаем файл скрипта
                        String nestedContent = readScriptFile(scriptFile);
                        if (nestedContent.isEmpty()) {
                            errors++;
                            output.append("  Error: Cannot read script file: ").append(scriptFile).append("\n");
                            continue;
                        }

                        // Создаем запрос с увеличенной глубиной
                        ExecuteScriptRequest nestedReq = new ExecuteScriptRequest(nestedContent, scriptFile, currentDepth + 1);
                        nestedReq.setCredentials(req.getLogin(), req.getPassword());
                        nestedReq.setUserId(req.getUserId());

                        Response resp = registry.execute(nestedReq);
                        if (!resp.isSuccess()) {
                            errors++;
                            output.append("  Error: ").append(resp.getMessage()).append("\n");
                        } else if (resp.getMessage() != null) {
                            output.append("  ").append(resp.getMessage()).append("\n");
                        }
                        executed++;
                    } else {
                        // Обычная команда
                        Request scriptRequest = registry.parseLine(line);
                        if (scriptRequest != null) {
                            scriptRequest.setCredentials(req.getLogin(), req.getPassword());
                            scriptRequest.setUserId(req.getUserId());

                            Response resp = registry.execute(scriptRequest);
                            if (!resp.isSuccess()) {
                                errors++;
                                output.append("  Error: ").append(resp.getMessage()).append("\n");
                            } else if (resp.getMessage() != null) {
                                output.append("  ").append(resp.getMessage()).append("\n");
                            }
                            executed++;
                        } else {
                            errors++;
                            output.append("  Error: Unknown command: ").append(cmd).append("\n");
                        }
                    }
                } catch (Exception e) {
                    errors++;
                    output.append("  Execution error: ").append(e.getMessage()).append("\n");
                    System.err.println("  Execution error: " + e.getMessage());
                }
            }
        } finally {
            if (currentFile != null) {
                executingScripts.remove(currentFile);
            }
        }

        String result = String.format("Script executed. Commands: %d, Errors: %d\n%s", executed, errors, output.toString());
        return Response.success(result);
    }

    private String readScriptFile(String fileName) {
        StringBuilder content = new StringBuilder();
        try (java.util.Scanner scanner = new java.util.Scanner(new java.io.File(fileName))) {
            while (scanner.hasNextLine()) {
                content.append(scanner.nextLine()).append("\n");
            }
        } catch (java.io.FileNotFoundException e) {
            System.err.println("  File not found: " + fileName);
            return "";
        }
        return content.toString();
    }

    @Override
    public String getDescription() { return "execute script from file"; }

    @Override
    public String getName() { return "execute_script"; }
}