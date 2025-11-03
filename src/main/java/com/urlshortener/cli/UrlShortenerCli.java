package com.urlshortener.cli;

import com.urlshortener.core.service.UrlShortenerService;
import com.urlshortener.core.service.UserService;
import com.urlshortener.core.repository.UrlRepository;
import com.urlshortener.core.repository.UserRepository;
import com.urlshortener.infrastructure.config.AppConfig;
import com.urlshortener.core.exception.UrlExpiredException;
import com.urlshortener.core.exception.UrlNotFoundException;

import java.awt.*;
import java.net.URI;
import java.util.Scanner;
import java.util.UUID;

/**
 * онсольный интерфейс для сервиса сокращения ссылок
 * редоставляет пользователю интуитивно понятный интерфейс для работы с системой
 */
public class UrlShortenerCli {
    private final UrlShortenerService urlService;
    private final UserService userService;
    private UUID currentUserId;
    private final Scanner scanner;
    
    /**
     * онструктор CLI интерфейса
     * @param urlService сервис для работы с URL
     * @param userService сервис для работы с пользователями
     */
    public UrlShortenerCli(UrlShortenerService urlService, UserService userService) {
        this.urlService = urlService;
        this.userService = userService;
        this.scanner = new Scanner(System.in);
        this.currentUserId = null;
    }
    
    /**
     * апускает главный цикл приложения
     */
    public void start() {
        printWelcomeMessage();
        initializeUser();
        
        while (true) {
            printMenu();
            String command = scanner.nextLine().trim();
            
            try {
                if (processCommand(command)) {
                    break;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                System.out.println();
            }
        }
        
        scanner.close();
    }
    
    /**
     * ыводит приветственное сообщение
     */
    private void printWelcomeMessage() {
        System.out.println("=== URL Shortener Service ===");
        System.out.println("Welcome to the advanced URL shortener!");
        System.out.println("Create short URLs with click limits and automatic expiration.");
        System.out.println();
    }
    
    /**
     * нициализирует пользовательскую сессию
     */
    private void initializeUser() {
        System.out.println("Initializing user session...");
        this.currentUserId = UUID.randomUUID();
        userService.getOrCreateUser(currentUserId);
        System.out.println("Your user ID: " + currentUserId);
        System.out.println("This ID will be used to manage your shortened URLs.");
        System.out.println();
    }
    
    /**
     * ыводит главное меню с доступными командами
     */
    private void printMenu() {
        System.out.println("Available commands:");
        System.out.println("  create <url>          - Create short URL");
        System.out.println("  open <short-code>     - Open short URL in browser");
        System.out.println("  stats <short-code>    - Show URL statistics");
        System.out.println("  limit <code> <limit>  - Update click limit");
        System.out.println("  delete <short-code>   - Delete short URL");
        System.out.println("  userid                - Show your user ID");
        System.out.println("  help                  - Show this help");
        System.out.println("  exit                  - Exit application");
        System.out.print("Enter command: ");
    }
    
    /**
     * брабатывает пользовательскую команду
     * @param command введенная команда
     * @return true если нужно завершить работу, false для продолжения
     */
    private boolean processCommand(String command) {
        if (command.isEmpty()) {
            return false;
        }
        
        String[] parts = command.split("\\s+", 3);
        String action = parts[0].toLowerCase();
        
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
                System.out.println("Thank you for using URL Shortener!");
                return true;
            default:
                System.out.println("Unknown command. Type 'help' for available commands.");
        }
        
        return false;
    }
    
    /**
     * брабатывает команду создания короткой ссылки
     * @param parts части команды
     */
    private void handleCreate(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: create <url>");
            return;
        }
        
