package interfaceli;
import java.util.List;
import java.util.Scanner;
import model.Customer;
import model.Order;
import model.Product;
import java.util.Arrays;
/**
 * Handles console input and output for the application.
 */
public final class IOInterface {
    private static final IOInterface INSTANCE = new IOInterface();

    private final Scanner scanner;

    private IOInterface() {
        scanner = new Scanner(System.in);
    }

    /**
     * Returns the single IOInterface instance.
     *
     * @return the shared IOInterface instance
     */
    public static IOInterface getInstance() {
        return INSTANCE;
    }

    /**
     * Prints a prompt and reads a fixed number of whitespace-separated arguments.
     * Extra arguments are ignored and missing arguments are returned as empty strings.
     *
     * @param message prompt to display
     * @param numOfArgs number of arguments expected
     * @return an array containing exactly numOfArgs elements
     */
    public String[] getUserInput(String message, int numOfArgs) {
        if (numOfArgs < 0) {
            throw new IllegalArgumentException("numOfArgs cannot be negative.");
        }

        System.out.print(message == null ? "" : message);
        System.out.print(" ");

        String line = scanner.nextLine().trim();
        String[] result = new String[numOfArgs];
        Arrays.fill(result, "");

        if (line.isEmpty()) {
            return result;
        }

        String[] tokens = line.split("\\s+");
        int count = Math.min(tokens.length, numOfArgs);

        for (int i = 0; i < count; i++) {
            result[i] = tokens[i];
        }

        return result;
    }

    /** Displays the login, registration, and quit options. */
    public void mainMenu() {
        System.out.println();
        System.out.println("========== Online Shopping ==========");
        System.out.println("1. Login");
        System.out.println("2. Register customer");
        System.out.println("3. Quit");
        System.out.println("The administrator account cannot be registered here.");
    }

    /** Displays the administrator menu. */
    public void adminMenu() {
        System.out.println();
        System.out.println("============= Admin Menu =============");
        System.out.println("1. Show products");
        System.out.println("2. Add customer");
        System.out.println("3. Show customers");
        System.out.println("4. Show orders");
        System.out.println("5. Generate test data");
        System.out.println("6. Generate all statistical figures");
        System.out.println("7. Delete all data");
        System.out.println("8. Logout");
    }

    /** Displays the customer menu. */
    public void customerMenu() {
        System.out.println();
        System.out.println("============ Customer Menu ============");
        System.out.println("1. Show profile");
        System.out.println("2. Update profile");
        System.out.println("3. Show products (optionally enter: 3 keyword)");
        System.out.println("4. Show order history");
        System.out.println("5. Generate consumption figures");
        System.out.println("6. Logout");
    }

    /**
     * Displays a page of customer, product, or order objects.
     *
     * @param userRole role of the current user
     * @param listType name of the displayed list
     * @param objectList objects on the current page
     * @param pageNumber current one-based page number
     * @param totalPages total number of pages
     */
    public void showList(
            String userRole,
            String listType,
            List<?> objectList,
            int pageNumber,
            int totalPages) {

        System.out.printf("%n=== %s: %s ===%n", userRole, listType);

        if (objectList == null || objectList.isEmpty()) {
            System.out.println("No items found.");
        } else {
            for (int i = 0; i < objectList.size(); i++) {
                System.out.printf("%d. ", i + 1);
                printListItem(objectList.get(i));
            }
        }

        System.out.printf("Page %d / %d%n", pageNumber, totalPages);
    }

    private void printListItem(Object item) {
        if (item instanceof Customer customer) {
            // Do not display the saved password field in customer lists.
            System.out.printf(
                    "ID=%s | Username=%s | Email=%s | Mobile=%s%n",
                    customer.getUserId(),
                    customer.getUserName(),
                    customer.getUserEmail(),
                    customer.getUserMobile());
        } else if (item instanceof Product product) {
            System.out.printf(
                    "ID=%s | Name=%s | Model=%s | Category=%s | Price=%.2f | Discount=%.1f%% | Likes=%d%n",
                    product.getProId(),
                    product.getProName(),
                    product.getProModel(),
                    product.getProCategory(),
                    product.getProCurrentPrice(),
                    product.getProDiscount(),
                    product.getProLikesCount());
        } else if (item instanceof Order order) {
            System.out.printf(
                    "Order ID=%s | Customer ID=%s | Product ID=%s | Time=%s%n",
                    order.getOrderId(),
                    order.getUserId(),
                    order.getProId(),
                    order.getOrderTime());
        } else {
            printObject(item);
        }
    }

    /**
     * Prints an error and identifies its source.
     *
     * @param errorSource component where the error occurred
     * @param errorMessage explanation of the error
     */
    public void printErrorMessage(String errorSource, String errorMessage) {
        System.out.printf(
                "[ERROR] %s: %s%n",
                errorSource == null ? "Application" : errorSource,
                errorMessage == null ? "Unknown error." : errorMessage);
    }

    /**
     * Prints a regular message.
     *
     * @param message message to display
     */
    public void printMessage(String message) {
        System.out.println(message == null ? "" : message);
    }

    /**
     * Prints an object using its toString() method.
     *
     * @param targetObject object to display
     */
    public void printObject(Object targetObject) {
        System.out.println(targetObject == null ? "null" : targetObject.toString());
    }
}