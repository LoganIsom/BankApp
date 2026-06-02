package com.bank.console;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * BankConsoleApp — Console front-end for the Bank REST API.
 *
 * Start the Spring Boot server first (mvn spring-boot:run), then run this class.
 * All data operations are delegated to http://localhost:8080 over HTTP.
 *
 * Mirrors the menu and UX of the standalone BankApp.java, but data persists
 * through the API rather than living in a local in-memory list.
 */
public class BankConsoleApp {

    private static final String BASE    = "http://localhost:8080/api";
    private static final HttpClient   HTTP    = HttpClient.newHttpClient();
    private static final ObjectMapper MAPPER  = new ObjectMapper();
    private static final Scanner      SCANNER = new Scanner(System.in);

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        checkApiAvailable();
        runMainMenu();
    }

    // ── Startup connectivity check ────────────────────────────────────────────
    private static void checkApiAvailable() {
        try {
            get("/customers");
            System.out.println("  Connected to Bank API at " + BASE);
        } catch (Exception e) {
            System.err.println("  Cannot reach Bank API at " + BASE);
            System.err.println("  Start the server first:  mvn spring-boot:run");
            System.exit(1);
        }
    }

    // ── Main menu loop ────────────────────────────────────────────────────────
    private static void runMainMenu() {
        while (true) {
            clearScreen();
            printHeader();
            System.out.println("  ┌─────────────────────────────────────┐");
            System.out.println("  │           MAIN MENU                 │");
            System.out.println("  ├─────────────────────────────────────┤");
            System.out.println("  │  1)  Create Account                 │");
            System.out.println("  │  2)  View All Accounts              │");
            System.out.println("  │  3)  Deposit                        │");
            System.out.println("  │  4)  Withdraw                       │");
            System.out.println("  │  5)  Transfer                       │");
            System.out.println("  │  6)  Close Account                  │");
            System.out.println("  │  7)  Exit                           │");
            System.out.println("  └─────────────────────────────────────┘");
            System.out.print("\n  Enter choice: ");

            String input = SCANNER.nextLine().trim();
            switch (input) {
                case "1": createAccount();   break;
                case "2": viewAllAccounts(); break;
                case "3": depositFunds();    break;
                case "4": withdrawFunds();   break;
                case "5": transferFunds();   break;
                case "6": closeAccount();    break;
                case "7":
                    System.out.println("\n  Thank you for banking with us. Goodbye!\n");
                    return;
                default:
                    System.out.println("\n  Invalid option. Please choose 1-7.");
                    pause();
            }
        }
    }

    // ── 1. CREATE account ─────────────────────────────────────────────────────
    private static void createAccount() {
        sectionHeader("CREATE ACCOUNT");
        try {
            System.out.print("  Customer ID (or ENTER to create new customer): ");
            String idInput = SCANNER.nextLine().trim();

            int customerId;
            if (idInput.isEmpty()) {
                System.out.print("  Full Name : ");
                String name = SCANNER.nextLine().trim();
                System.out.print("  Email     : ");
                String email = SCANNER.nextLine().trim();

                if (name.isEmpty() || email.isEmpty())
                    throw new IllegalArgumentException("Name and email are required.");

                Map<String, Object> body = new HashMap<>();
                body.put("name", name);
                body.put("email", email);
                JsonNode created = MAPPER.readTree(post("/customers", body));
                customerId = created.get("id").asInt();
                System.out.printf("%n  New customer created — ID: %d%n", customerId);

            } else {
                customerId = Integer.parseInt(idInput);
                try {
                    get("/customers/" + customerId);
                } catch (Exception e) {
                    System.out.println("  Customer ID " + customerId + " not found.");
                    pause();
                    return;
                }
            }

            System.out.println("\n  Account type:");
            System.out.println("    1) Savings");
            System.out.println("    2) Checking");
            System.out.print("  Choose: ");
            String typeChoice = SCANNER.nextLine().trim();

            String accountType;
            if ("1".equals(typeChoice))      accountType = "SAVINGS";
            else if ("2".equals(typeChoice)) accountType = "CHECKING";
            else {
                System.out.println("  Invalid account type.");
                pause();
                return;
            }

            System.out.print("  Initial Deposit Amount: $");
            double balance = parseAmount(SCANNER.nextLine().trim());

            Map<String, Object> body = new HashMap<>();
            body.put("customerId", customerId);
            body.put("accountType", accountType);
            body.put("balance", balance);
            JsonNode account = MAPPER.readTree(post("/accounts", body));

            System.out.printf("%n  Account %s (%s) created successfully.%n",
                    account.get("accountNumber").asText(),
                    account.get("accountType").asText());

        } catch (NumberFormatException e) {
            System.out.println("\n  Invalid number format.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  " + extractApiError(e.getMessage()));
        }
        pause();
    }

    // ── 2. VIEW all accounts ──────────────────────────────────────────────────
    private static void viewAllAccounts() {
        sectionHeader("ALL ACCOUNTS");
        try {
            JsonNode customers = MAPPER.readTree(get("/customers"));
            if (!customers.iterator().hasNext()) {
                System.out.println("  No customers found.");
            } else {
                for (JsonNode c : customers) {
                    System.out.printf("%n  Customer: %s  (ID: %d)%n",
                            c.get("name").asText(), c.get("id").asInt());
                    JsonNode accounts = c.get("accounts");
                    if (accounts == null || accounts.isEmpty()) {
                        System.out.println("    (no accounts)");
                    } else {
                        for (JsonNode a : accounts) {
                            System.out.printf("    [%s]  %-10s  $%,.2f%n",
                                    a.get("accountNumber").asText(),
                                    a.get("accountType").asText(),
                                    a.get("balance").asDouble());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("\n  " + extractApiError(e.getMessage()));
        }
        pause();
    }

    // ── 3. DEPOSIT ────────────────────────────────────────────────────────────
    private static void depositFunds() {
        sectionHeader("DEPOSIT");
        try {
            JsonNode account = promptForAccount();
            if (account == null) return;

            System.out.print("  Amount to deposit: $");
            double amount = parseAmount(SCANNER.nextLine().trim());

            Map<String, Object> body = new HashMap<>();
            body.put("amount", amount);
            JsonNode updated = MAPPER.readTree(
                    post("/accounts/" + account.get("id").asInt() + "/deposit", body));

            printReceipt("DEPOSIT", account, updated.get("balance").asDouble(), amount);

        } catch (NumberFormatException e) {
            System.out.println("\n  Invalid amount format.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  " + extractApiError(e.getMessage()));
        }
        pause();
    }

    // ── 4. WITHDRAW ───────────────────────────────────────────────────────────
    private static void withdrawFunds() {
        sectionHeader("WITHDRAW");
        try {
            JsonNode account = promptForAccount();
            if (account == null) return;

            System.out.print("  Amount to withdraw: $");
            double amount = parseAmount(SCANNER.nextLine().trim());

            Map<String, Object> body = new HashMap<>();
            body.put("amount", amount);
            JsonNode updated = MAPPER.readTree(
                    post("/accounts/" + account.get("id").asInt() + "/withdraw", body));

            printReceipt("WITHDRAWAL", account, updated.get("balance").asDouble(), amount);

        } catch (NumberFormatException e) {
            System.out.println("\n  Invalid amount format.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  " + extractApiError(e.getMessage()));
        }
        pause();
    }

    // ── 5. TRANSFER ───────────────────────────────────────────────────────────
    private static void transferFunds() {
        sectionHeader("TRANSFER");
        try {
            System.out.print("  Source Account Number     : ");
            String srcNum = SCANNER.nextLine().trim();
            JsonNode source = findAccountByNumber(srcNum);
            if (source == null) {
                System.out.println("  Source account not found.");
                pause();
                return;
            }

            System.out.print("  Destination Account Number: ");
            String dstNum = SCANNER.nextLine().trim();
            if (srcNum.equalsIgnoreCase(dstNum)) {
                System.out.println("  Source and destination cannot be the same account.");
                pause();
                return;
            }
            JsonNode destination = findAccountByNumber(dstNum);
            if (destination == null) {
                System.out.println("  Destination account not found.");
                pause();
                return;
            }

            System.out.print("  Transfer Amount: $");
            double amount = parseAmount(SCANNER.nextLine().trim());

            Map<String, Object> body = new HashMap<>();
            body.put("targetAccountId", destination.get("id").asInt());
            body.put("amount", amount);
            post("/accounts/" + source.get("id").asInt() + "/transfer", body);

            System.out.printf("%n  Transfer of $%,.2f complete.%n", amount);
            System.out.printf("  From: %s  ->  To: %s%n",
                    source.get("accountNumber").asText(),
                    destination.get("accountNumber").asText());

        } catch (NumberFormatException e) {
            System.out.println("\n  Invalid amount format.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  Transfer failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  " + extractApiError(e.getMessage()));
        }
        pause();
    }

    // ── 6. CLOSE account ──────────────────────────────────────────────────────
    private static void closeAccount() {
        sectionHeader("CLOSE ACCOUNT");
        try {
            System.out.print("  Account Number to close: ");
            String accNum = SCANNER.nextLine().trim();
            JsonNode account = findAccountByNumber(accNum);
            if (account == null) {
                System.out.println("  Account not found.");
                pause();
                return;
            }

            System.out.printf("%n  Found: %s (%s)  Balance: $%,.2f%n",
                    account.get("accountNumber").asText(),
                    account.get("accountType").asText(),
                    account.get("balance").asDouble());
            System.out.print("  Confirm close? (yes/no): ");
            String confirm = SCANNER.nextLine().trim();

            if (confirm.equalsIgnoreCase("yes")) {
                delete("/accounts/" + account.get("id").asInt());
                System.out.printf("%n  Account %s has been closed.%n", accNum);
            } else {
                System.out.println("  Operation cancelled.");
            }

        } catch (Exception e) {
            System.out.println("\n  " + extractApiError(e.getMessage()));
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HTTP helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static String get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) throw new RuntimeException(resp.body());
        return resp.body();
    }

    private static String post(String path, Object body) throws Exception {
        String json = MAPPER.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) throw new RuntimeException(resp.body());
        return resp.body();
    }

    private static void delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .DELETE()
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) throw new RuntimeException(resp.body());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Domain helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static JsonNode findAccountByNumber(String accNumber) throws Exception {
        JsonNode accounts = MAPPER.readTree(get("/accounts"));
        for (JsonNode a : accounts) {
            if (accNumber.equalsIgnoreCase(a.get("accountNumber").asText())) return a;
        }
        return null;
    }

    private static JsonNode promptForAccount() throws Exception {
        System.out.print("  Account Number: ");
        String num = SCANNER.nextLine().trim();
        JsonNode account = findAccountByNumber(num);
        if (account == null) {
            System.out.println("  Account not found.");
            pause();
        }
        return account;
    }

    private static String extractApiError(String responseBody) {
        if (responseBody == null) return "Unknown error.";
        try {
            JsonNode node = MAPPER.readTree(responseBody);
            if (node.has("message"))  return node.get("message").asText();
            if (node.has("messages")) return node.get("messages").toString();
        } catch (Exception ignored) {}
        return responseBody;
    }

    private static double parseAmount(String input) {
        double value = Double.parseDouble(input);
        if (value <= 0) throw new IllegalArgumentException("Amount must be positive.");
        return value;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static void printHeader() {
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║      FIRST NATIONAL BANK OF JAVA         ║");
        System.out.println("  ║       API-Connected Banking System        ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();
    }

    private static void sectionHeader(String title) {
        System.out.println();
        System.out.println("  ─────────────────────────────────────────");
        System.out.printf( "   %s%n", title);
        System.out.println("  ─────────────────────────────────────────");
    }

    private static void printReceipt(String type, JsonNode account,
                                     double newBalance, double amount) {
        double oldBalance = account.get("balance").asDouble();
        System.out.println();
        System.out.println("  ─── TRANSACTION RECEIPT ──────────────────");
        System.out.printf( "  Type    : %s%n", type);
        System.out.printf( "  Account : %s (%s)%n",
                account.get("accountNumber").asText(),
                account.get("accountType").asText());
        System.out.printf( "  Amount  : $%,.2f%n", amount);
        System.out.printf( "  Balance : $%,.2f  ->  $%,.2f%n", oldBalance, newBalance);
        System.out.println("  ──────────────────────────────────────────");
    }

    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void pause() {
        System.out.print("\n  Press ENTER to return to menu...");
        SCANNER.nextLine();
    }
}
