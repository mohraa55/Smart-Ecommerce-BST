import java.util.Scanner;


public class Main {

    static Scanner sc = new Scanner(System.in);
    static StoreService store = new StoreService();



    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== SMART E-COMMERCE STORE =====");
            System.out.println("1) Admin");
            System.out.println("2) Customer");
            System.out.println("0) Exit");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> adminMenu();
                case 2 -> customerMenu();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    static void adminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("----- ADMIN MENU -----");
            System.out.println("1) Add product");
            System.out.println("2) Remove product");
            System.out.println("3) Update product price");
            System.out.println("4) Update product stock");
            System.out.println("5) Display tree");
            System.out.println("6) Tree statistics");
            System.out.println("7) Process next order");
            System.out.println("8) Dashboard");
            System.out.println("9) Display hash table");
            System.out.println("10) Display pending orders queue");
            System.out.println("0) Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> adminAddProduct();
                case 2 -> {
                    int id = readInt("Product ID to remove: ");
                    printResult(store.removeProduct(id), "Product removed.");
                }
                case 3 -> {
                    int id = readInt("Product ID: ");
                    int price = readPositiveInt("New price (EGP): ");
                    printResult(store.updatePrice(id, price), "Price updated.");
                }
                case 4 -> {
                    int id = readInt("Product ID: ");
                    int stock = readNonNegativeInt("New stock: ");
                    printResult(store.updateStock(id, stock), "Stock updated.");
                }
                case 5 -> store.displayTree();
                case 6 -> store.displayStats();
                case 7 -> adminProcessNextOrder();
                case 8 -> store.dashboard();
                case 9 -> store.displayHashTable();
                case 10 -> store.displayOrderQueue();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void adminAddProduct() {
        String name = readNonEmptyString("Name: ");
        String category = readNonEmptyString("Category: ");
        int price = readPositiveInt("Price (EGP): ");
        int stock = readNonNegativeInt("Stock: ");
        Product p = store.addProduct(name, category, price, stock);
        if (p == null) {
            System.out.println("Could not add product: invalid values.");
        } else {
            System.out.println("Product added: " + p);
        }
    }

    static void adminProcessNextOrder() {
        Order o = store.processNextOrder();
        if (o == null) {
            System.out.println("No pending orders.");
        } else {
            o.printReceipt();
            System.out.println("Order #" + o.getOrderId() + " processed.");
        }
    }



    static void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("----- CUSTOMER MENU -----");
            System.out.println("1) Browse products (ascending price)");
            System.out.println("2) Browse products (descending price)");
            System.out.println("3) Search by ID");
            System.out.println("4) Search by exact price");
            System.out.println("5) Filter by price range");
            System.out.println("6) Closest to my budget");
            System.out.println("7) K cheapest products");
            System.out.println("8) K most expensive products");
            System.out.println("9) Add to cart");
            System.out.println("10) Remove from cart");
            System.out.println("11) View cart");
            System.out.println("12) Place order");
            System.out.println("13) Recently viewed");
            System.out.println("0) Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> {
                    if (store.getProductCount() == 0) {
                        System.out.println("No products found.");
                    } else {
                        store.browseAscending();
                    }
                }
                case 2 -> {
                    if (store.getProductCount() == 0) {
                        System.out.println("No products found.");
                    } else {
                        store.browseDescending();
                    }
                }
                case 3 -> {
                    int id = readInt("Product ID: ");
                    Product p = store.searchById(id);
                    if (p == null) {
                        System.out.println("Product not found.");
                    } else {
                        System.out.println(p);
                    }
                }
                case 4 -> {
                    int price = readPositiveInt("Exact price (EGP): ");
                    printProducts(store.searchByPrice(price));
                }
                case 5 -> {
                    int min = readNonNegativeInt("Minimum price (EGP): ");
                    int max = readNonNegativeInt("Maximum price (EGP): ");
                    if (min > max) {
                        System.out.println("Minimum price cannot be greater than maximum price.");
                    } else {
                        printProducts(store.filterByRange(min, max));
                    }
                }
                case 6 -> {
                    int budget = readPositiveInt("Your budget (EGP): ");
                    Product p = store.recommendClosest(budget);
                    if (p == null) {
                        System.out.println("No products found.");
                    } else {
                        System.out.println("Closest to your budget: " + p);
                    }
                }
                case 7 -> {
                    int k = readPositiveInt("How many (K)? ");
                    printProducts(store.recommendCheapest(k));
                }
                case 8 -> {
                    int k = readPositiveInt("How many (K)? ");
                    printProducts(store.recommendExpensive(k));
                }
                case 9 -> {
                    int id = readInt("Product ID: ");
                    int qty = readPositiveInt("Quantity: ");
                    printResult(store.addToCart(id, qty), "Added to cart.");
                }
                case 10 -> {
                    int id = readInt("Product ID to remove from cart: ");
                    printResult(store.removeFromCart(id), "Removed from cart.");
                }
                case 11 -> store.displayCart();
                case 12 -> customerCheckout();
                case 13 -> store.displayRecentlyViewed();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void customerCheckout() {
        int code = store.checkout();
        if (code == Constants.OK) {
            System.out.println("Order placed successfully! Your order ID is " + store.getLastOrderId() + ".");
        } else {
            printResult(code, "");
        }
    }



    /** Translates a result code from StoreService into a readable message. */
    static void printResult(int code, String successMessage) {
        System.out.println(messageFor(code, successMessage));
    }

    static String messageFor(int code, String successMessage) {
        return switch (code) {
            case Constants.OK -> successMessage;
            case Constants.ERR_NOT_FOUND -> "Not found: no such product (or it is not in the cart).";
            case Constants.ERR_IN_CART -> "Cannot remove: product is in the cart.";
            case Constants.ERR_IN_PENDING_ORDER -> "Cannot remove: product is in a pending order.";
            case Constants.ERR_INSUFFICIENT_STOCK -> "Not enough stock.";
            case Constants.ERR_INVALID_VALUE -> "Invalid value.";
            case Constants.ERR_CART_EMPTY -> "Cart is empty.";
            case Constants.ERR_QUEUE_FULL -> "Order queue is full (" + Constants.ORDER_QUEUE_CAPACITY
                    + " pending orders). Please try again after the admin processes an order.";
            case Constants.ERR_QUEUE_EMPTY -> "No pending orders.";
            default -> "Unknown error (code " + code + ").";
        };
    }

    /** Prints a product array with a loop; "No products found." when empty. */
    static void printProducts(Product[] products) {
        if (products == null || products.length == 0) {
            System.out.println("No products found.");
            return;
        }
        for (Product product : products) {
            System.out.println(product);
        }
    }

    /** Reads one line. If the input stream is closed (Ctrl+D / end of file), exits cleanly. */
    static String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye!");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    static int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }

    static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Please enter a number that is 0 or more.");
        }
    }

    static String readNonEmptyString(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