        String originalUrl = parts[1];
        try {
            String shortUrl = urlService.createShortUrl(originalUrl, currentUserId);
            System.out.println("✅ Short URL created: " + shortUrl);
            System.out.println("This URL will expire in 24 hours and has a limit of 100 clicks.");
        } catch (Exception e) {
            System.out.println("❌ Failed to create short URL: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * брабатывает команду открытия короткой ссылки
     * @param parts части команды
     */
    private void handleOpen(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: open <short-code>");
            return;
        }
        
        String shortCode = extractShortCode(parts[1]);
        try {
            String originalUrl = urlService.getOriginalUrl(shortCode, currentUserId);
            
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(originalUrl));
                System.out.println("🌐 Opening: " + originalUrl);
            } else {
                System.out.println("⚠️ Cannot open browser automatically. Please visit: " + originalUrl);
            }
        } catch (UrlExpiredException e) {
            System.out.println("❌ This URL has expired or reached its click limit.");
        } catch (UrlNotFoundException e) {
            System.out.println("❌ URL not found or you don't have permission to access it.");
        } catch (Exception e) {
            System.out.println("❌ Failed to open URL: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * брабатывает команду просмотра статистики
     * @param parts части команды
     */
    private void handleStats(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: stats <short-code>");
            return;
        }
        
        String shortCode = extractShortCode(parts[1]);
        try {
            String stats = urlService.getUrlStats(shortCode, currentUserId);
            System.out.println("📊 URL Statistics:");
            System.out.println(stats);
        } catch (UrlNotFoundException e) {
            System.out.println("❌ URL not found or you don't have permission to access it.");
        }
        System.out.println();
    }
    
    /**
     * брабатывает команду изменения лимита переходов
     * @param parts части команды
     */
    private void handleLimit(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: limit <short-code> <new-limit>");
            return;
        }
        
        String shortCode = extractShortCode(parts[1]);
        try {
            int newLimit = Integer.parseInt(parts[2]);
            urlService.updateClickLimit(shortCode, currentUserId, newLimit);
            System.out.println("✅ Click limit updated to: " + newLimit);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid limit. Please provide a positive number.");
        } catch (UrlNotFoundException e) {
            System.out.println("❌ URL not found or you don't have permission to access it.");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * брабатывает команду удаления ссылки
     * @param parts части команды
     */
    private void handleDelete(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: delete <short-code>");
            return;
        }
        
        String shortCode = extractShortCode(parts[1]);
        try {
            urlService.deleteUrl(shortCode, currentUserId);
            System.out.println("✅ URL deleted successfully.");
        } catch (UrlNotFoundException e) {
            System.out.println("❌ URL not found or you don't have permission to access it.");
        }
        System.out.println();
    }
    
    /**
     * брабатывает команду показа идентификатора пользователя
     */
    private void handleUserId() {
        System.out.println("👤 Your User ID: " + currentUserId);
        System.out.println("Keep this ID safe to manage your URLs.");
        System.out.println();
    }
    
    /**
     * ыводит справку по командам
     */
    private void printHelp() {
        System.out.println();
        System.out.println("=== URL Shortener Help ===");
        System.out.println("This service allows you to:");
        System.out.println("• Create short URLs from long URLs");
        System.out.println("• Set click limits for your URLs");
        System.out.println("• Automatically expire URLs after 24 hours");
        System.out.println("• View statistics for your URLs");
        System.out.println("• Manage your URLs securely with User ID");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  create https://www.example.com/very/long/url");
        System.out.println("  open 3DZHeG");
        System.out.println("  stats 3DZHeG");
        System.out.println("  limit 3DZHeG 50");
        System.out.println("  delete 3DZHeG");
        System.out.println();
    }
    
    /**
     * звлекает короткий код из полной короткой ссылки
     * @param input ввод пользователя (код или полная ссылка)
     * @return короткий код
     */
    private String extractShortCode(String input) {
        if (input.contains("/")) {
            return input.substring(input.lastIndexOf("/") + 1);
        }
        return input;
    }
    
    /**
     * Точка входа в приложение
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        try {
            System.out.println("Starting URL Shortener Service...");
            
            AppConfig config = new AppConfig();
            UrlRepository urlRepository = new UrlRepository();
            UserRepository userRepository = new UserRepository();
            UserService userService = new UserService(userRepository);
            UrlShortenerService urlService = new UrlShortenerService(urlRepository, userService, config);
            
            UrlShortenerCli cli = new UrlShortenerCli(urlService, userService);
            cli.start();
            
        } catch (Exception e) {
            System.err.println("❌ Failed to start application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}