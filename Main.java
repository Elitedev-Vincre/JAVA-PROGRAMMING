import java.util.*;

class TaxCategory {
    private String name;
    private double taxRate;

    public TaxCategory(String name, double taxRate) {
        this.name = name;
        this.taxRate = taxRate;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public String getName() {
        return name;
    }
}

class Product {
    private int id;
    private String name;
    private double price;
    private int stock;
    private TaxCategory taxCategory;

    public Product(int id, String name, double price, int stock, TaxCategory taxCategory) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.taxCategory = taxCategory;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public TaxCategory getTaxCategory() { return taxCategory; }

    public void increaseStock(int qty) { stock += qty; }
    public boolean decreaseStock(int qty) {
        if (qty > stock) return false;
        stock -= qty;
        return true;
    }

    public void display() {
        System.out.printf("%d\t%s\t%.2f\t%d\t%s\n", id, name, price, stock, taxCategory.getName());
    }
}

class Supplier {
    private int id;
    private String name;

    public Supplier(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
}

class PurchaseOrderItem {
    Product product;
    int quantity;

    public PurchaseOrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public double getTotalCost() {
        return product.getPrice() * quantity;
    }
}

class PurchaseOrder {
    private Supplier supplier;
    private List<PurchaseOrderItem> items = new ArrayList<>();

    public PurchaseOrder(Supplier supplier) {
        this.supplier = supplier;
    }

    public void addItem(Product product, int qty) {
        items.add(new PurchaseOrderItem(product, qty));
        product.increaseStock(qty);
    }

    public void showReceipt() {
        System.out.println("Purchase from: " + supplier.getName());
        double total = 0;
        for (PurchaseOrderItem i : items) {
            double cost = i.getTotalCost();
            System.out.println(i.product.getName() + " x " + i.quantity + " = " + cost);
            total += cost;
        }
        System.out.println("Total Purchase Amount: " + total);
    }
}

class SaleItem {
    Product product;
    int quantity;

    public SaleItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public double getTotalPrice() {
        double subtotal = product.getPrice() * quantity;
        double tax = subtotal * (product.getTaxCategory().getTaxRate() / 100);
        return subtotal + tax;
    }
}

class Sale {
    private List<SaleItem> items = new ArrayList<>();

    public boolean addItem(Product product, int qty) {
        if (!product.decreaseStock(qty)) {
            System.out.println("Insufficient stock for " + product.getName());
            return false;
        }
        items.add(new SaleItem(product, qty));
        return true;
    }

    public void showBill() {
        double total = 0;
        System.out.println("\n--- Sale Bill ---");
        for (SaleItem s : items) {
            double price = s.getTotalPrice();
            System.out.println(s.product.getName() + " x " + s.quantity + " = " + price);
            total += price;
        }
        System.out.println("Total Sale Amount: " + total);
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);
    static List<Product> products = new ArrayList<>();
    static List<Supplier> suppliers = new ArrayList<>();

    public static void main(String[] args) {
        TaxCategory general = new TaxCategory("General", 5);
        int choice;

        do {
            System.out.println("\n--- Retail POS Menu ---");
            System.out.println("1. Add Product");
            System.out.println("2. Add Supplier");
            System.out.println("3. Create Purchase Order");
            System.out.println("4. Make Sale");
            System.out.println("5. Display Inventory");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> addProduct(general);
                case 2 -> addSupplier();
                case 3 -> createPurchase();
                case 4 -> makeSale();
                case 5 -> displayInventory();
                case 6 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid Choice!");
            }
        } while (choice != 6);
    }

    static void addProduct(TaxCategory tax) {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Stock: ");
        int stock = sc.nextInt();
        products.add(new Product(id, name, price, stock, tax));
        System.out.println("Product added successfully!");
    }

    static void addSupplier() {
        System.out.print("Enter Supplier ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Supplier Name: ");
        String name = sc.nextLine();
        suppliers.add(new Supplier(id, name));
        System.out.println("Supplier added successfully!");
    }

    static void createPurchase() {
        if (suppliers.isEmpty()) {
            System.out.println("Add suppliers first!");
            return;
        }
        Supplier s = suppliers.get(0); // For simplicity
        PurchaseOrder po = new PurchaseOrder(s);
        System.out.print("Enter Product ID to purchase: ");
        int pid = sc.nextInt();
        Product p = findProduct(pid);
        if (p == null) {
            System.out.println("Product not found!");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();
        po.addItem(p, qty);
        po.showReceipt();
    }

    static void makeSale() {
        Sale sale = new Sale();
        System.out.print("Enter Product ID to sell: ");
        int pid = sc.nextInt();
        Product p = findProduct(pid);
        if (p == null) {
            System.out.println("Product not found!");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();
        if (sale.addItem(p, qty))
            sale.showBill();
    }

    static void displayInventory() {
        System.out.println("\n--- Inventory ---");
        System.out.println("ID\tName\tPrice\tStock\tTax");
        for (Product p : products)
            p.display();
    }

    static Product findProduct(int id) {
        for (Product p : products)
            if (p.getId() == id)
                return p;
        return null;
    }
}
