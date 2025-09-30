import java.io.*;
import java.util.*;

// Abstract base class for books/magazines
abstract class LibraryItem implements Serializable {
    private String id, title;
    private boolean isIssued;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
        this.isIssued = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public boolean isIssued() { return isIssued; }

    public void issue() { isIssued = true; }
    public void returnItem() { isIssued = false; }

    public abstract String getType();

    @Override
    public String toString() {
        return "[" + getType() + "] ID: " + id + ", Title: " + title + ", Status: " + (isIssued ? "Issued" : "Available");
    }
}

// Book class
class Book extends LibraryItem {
    public Book(String id, String title) {
        super(id, title);
    }

    @Override
    public String getType() {
        return "Book";
    }
}

// Magazine class
class Magazine extends LibraryItem {
    public Magazine(String id, String title) {
        super(id, title);
    }

    @Override
    public String getType() {
        return "Magazine";
    }
}

// Library management class
class Library {
    private List<LibraryItem> items;
    private static final String FILE_NAME = "library_data.ser";

    public Library() {
        items = loadItems();
    }

    public void addItem(LibraryItem item) {
        items.add(item);
        saveItems();
    }

    public void issueItem(String id) {
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id)) {
                if (!item.isIssued()) {
                    item.issue();
                    System.out.println("Item issued successfully.");
                } else {
                    System.out.println("Item is already issued.");
                }
                saveItems();
                return;
            }
        }
        System.out.println("Item not found.");
    }

    public void returnItem(String id) {
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id)) {
                if (item.isIssued()) {
                    item.returnItem();
                    System.out.println("Item returned successfully.");
                } else {
                    System.out.println("Item is not issued.");
                }
                saveItems();
                return;
            }
        }
        System.out.println("Item not found.");
    }

    public void searchItem(String keyword) {
        for (LibraryItem item : items) {
            if (item.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.println(item);
            }
        }
    }

    public void viewItemsByType(String type) {
        for (LibraryItem item : items) {
            if (item.getType().equalsIgnoreCase(type)) {
                System.out.println(item);
            }
        }
    }

    private void saveItems() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(items);
        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }

    @SuppressWarnings("unchecked")
    private List<LibraryItem> loadItems() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (List<LibraryItem>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }
}

// Main class with menu
public class LibraryManagementSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Library library = new Library();
        int choice;

        do {
            System.out.println("\n====== Library Menu ======");
            System.out.println("1. Add Book");
            System.out.println("2. Add Magazine");
            System.out.println("3. Issue Item");
            System.out.println("4. Return Item");
            System.out.println("5. Search Item");
            System.out.println("6. View Books");
            System.out.println("7. View Magazines");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt(); sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter Book ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter Book Title: ");
                    String title = sc.nextLine();
                    library.addItem(new Book(id, title));
                    System.out.println("Book added.");
                }
                case 2 -> {
                    System.out.print("Enter Magazine ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter Magazine Title: ");
                    String title = sc.nextLine();
                    library.addItem(new Magazine(id, title));
                    System.out.println("Magazine added.");
                }
                case 3 -> {
                    System.out.print("Enter Item ID to issue: ");
                    String id = sc.nextLine();
                    library.issueItem(id);
                }
                case 4 -> {
                    System.out.print("Enter Item ID to return: ");
                    String id = sc.nextLine();
                    library.returnItem(id);
                }
                case 5 -> {
                    System.out.print("Enter keyword to search: ");
                    String keyword = sc.nextLine();
                    library.searchItem(keyword);
                }
                case 6 -> {
                    System.out.println("\n--- All Books ---");
                    library.viewItemsByType("Book");
                }
                case 7 -> {
                    System.out.println("\n--- All Magazines ---");
                    library.viewItemsByType("Magazine");
                }
                case 0 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);

        sc.close();
    }
}
