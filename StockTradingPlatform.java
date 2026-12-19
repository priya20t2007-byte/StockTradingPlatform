import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class StockTradingPlatform {

    static class Stock {
        String symbol;
        double price;

        Stock(String symbol, double price) {
            this.symbol = symbol;
            this.price = price;
        }
    }

    static class Investor {
        double startingBalance = 100000;
        double balance = startingBalance;

        Map<String, Integer> holdings = new LinkedHashMap<>();
        ArrayList<String> history = new ArrayList<>();

        void buy(Stock stock, int quantity) {
            double cost = stock.price * quantity;

            if (cost > balance) {
                System.out.println("Insufficient balance.");
                return;
            }

            balance -= cost;

            holdings.put(stock.symbol,
                holdings.getOrDefault(stock.symbol, 0) + quantity);

            System.out.println("Stock purchased successfully.");
        }

        void sell(Stock stock, int quantity) {
            int owned = holdings.getOrDefault(stock.symbol, 0);

            if (quantity > owned) {
                System.out.println("Not enough shares to sell.");
                return;
            }

            balance += stock.price * quantity;

            if (owned == quantity) {
                holdings.remove(stock.symbol);
            } else {
                holdings.put(stock.symbol, owned - quantity);
            }

            System.out.println("Stock sold successfully.");
        }

        double portfolioValue(Map<String, Stock> market) {
            double total = balance;

            for (String symbol : holdings.keySet()) {
                total += market.get(symbol).price * holdings.get(symbol);
            }

            return total;
        }

        void recordPerformance(Map<String, Stock> market, String event) {
            double value = portfolioValue(market);
            double profitLoss = value - startingBalance;

            history.add(String.format(
                "%s | Value: %.2f | Profit/Loss: %.2f",
                event, value, profitLoss
            ));
        }

        void displayPortfolio(Map<String, Stock> market) {
            System.out.println("\n===== PORTFOLIO =====");
            System.out.printf("Cash balance: %.2f%n", balance);

            if (holdings.isEmpty()) {
                System.out.println("No stocks owned.");
            }

            for (String symbol : holdings.keySet()) {
                int quantity = holdings.get(symbol);
                double value = market.get(symbol).price * quantity;

                System.out.printf(
                    "%s | Shares: %d | Value: %.2f%n",
                    symbol, quantity, value
                );
            }

            double total = portfolioValue(market);

            System.out.printf("Total portfolio value: %.2f%n", total);
            System.out.printf("Profit/Loss: %.2f%n",
                total - startingBalance);
        }
    }

    static int readNumber(Scanner input, String message) {
        while (true) {
            System.out.print(message);

            try {
                int number = Integer.parseInt(input.nextLine().trim());

                if (number > 0) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Ask for a valid whole number.
            }

            System.out.println("Enter a positive whole number.");
        }
    }

    static void displayMarket(Map<String, Stock> market) {
        System.out.println("\n===== STOCK MARKET =====");

        int number = 1;

        for (Stock stock : market.values()) {
            System.out.printf("%d. %s - %.2f%n",
                number++, stock.symbol, stock.price);
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Random random = new Random();

        Map<String, Stock> market = new LinkedHashMap<>();

        market.put("TECH", new Stock("TECH", 500));
        market.put("BANK", new Stock("BANK", 350));
        market.put("AUTO", new Stock("AUTO", 800));

        Investor investor = new Investor();
        investor.recordPerformance(market, "Start");

        while (true) {
            System.out.println("\n===== STOCK TRADING PLATFORM =====");
            System.out.println("1. View Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Update Market Prices");
            System.out.println("6. View Performance History");
            System.out.println("7. Exit");

            int choice = readNumber(input, "Enter choice: ");

            switch (choice) {
                case 1:
                    displayMarket(market);
                    break;

                case 2:
                case 3:
                    displayMarket(market);

                    int index = readNumber(input, "Select stock number: ");

                    if (index > market.size()) {
                        System.out.println("Invalid stock number.");
                        break;
                    }

                    Stock stock = new ArrayList<>(
                        market.values()).get(index - 1);

                    int quantity = readNumber(input, "Enter quantity: ");

                    if (choice == 2) {
                        stock.price = Math.round(stock.price * 100) / 100.0;
                        investor.buy(stock, quantity);
                    } else {
                        investor.sell(stock, quantity);
                    }

                    investor.recordPerformance(market, "Trade attempt");
                    break;

                case 4:
                    investor.displayPortfolio(market);
                    break;

                case 5:
                    for (Stock s : market.values()) {
                        double change = (random.nextDouble() * 0.10) - 0.05;

                        s.price = Math.max(0.01,
                            Math.round(s.price * (1 + change) * 100) / 100.0);
                    }

                    System.out.println("Market prices updated.");
                    displayMarket(market);
                    investor.recordPerformance(market, "Market update");
                    break;

                case 6:
                    System.out.println("\n===== PERFORMANCE HISTORY =====");

                    for (String entry : investor.history) {
                        System.out.println(entry);
                    }
                    break;

                case 7:
                    System.out.println("Thank you for using the platform.");
                    input.close();
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}