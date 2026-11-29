
import java.io.UncheckedIOException;

import interfaceli.IOInterface;
import operation.AdminOperation;
import operation.ProductOperation;

/** Starts the e-commerce application and reports startup failures clearly. */
public class Main {
    private Main() {}

    /** Initializes the saved data and starts the console menus. */
    public static void main(String[] args) {
        IOInterface io = IOInterface.getInstance();
        try {
            AdminOperation.getInstance().registerAdmin();
            ProductOperation.getInstance().initializeProducts();
            io.mainMenu();
        } catch (UncheckedIOException exception) {
            io.printErrorMessage("Main", "Could not access application data: " + exception.getMessage());
        } catch (RuntimeException exception) {
            io.printErrorMessage("Main", "The application could not start: " + exception.getMessage());
        }
    }
}
