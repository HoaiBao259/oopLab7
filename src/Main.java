import interfaceli.IOInterface;
import java.util.Locale;
import java.util.NoSuchElementException;
import model.Admin;
import model.Customer;
import model.Product;
import model.User;
import operation.AdminOperation;
import operation.CustomerListResult;
import operation.CustomerOperation;
import operation.OrderListResult;
import operation.OrderOperation;
import operation.ProductListResult;
import operation.ProductOperation;
import operation.UserOperation;

/**
 * Starts the application and connects menus to the operation classes.
 */
public class Main {
    private final IOInterface io = IOInterface.getInstance();

    private final UserOperation userOperation = UserOperation.getInstance();
    private final AdminOperation adminOperation = AdminOperation.getInstance();
    private final CustomerOperation customerOperation = CustomerOperation.getInstance();
    private final ProductOperation productOperation = ProductOperation.getInstance();
    private final OrderOperation orderOperation = OrderOperation.getInstance();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        try {
            productOperation.initializeProducts();
            adminOperation.registerAdmin();
        } catch (RuntimeException exception) {
            io.printErrorMessage("Startup", messageOf(exception));
            return;
        }

        io.printMessage("Welcome. Choose an option from the menu.");

        while (true) {
            try {
                io.mainMenu();
                String[] input = io.getUserInput("Choose 1, 2, or 3:", 2);

                switch (input[0]) {
                    case "1" -> login();
                    case "2" -> registerCustomer();
                    case "3" -> {
                        io.printMessage("Goodbye.");
                        return;
                    }
                    default -> io.printErrorMessage(
                            "Main menu", "Enter 1, 2, or 3.");
                }
            } catch (NoSuchElementException exception) {
                io.printMessage("Input ended. The application will close.");
                return;
            } catch (RuntimeException exception) {
                io.printErrorMessage("Main", messageOf(exception));
            }
        }
    }

    private void login() {
        String[] credentials =
                io.getUserInput("Enter username and password:", 2);

        User account = userOperation.login(credentials[0], credentials[1]);

        if (account == null) {
            io.printErrorMessage(
                    "Login", "The username or password is incorrect.");
            return;
        }

        if (account instanceof Admin admin) {
            io.printMessage("Administrator login successful.");
            runAdminMenu();
        } else if (account instanceof Customer customer) {
            io.printMessage("Customer login successful.");
            runCustomerMenu(customer);
        } else {
            io.printErrorMessage(
                    "Login", "This account has an unsupported role.");
        }
    }

    private void registerCustomer() {
        String username =
                io.getUserInput("Username (letters/underscores, at least 5):", 1)[0];
        String password =
                io.getUserInput("Password (at least 5 characters, with a letter and digit):", 1)[0];
        String email =
                io.getUserInput("Email:", 1)[0];
        String mobile =
                io.getUserInput("Mobile (10 digits, starting with 03 or 04):", 1)[0];

        if (!userOperation.validateUsername(username)) {
            io.printErrorMessage(
                    "Registration",
                    "Username must contain at least 5 letters or underscores.");
            return;
        }

        if (userOperation.checkUsernameExist(username)) {
            io.printErrorMessage(
                    "Registration", "That username is already in use.");
            return;
        }

        if (!userOperation.validatePassword(password)) {
            io.printErrorMessage(
                    "Registration",
                    "Password must contain at least 5 characters, a letter, and a digit.");
            return;
        }

        if (!customerOperation.validateEmail(email)) {
            io.printErrorMessage(
                    "Registration", "Enter a valid email address.");
            return;
        }

        if (!customerOperation.validateMobile(mobile)) {
            io.printErrorMessage(
                    "Registration",
                    "Mobile must contain 10 digits and start with 03 or 04.");
            return;
        }

        if (customerOperation.registerCustomer(
                username, password, email, mobile)) {
            io.printMessage("Customer account created successfully.");
        } else {
            io.printErrorMessage(
                    "Registration", "The customer account could not be created.");
        }
    }

    private void runAdminMenu() {
        while (true) {
            io.adminMenu();
            String option = io.getUserInput("Choose an option (1-8):", 1)[0];

            switch (option) {
                case "1" -> showProductsForAdmin();
                case "2" -> registerCustomer();
                case "3" -> showCustomers();
                case "4" -> showOrders(null, "Administrator");
                case "5" -> generateTestData();
                case "6" -> generateAllFigures();
                case "7" -> deleteAllData();
                case "8" -> {
                    io.printMessage("Administrator logged out.");
                    return;
                }
                default -> io.printErrorMessage(
                        "Admin menu", "Enter a number from 1 to 8.");
            }
        }
    }

    private void runCustomerMenu(Customer customer) {
        while (true) {
            io.customerMenu();
            String[] input =
                    io.getUserInput("Choose an option (1-6):", 2);

            switch (input[0]) {
                case "1" -> showProfile(customer);
                case "2" -> updateProfile(customer);
                case "3" -> browseProducts(customer, input[1]);
                case "4" -> showOrders(customer.getUserId(), "Customer");
                case "5" -> generateCustomerFigures(customer);
                case "6" -> {
                    io.printMessage("Customer logged out.");
                    return;
                }
                default -> io.printErrorMessage(
                        "Customer menu", "Enter a number from 1 to 6.");
            }
        }
    }

    private void showProfile(Customer customer) {
        io.printMessage("----- Customer profile -----");
        io.printMessage("ID: " + customer.getUserId());
        io.printMessage("Username: " + customer.getUserName());
        io.printMessage("Email: " + customer.getUserEmail());
        io.printMessage("Mobile: " + customer.getUserMobile());
        io.printMessage("Registered: " + customer.getUserRegisterTime());
    }

    private void updateProfile(Customer customer) {
        String attribute =
                io.getUserInput(
                        "Field to update (username/password/email/mobile):", 1)[0]
                        .toLowerCase(Locale.ROOT);
        String value =
                io.getUserInput("New value:", 1)[0];

        if (customerOperation.updateProfile(attribute, value, customer)) {
            io.printMessage("Profile updated successfully.");
        } else {
            io.printErrorMessage(
                    "Profile update",
                    "The field or value is invalid, or the username is already taken.");
        }
    }

    private void showProductsForAdmin() {
    int page = 1;

    while (true) {
        ProductListResult result = productOperation.getProductList(page);
        io.showList(
                "Administrator",
                "Products",
                result.getProducts(),
                result.getCurrentPage(),
                result.getTotalPages());

        String[] command = io.getUserInput(
                "Type next, previous, d <productId> (delete product), i (import catalog), or back:",
                2);
        String action = command[0].toLowerCase(Locale.ROOT);

        if (action.equals("back")) {
            return;
        } else if (action.equals("next")) {
            page = result.getCurrentPage() + 1;
        } else if (action.equals("previous")) {
            page = Math.max(1, result.getCurrentPage() - 1);
        } else if (action.equals("d")) {
            deleteRecord("product", command[1]);
        } else if (action.equals("i")) {
            importCatalog();
        } else {
            io.printErrorMessage(
                    "Product list",
                    "Enter next, previous, d <productId>, i, or back.");
        }
    }
}

    private void browseProducts(Customer customer, String initialKeyword) {
        String keyword = initialKeyword == null ? "" : initialKeyword.trim();
        int page = 1;

        while (true) {
            ProductListResult result = keyword.isEmpty()
                    ? productOperation.getProductList(page)
                    : productOperation.getProductListByKeyword(keyword, page);

            String heading = keyword.isEmpty()
                    ? "Products"
                    : "Products matching: " + keyword;

            io.showList(
                    "Customer",
                    heading,
                    result.getProducts(),
                    result.getCurrentPage(),
                    result.getTotalPages());

            String[] command = io.getUserInput(
                    "Enter a row number to order, buy <productId>, next, previous, search <word>, or back:",
                    2);

            String action = command[0].toLowerCase(Locale.ROOT);

            if (action.equals("back")) {
                    return;
            } else if (action.equals("next")) {
                    page = result.getCurrentPage() + 1;
            } else if (action.equals("previous")) {
                    page = Math.max(1, result.getCurrentPage() - 1);
            } else if (action.equals("search")) {
                if (command[1].isBlank()) {
                    io.printErrorMessage(
                "Product search", "Enter a keyword after search.");
                } else {
                    keyword = command[1];
                    page = 1;
             }
            } else if (action.equals("buy")) {
                purchase(customer, command[1]);
            } else {
                try {
                    int rowNumber = Integer.parseInt(action);

                    if (rowNumber < 1
                            || rowNumber > result.getProducts().size()) {
                        io.printErrorMessage(
                    "Product order",
                    "Enter a row number shown on the current page.");
                        continue;
                }

                Product selected = result.getProducts().get(rowNumber - 1);
                purchase(customer, selected.getProId());
                } catch (NumberFormatException exception) {
                    io.printErrorMessage(
                "Product list",
                "Enter a row number, buy <productId>, next, previous, search, or back.");
                }
            }               
        }
    }
    

    private void showCustomers() {
        int page = 1;

        while (true) {
            CustomerListResult result =
                    customerOperation.getCustomerList(page);

            io.showList(
                    "Administrator",
                    "Customers",
                    result.getCustomers(),
                    result.getCurrentPage(),
                    result.getTotalPages());

            String[] command =
        io.getUserInput("Type next, previous, d <customerId>, or back:", 2);
    String action = command[0].toLowerCase(Locale.ROOT);

            if (action.equals("back")) {
                return;
            } else if (action.equals("next")) {
                page = result.getCurrentPage() + 1;
            } else if (action.equals("previous")) {
                page = Math.max(1, result.getCurrentPage() - 1);
            } else if (action.equals("d")) {
                deleteRecord("customer", command[1]);
            } else {
                io.printErrorMessage(
            "Customer list",
            "Enter next, previous, d <customerId>, or back.");
            }
        }
    }

    private void showOrders(String customerId, String role) {
        int page = 1;

        while (true) {
            OrderListResult result = customerId == null
                    ? orderOperation.getOrderList(page)
                    : orderOperation.getOrderList(customerId, page);

            String listName = customerId == null
                    ? "Orders"
                    : "Order history";

            io.showList(
                    role,
                    listName,
                    result.getOrders(),
                    result.getCurrentPage(),
                    result.getTotalPages());

            String prompt = customerId == null
                ? "Type next, previous, d <orderId>, or back:"
                : "Type next, previous, or back:";
            String[] command = io.getUserInput(prompt, 2);
            String action = command[0].toLowerCase(Locale.ROOT);

            if (action.equals("back")) {
                    return;
            } else if (action.equals("next")) {
                    page = result.getCurrentPage() + 1;
            } else if (action.equals("previous")) {
                    page = Math.max(1, result.getCurrentPage() - 1);
            } else if (action.equals("d") && customerId == null) {
                    deleteRecord("order", command[1]);
            } else {
                    io.printErrorMessage(
                     "Order list",
                                 customerId == null
                        ? "Enter next, previous, d <orderId>, or back."
                        : "Enter next, previous, or back.");
            }
        }
    }


    private void deleteRecord(String type, String id) {
        if (id == null || id.isBlank()) {
            io.printErrorMessage("Delete", "Enter d followed by the record ID.");
            return;
        }

        boolean deleted = switch (type) {
            case "product" -> productOperation.deleteProduct(id);
            case "customer" -> customerOperation.deleteCustomer(id);
            case "order" -> orderOperation.deleteOrder(id);
            default -> false;
        };

        if (deleted) {
            io.printMessage("Deleted " + type + " " + id + ".");
        } else {
            io.printErrorMessage("Delete", "No matching " + type + " was found.");
        }
    }

    private void importCatalog() {
        try {
            productOperation.extractProductsFromFiles();
            io.printMessage("Catalog import finished. Reopen the product list to view it.");
        } catch (RuntimeException exception) {
            io.printErrorMessage("Catalog import", messageOf(exception));
        }
    }
    private void generateTestData() {
        orderOperation.generateTestOrderData();
        io.printMessage(
                "Test customers and orders were generated successfully.");
    }

    private void generateAllFigures() {
        productOperation.generateCategoryFigure();
        productOperation.generateDiscountFigure();
        productOperation.generateLikesCountFigure();
        productOperation.generateDiscountLikesCountFigure();
        orderOperation.generateAllCustomersConsumptionFigure();
        orderOperation.generateAllTop10BestSellersFigure();

        io.printMessage("Statistical figures were generated:");
        io.printMessage("product_categories.svg");
        io.printMessage("product_discounts.svg");
        io.printMessage("product_likes_by_category.svg");
        io.printMessage("product_discount_vs_likes.svg");
        io.printMessage("order_consumption_all.svg");
        io.printMessage("order_top_10_products.svg");
    }

    private void generateCustomerFigures(Customer customer) {
        orderOperation.generateSingleCustomerConsumptionFigure(
                customer.getUserId());
        orderOperation.generateAllCustomersConsumptionFigure();

        io.printMessage("Consumption figures were generated:");
        io.printMessage(
                "order_consumption_" + customer.getUserId() + ".svg");
        io.printMessage("order_consumption_all.svg");
    }

    private void deleteAllData() {
        String confirmation =
                io.getUserInput(
                        "This deletes all orders, customers, and products. Type DELETE to confirm:",
                        1)[0];

        if (!confirmation.equalsIgnoreCase("DELETE")) {
            io.printMessage("Deletion cancelled.");
            return;
        }

        orderOperation.deleteAllOrders();
        customerOperation.deleteAllCustomers();
        productOperation.deleteAllProducts();

        io.printMessage(
                "All orders, customer accounts, and products were deleted.");
        io.printMessage(
                "The administrator account was retained.");
    }

    private static String messageOf(RuntimeException exception) {
        return exception.getMessage() == null
                ? exception.getClass().getSimpleName()
                : exception.getMessage();
    }


    private void purchase(Customer customer, String productId) {
    if (productId == null || productId.isBlank()) {
        io.printErrorMessage("Purchase", "Enter buy followed by a product ID.");
        return;
    }

    Product product = productOperation.getProductById(productId);
    if (product == null) {
        io.printErrorMessage("Purchase", "No product with that ID was found.");
        return;
    }

    if (orderOperation.createAnOrder(customer.getUserId(), productId, null)) {
        io.printMessage("Order created for " + product.getProName() + ".");
    } else {
        io.printErrorMessage("Purchase", "The order could not be created.");
    }
}
}