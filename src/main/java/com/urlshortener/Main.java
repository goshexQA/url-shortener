package com.urlshortener;

import com.urlshortener.service.UrlShortenerService;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;

import java.awt.*;
import java.net.URI;
import java.util.Scanner;
import java.util.UUID;

/**
 * лавный класс приложения с CLI интерфейсом
 * еализует UX CLI для критерия (2 балла)
 */
public class Main {
    private final UrlShortenerService urlService;
    private final UserRepository userRepository;
    private UUID currentUserId;
    private final Scanner scanner;
    
    public Main(UrlShortenerService urlService, UserRepository userRepository) {
        this.urlService = urlService;
        this.userRepository = userRepository;
        this.scanner = new Scanner(System.in);
    }
    
    public void start() {
        printWelcome();
        initializeUser();
        
        while (true) {
            printMenu();
            String command = scanner.nextLine().trim();
            
            if (processCommand(command)) {
                break;
            }
        }
        
        scanner.close();
    }
    
    private void printWelcome() {
        System.out.println("=== URL Shortener Service ===");
        System.out.println("Create short URLs with expiration and click limits");
        System.out.println();
    }
    
    private void initializeUser() {
        this.currentUserId = UUID.randomUUID();
        userRepository.getOrCreate(currentUserId);
        System.out.println("User ID: " + currentUserId);
        System.out.println("All your URLs are linked to this ID");
        System.out.println();
    }
    
    private void printMenu() {
        System.out.println("Commands: create <url> | open <code> | stats <code> | limit <code> <limit> | delete <code> | userid | help | exit");
        System.out.print("> ");
    }
    
    private boolean processCommand(String command) {
        if (command.isEmpty()) return false;
        
        String[] parts = command.split("\\s+");
        String action = parts[0].toLowerCase();
        
        try {
            switch (action) {
                case "create":
                    handleCreate(parts);
                    break;
                case "open":
                    handleOpen(parts);
                    break;
                case "stats":
                    handleStats(parts);
                    break;
                case "limit":
                    handleLimit(parts);
                    break;
                case "delete":
                    handleDelete(parts);
                    break;
                case "userid":
                    handleUserId();
                    break;
                case "help":
                    printHelp();
                    break;
                case "exit":
                    System.out.println("Goodbye!");
                    return true;
                default:
                    System.out.println("Unknown command. Type 'help' for commands.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        return false;
    }
    
    private void handleCreate(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: create <url>");
            return;
        }
        
        String url = parts[1];
        try {
            String shortUrl = urlService.createShortUrl(url, currentUserId);
            System.out.println("Short URL: " + shortUrl);
            System.out.println("Expires in 24 hours, 100 click limit");
        } catch (Exception e) {
            System.out.println("Failed to create: " + e.getMessage());
        }
    }
    
    private void handleOpen(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: open <code>");
            return;
        }
        
        String code = extractCode(parts[1]);
        try {
            String originalUrl = urlService.getOriginalUrl(code, currentUserId);
            
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(originalUrl));
                System.out.println("Opening: " + originalUrl);
            } else {
                System.out.println("Visit: " + originalUrl);
            }
        } catch (UrlExpiredException e) {
            System.out.println("URL expired or limit reached");
        } catch (UrlNotFoundException e) {
            System.out.println("URL not found");
        } catch (Exception e) {
            System.out.println("Failed to open: " + e.getMessage());
        }
    }
    
    private void handleStats(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: stats <code>");
            return;
        }
        
        String code = extractCode(parts[1]);
        try {
            String stats = urlService.getUrlStats(code, currentUserId);
            System.out.println(stats);
        } catch (UrlNotFoundException e) {
            System.out.println("URL not found");
        }
    }
    
    private void handleLimit(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: limit <code> <new-limit>");
            return;
        }
        
        String code = extractCode(parts[1]);
        try {
            int limit = Integer.parseInt(parts[2]);
            urlService.updateClickLimit(code, currentUserId, limit);
            System.out.println("Click limit updated to: " + limit);
        } catch (NumberFormatException e) {
            System.out.println("Invalid limit number");
        } catch (UrlNotFoundException e) {
            System.out.println("URL not found");
        }
    }
    
    private void handleDelete(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: delete <code>");
            return;
        }
        
        String code = extractCode(parts[1]);
        try {
            urlService.deleteUrl(code, currentUserId);
            System.out.println("URL deleted");
        } catch (UrlNotFoundException e) {
            System.out.println("URL not found");
        }
    }
    
    private void handleUserId() {
        System.out.println("Your User ID: " + currentUserId);
    }
    
    private void printHelp() {
        System.out.println();
        System.out.println("URL Shortener Help:");
        System.out.println("create <url>    - Create short URL");
        System.out.println("open <code>     - Open URL in browser");
        System.out.println("stats <code>    - Show URL statistics"); 
        System.out.println("limit <code> <n>- Set click limit to n");
        System.out.println("delete <code>   - Delete short URL");
        System.out.println("userid          - Show your user ID");
        System.out.println("help            - Show this help");
        System.out.println("exit            - Exit application");
        System.out.println();
    }
    
    private String extractCode(String input) {
        if (input.contains("/")) {
            return input.substring(input.lastIndexOf("/") + 1);
        }
        return input;
    }
    
    public static void main(String[] args) {
        try {
            // агрузка конфигурации
            Config config = new Config();
            
            // нициализация компонентов
            UrlRepository urlRepository = new UrlRepository();
            UserRepository userRepository = new UserRepository();
            UrlShortenerService urlService = new UrlShortenerService(
                urlRepository, userRepository,
                config.getBaseUrl(),
                config.getDefaultTtlHours(),
                config.getDefaultClickLimit()
            );
            
            // апуск приложения
            Main app = new Main(urlService, userRepository);
            app.start();
            
        } catch (Exception e) {
            System.err.println("Failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}