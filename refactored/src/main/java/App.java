import java.io.Console;
import java.util.Scanner;
import java.util.List;
import features.console.HiddenPasswordInput;
import features.console.menu.LoginMenu;
import features.console.product.ProductCategoryRegistry;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.CameraCategoryDefinition;
import features.userAuth.User;
import features.productManagement.Camera;
import features.productManagement.Computer;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import features.utilityClasses.PasswordInput;

public class App {
    public static void main(String[] args) {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));
        // The only reader of the keyboard: every menu receives this scanner.
        Scanner input = new Scanner(System.in);
        Collection<User> usersDataBase = new Collection<User>();
        Collection<Product> productsDataBase = new Collection<Product>();
        productsDataBase
                .addCollectable(new Computer("asus-124", "dummu description", 25, 10, 1500, "i5", "gtx1050", "16gb"));
        productsDataBase
                .addCollectable(new Computer("lenovo-FF16", "dummu description", 50, 25, 2000, "i7", "gtx1070", "8gb"));
        productsDataBase
                .addCollectable(new Computer("acer-210", "dummu description", 0, 5, 3200, "i9", "rtx4060", "16gb"));
        productsDataBase
                .addCollectable(new Computer("asus-125", "dummu description", 0, 20, 1820, "i5", "gtx", "16gb"));
        productsDataBase.addCollectable(new Camera("canon-911", "dummu description", 25, 10, 4700, "Canon", "x9mm"));
        productsDataBase.addCollectable(new Camera("nikon-911", "dummu description", 0, 10, 4700, "Nikon", "x1.5mm"));

        // No console when the input is piped or redirected: passwords are then read like any other line.
        Console console = System.console();
        PasswordInput passwords = (console != null) ? new HiddenPasswordInput(console) : () -> input.nextLine();

        new LoginMenu(usersDataBase, productsDataBase, categories, input, passwords).run();
    }
}
