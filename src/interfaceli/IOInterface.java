package interfaceli;
import java.util.List;
import java.util.Scanner;

import model.Admin;
import model.Customer;
import model.Order;
import model.Product;
import model.User;
import operation.CustomerListResult;
import operation.CustomerOperation;
import operation.OrderListResult;
import operation.OrderOperation;
import operation.ProductListResult;
import operation.ProductOperation;
import operation.UserOperation;

/** Owns console input and output for the e-commerce application. */
public final class IOInterface {
    private static final IOInterface INSTANCE = new IOInterface();
    private final Scanner scanner = new Scanner(System.in);
    private User currentUser;
    private boolean inputClosed;

    private IOInterface() {}

    /** @return the shared console interface */
    public static IOInterface getInstance() {
        return INSTANCE;
    }

    /**
     * Prints a prompt and returns up to the requested number of whitespace-separated arguments.
     * Missing arguments are returned as empty strings.
     * @param message prompt to display
     * @param numOfArgs maximum number of arguments to return
     * @return an array with exactly {@code numOfArgs} entries
     */
    public String[] getUserInput(String message, int numOfArgs) {
        String[] result = new String[Math.max(0, numOfArgs)];
        if (!message.isEmpty()) {
            System.out.print(message);
        }
        if (inputClosed || !scanner.hasNextLine()) {
            inputClosed = true;
            return result;
        }

        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return result;
        }
        String[] supplied = line.split("\\s+");
        for (int i = 0; i < Math.min(result.length, supplied.length); i++) {
            result[i] = supplied[i];
        }
        return result;
    }

    /** Displays the login, customer registration, and quit choices. */
    public void mainMenu() {
        while (!inputClosed) {
            printMessage("\n=== E-Commerce ===\n1. Login\n2. Register customer\n3. Quit");
            String[] input = getUserInput("Choose an option: ", 1);
            if (inputClosed) {
                break;
            }
            switch (input[0]) {
                case "1" -> login();
                case "2" -> registerCustomer();
                case "3" -> {
                    printMessage("Goodbye.");
                    return;
                }
                default -> printErrorMessage("Main menu", "Choose 1, 2, or 3.");
            }
        }
    }

    /** Displays and handles the administrator menu until logout or end of input. */
    public void adminMenu() {
        while (!inputClosed && currentUser instanceof Admin) {
            printMessage("\n=== Administrator Menu ===\n"
                    + "1. Show products\n2. Add customers\n3. Show customers\n4. Show orders\n"
                    + "5. Generate test data\n6. Generate all statistical figures\n"
                    + "7. Delete all data\n8. Logout");
            String[] input = getUserInput("Choose an option: ", 1);
            if (inputClosed) {
                return;
            }
            try {
                switch (input[0]) {
                    case "1" -> showAdminProducts();
                    case "2" -> addCustomer();
                    case "3" -> showCustomerPages();
                    case "4" -> showOrderPages(null);
                    case "5" -> generateTestData();
                    case "6" -> generateAllFigures();
                    case "7" -> deleteAllData();
                    case "8" -> logout();
                    default -> printErrorMessage("Administrator menu", "Choose a number from 1 to 8.");
                }
            } catch (RuntimeException exception) {
                printErrorMessage("Administrator menu", readableMessage(exception));
            }
        }
    }

    /** Displays and handles the customer menu until logout or end of input. */
    public void customerMenu() {
        while (!inputClosed && currentUser instanceof Customer customer) {
            printMessage("\n=== Customer Menu ===\n"
                    + "1. Show profile\n2. Update profile\n3. Show products [optional keyword]\n"
                    + "4. Show order history\n5. Generate consumption figure\n6. Logout");
            String[] input = getUserInput("Choose an option: ", 2);
            if (inputClosed) {
                return;
            }
            try {
                switch (input[0]) {
                    case "1" -> showProfile(customer);
                    case "2" -> updateProfile(customer);
                    case "3" -> showProductPages(input[1]);
                    case "4" -> showOrderPages(customer.getUserId());
                    case "5" -> generateCustomerFigure(customer);
                    case "6" -> logout();
                    default -> printErrorMessage("Customer menu", "Choose a number from 1 to 6.");
                }
            } catch (RuntimeException exception) {
                printErrorMessage("Customer menu", readableMessage(exception));
            }
        }
    }

    /** Prints a page of customers, products, or orders and its pagination position. */
    public void showList(String userRole, String listType, List<?> objectList,
                         int pageNumber, int totalPages) {
        String normalized = listType == null ? "" : listType.toLowerCase();
        printMessage("\n" + titleCase(normalized) + " — page " + pageNumber + " of " + totalPages);
        if (objectList == null || objectList.isEmpty()) {
            printMessage("No " + (normalized.isEmpty() ? "records" : normalized) + " found.");
            return;
        }
        int row = Math.max(0, pageNumber - 1) * 10 + 1;
        for (Object item : objectList) {
            if (item instanceof Product product) {
                printMessage(String.format("%3d | %-8s | %-14s | %-16s | %-34s | %9.2f | %5.1f%% | %d",
                        row++, product.getProId(), product.getProModel(), product.getProCategory(),
                        shorten(product.getProName(), 34), product.getProCurrentPrice(),
                        product.getProDiscount(), product.getProLikesCount()));
            } else if (item instanceof Customer customer) {
                printMessage(String.format("%3d | %-12s | %-20s | %-30s | %-10s | %s",
                        row++, customer.getUserId(), customer.getUserName(), customer.getUserEmail(),
                        customer.getUserMobile(), customer.getUserRegisterTime()));
            } else if (item instanceof Order order) {
                printMessage(String.format("%3d | %-8s | %-12s | %-8s | %s", row++, order.getOrderId(),
                        order.getUserId(), order.getProId(), order.getOrderTime()));
            } else {
                printMessage(row++ + " | " + String.valueOf(item));
            }
        }
    }

    /** Prints an error with the operation that reported it. */
    public void printErrorMessage(String errorSource, String errorMessage) {
        System.err.println("[" + safe(errorSource) + "] " + safe(errorMessage));
    }

    /** Prints one line of application output. */
    public void printMessage(String message) {
        System.out.println(message == null ? "" : message);
    }

    /** Prints a model or other supplied object. */
    public void printObject(Object targetObject) {
        printMessage(String.valueOf(targetObject));
    }

    private void login() {
        String[] input = getUserInput("Enter username and password: ", 2);
        if (inputClosed) {
            return;
        }
        User account = UserOperation.getInstance().login(input[0], input[1]);
        if (account instanceof Admin) {
            currentUser = account;
            adminMenu();
        } else if (account instanceof Customer) {
            currentUser = account;
            customerMenu();
        } else {
            printErrorMessage("Login", "Invalid username or password.");
        }
    }

    private void registerCustomer() {
        String userName = singleInput("Username (5 or more letters/underscores): ");
        if (inputClosed) return;
        String password = singleInput("Password (5+ characters, including a letter and digit): ");
        if (inputClosed) return;
        String email = singleInput("Email address: ");
        if (inputClosed) return;
        String mobile = singleInput("Mobile (10 digits starting 03 or 04): ");
        if (inputClosed) return;
        if (CustomerOperation.getInstance().registerCustomer(userName, password, email, mobile)) {
            printMessage("Customer account registered. You can now log in.");
        } else {
            printErrorMessage("Registration", "Registration failed. Check each field and ensure the username is unique.");
        }
    }

    private void showProfile(Customer customer) {
        printMessage("Customer profile\n"
                + "ID: " + customer.getUserId() + "\n"
                + "Username: " + customer.getUserName() + "\n"
                + "Email: " + customer.getUserEmail() + "\n"
                + "Mobile: " + customer.getUserMobile() + "\n"
                + "Registered: " + customer.getUserRegisterTime());
    }

    private void updateProfile(Customer customer) {
        String[] input = getUserInput("Enter field and new value (username/password/email/mobile): ", 2);
        if (inputClosed) return;
        if (CustomerOperation.getInstance().updateProfile(input[0], input[1], customer)) {
            printMessage("Profile updated.");
        } else {
            printErrorMessage("Profile update", "Update failed. Check the field, format, and username uniqueness.");
        }
    }

    private void showAdminProducts() {
        String keyword = singleInput("Optional product-name keyword (press Enter for all): ");
        if (!inputClosed) showProductPages(keyword);
    }

    private void showProductPages(String keyword) {
        int page = 1;
        ProductOperation products = ProductOperation.getInstance();
        while (!inputClosed) {
            ProductListResult result = keyword == null || keyword.isBlank()
                    ? products.getProductList(page)
                    : products.getProductListByKeyword(keyword, page);
            showProductHeader();
            showList(currentUser == null ? "" : currentUser.getUserRole(), "products",
                    result.getProducts(), result.getCurrentPage(), result.getTotalPages());
            if (!movePage(result.getCurrentPage(), result.getTotalPages(), "product")) return;
            page = nextRequestedPage;
        }
    }

    private void showCustomerPages() {
        int page = 1;
        CustomerOperation customers = CustomerOperation.getInstance();
        while (!inputClosed) {
            CustomerListResult result = customers.getCustomerList(page);
            printMessage("Row | Customer ID  | Username             | Email                          | Mobile     | Registered");
            showList("admin", "customers", result.getCustomers(), result.getCurrentPage(), result.getTotalPages());
            if (!movePage(result.getCurrentPage(), result.getTotalPages(), "customer")) return;
            page = nextRequestedPage;
        }
    }

    private void showOrderPages(String customerId) {
        int page = 1;
        OrderOperation orders = OrderOperation.getInstance();
        while (!inputClosed) {
            OrderListResult result = orders.getOrderList(customerId, page);
            printMessage("Row | Order ID | Customer ID  | Product  | Ordered at");
            showList(currentUser == null ? "" : currentUser.getUserRole(), "orders",
                    result.getOrders(), result.getCurrentPage(), result.getTotalPages());
            if (!movePage(result.getCurrentPage(), result.getTotalPages(), "order")) return;
            page = nextRequestedPage;
        }
    }

    private int nextRequestedPage;

    private boolean movePage(int currentPage, int totalPages, String listName) {
        if (totalPages == 0) return false;
        String command = singleInput("Enter next, prev, a page number, or back: ");
        if (inputClosed || command == null || command.equalsIgnoreCase("back")) return false;
        if (command.equalsIgnoreCase("next")) {
            nextRequestedPage = Math.min(currentPage + 1, totalPages);
            return true;
        }
        if (command.equalsIgnoreCase("prev")) {
            nextRequestedPage = Math.max(1, currentPage - 1);
            return true;
        }
        try {
            nextRequestedPage = Math.max(1, Math.min(Integer.parseInt(command), totalPages));
            return true;
        } catch (NumberFormatException exception) {
            printErrorMessage("Pagination", "Enter next, prev, back, or a page number for the " + listName + " list.");
            nextRequestedPage = currentPage;
            return true;
        }
    }

    private void addCustomer() {
        String[] input = getUserInput("Enter username password email mobile: ", 4);
        if (inputClosed) return;
        if (CustomerOperation.getInstance().registerCustomer(input[0], input[1], input[2], input[3])) {
            printMessage("Customer account added.");
        } else {
            printErrorMessage("Add customer", "Could not add customer. Check field formats and username uniqueness.");
        }
    }

    private void generateTestData() {
        try {
            OrderOperation.getInstance().generateTestOrderData();
            printMessage("Generated test customers and orders.");
        } catch (IllegalStateException exception) {
            printErrorMessage("Test data", readableMessage(exception));
        }
    }

    private void generateAllFigures() {
        ProductOperation products = ProductOperation.getInstance();
        OrderOperation orders = OrderOperation.getInstance();
        products.generateCategoryFigure();
        products.generateDiscountFigure();
        products.generateLikesCountFigure();
        products.generateDiscountLikesCountFigure();
        orders.generateAllCustomersConsumptionFigure();
        orders.generateAllTop10BestSellersFigure();
        printMessage("Figures saved in data/figure.");
    }

    private void generateCustomerFigure(Customer customer) {
        OrderOperation.getInstance().generateSingleCustomerConsumptionFigure(customer.getUserId());
        printMessage("Your monthly consumption figure was saved in data/figure.");
    }

    private void deleteAllData() {
        String confirmation = singleInput("Type yes to remove all customers, products, and orders: ");
        if (inputClosed) return;
        if (!"yes".equalsIgnoreCase(confirmation)) {
            printMessage("Delete cancelled.");
            return;
        }
        OrderOperation.getInstance().deleteAllOrders();
        CustomerOperation.getInstance().deleteAllCustomers();
        ProductOperation.getInstance().deleteAllProducts();
        printMessage("All customer, product, and order records were removed. The administrator remains.");
    }

    private void logout() {
        currentUser = null;
        printMessage("Logged out.");
    }

    private String singleInput(String message) {
        return getUserInput(message, 1)[0];
    }

    private void showProductHeader() {
        printMessage("Row | ID       | Model          | Category         | Product name                       | Price     | Discount | Likes");
    }

    private static String readableMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "Operation failed." : message;
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "Application" : value;
    }

    private static String shorten(String value, int limit) {
        if (value == null || value.length() <= limit) return value == null ? "" : value;
        return value.substring(0, Math.max(0, limit - 3)) + "...";
    }

    private static String titleCase(String value) {
        if (value.isEmpty()) return "List";
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
