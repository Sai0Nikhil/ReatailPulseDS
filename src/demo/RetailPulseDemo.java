package demo;

import core.RetailStore;
import model.Product;

import java.util.Scanner;

public class RetailPulseDemo {

    private static final String ADMIN_PASSWORD = "admin123";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        RetailStore store = new RetailStore(20);

        store.addProduct(new Product(101, "890001", "Milk",  50.0, 20));
        store.addProduct(new Product(102, "890002", "Bread", 40.0, 15));
        store.addProduct(new Product(103, "890003", "Rice",  60.0, 30));
        store.addProduct(new Product(104, "890004", "Soap",  35.0,  3));
        store.addProduct(new Product(105, "890005", "Juice", 80.0,  2));
        store.addProduct(new Product(115, "890006", "Oil", 9.0, 2));
        System.out.println("Default products loaded successfully.");

        for (;;) {
            printBanner();
            System.out.println("  1. Admin Login (Shopkeeper)");
            System.out.println("  2. Customer");
            System.out.println("  3. Exit");
            System.out.print("\n  Select Role: ");
            int role = sc.nextInt();
            switch (role) {
                case 1: adminLogin(sc, store);     break;
                case 2: customerPortal(sc, store); break;
                case 3:
                    System.out.println("Thank you for using RetailPulse. Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void adminLogin(Scanner sc, RetailStore store) {
        System.out.print("\n  Enter Admin Password: ");
        String pwd = sc.next();
        if (!pwd.equals(ADMIN_PASSWORD)) {
            System.out.println("  Incorrect password. Access denied.");
            return;
        }
        System.out.println("  Access granted. Welcome, Admin!");
        adminMenu(sc, store);
    }

    private static void adminMenu(Scanner sc, RetailStore store) {
        for (;;) {
            System.out.println("\n ===== ADMIN PANEL =====");
            System.out.println("  1. Inventory Management");
            System.out.println("  2. Billing & Transactions");
            System.out.println("  3. Analytics & Reports");
            System.out.println("  4. Customer & Queue");
            System.out.println("  0. Logout");
            System.out.print("\n  Admin Choice: ");
            int choice = sc.nextInt();
            switch (choice) {
                case 1: adminInventoryMenu(sc, store);     break;
                case 2: adminBillingMenu(sc, store);       break;
                case 3: adminAnalyticsMenu(sc, store);     break;
                case 4: adminCustomerQueueMenu(sc, store); break;
                case 0:
                    System.out.println("  Admin logged out.");
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    private static void adminInventoryMenu(Scanner sc, RetailStore store) {
        for (;;) {
            System.out.println("\n  -- Inventory Management --");
            System.out.println("  1. Add Product");
            System.out.println("  2. Remove Product");
            System.out.println("  3. View Full Inventory");
            System.out.println("  4. Sort Inventory by Price");
            System.out.println("  5. Search Product by ID");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int c = sc.nextInt();
            switch (c) {
                case 1: {
                    System.out.print("\n  Enter Product ID   : "); int id = sc.nextInt(); sc.nextLine();
                    System.out.print("  Enter Barcode      : "); String bc = sc.nextLine();
                    System.out.print("  Enter Name         : "); String nm = sc.nextLine();
                    System.out.print("  Enter Price    : "); double pr = sc.nextDouble();
                    System.out.print("  Enter Quantity     : "); int qty = sc.nextInt();
                    store.addProduct(new Product(id, bc, nm, pr, qty));
                    break;
                }
                case 2: {
                    System.out.print("  Enter Product ID to remove: ");
                    store.removeProduct(sc.nextInt());
                    break;
                }
                case 3:
                    store.viewInventory();
                    break;
                case 4:
                    store.sortInventoryByPrice();
                    store.viewInventory();
                    break;
                case 5: {
                    System.out.print("  Enter Product ID to search: ");
                    int sid = sc.nextInt();
                    Product p = store.findProduct(sid);
                    if (p != null)
                        System.out.println("  FOUND -> " + p.name + " | \u20b9" + p.price + " | Qty: " + p.quantity);
                    else
                        System.out.println("  Product not found.");
                    break;
                }
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    private static void adminBillingMenu(Scanner sc, RetailStore store) {
        for (;;) {
            System.out.println("\n  -- Billing & Transactions --");
            System.out.println("  1. View All Transactions / Receipt");
            System.out.println("  2. Undo Last Billing");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int c = sc.nextInt();
            switch (c) {
                case 1: store.displayTransactions(); break;
                case 2: store.undoLastBilling();     break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    private static void adminAnalyticsMenu(Scanner sc, RetailStore store) {
        for (;;) {
            System.out.println("\n  -- Analytics & Reports --");
            System.out.println("  1. Restock Alerts   (Min-Heap)");
            System.out.println("  2. Top Selling Items (Max-Heap)");
            System.out.println("  3. Peak Hour Load Analysis");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int c = sc.nextInt();
            switch (c) {
                case 1: {
                    System.out.print("  Show top N low-stock products (N = ): ");
                    store.showRestockAlerts(sc.nextInt());
                    break;
                }
                case 2: {
                    System.out.print("  Show top K fast-moving items  (K = ): ");
                    store.showTopSellingItems(sc.nextInt());
                    break;
                }
                case 3: store.showPeakLoad(); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    private static void adminCustomerQueueMenu(Scanner sc, RetailStore store) {
        for (;;) {
            System.out.println("\n  -- Customer & Queue --");
            System.out.println("  1. View Queue Status");
            System.out.println("  2. Serve Next Customer");
            System.out.println("  3. Resolve Next Complaint");
            System.out.println("  4. View All Pending Complaints");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int c = sc.nextInt();
            switch (c) {
                case 1: store.showQueueStatus();       break;
                case 2: store.serveCustomer();         break;
                case 3: store.resolveNextComplaint();  break;
                case 4: store.viewPendingComplaints(); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    //  CUSTOMER PORTAL

    private static void customerPortal(Scanner sc, RetailStore store) {

        System.out.println("\n ===== CUSTOMER PORTAL =====");
        System.out.println("  1. New Customer (Register)");
        System.out.println("  2. Existing Customer (Login by ID)");
        System.out.println("  0. Back");
        System.out.print("\n  Choice: ");
        int opt = sc.nextInt();
        if (opt == 0) return;

        int customerId = -1;
        if (opt == 1) {
            System.out.print("  Enter Customer ID (e.g. 201): ");
            customerId = sc.nextInt(); sc.nextLine();
            System.out.print("  Enter your Name              : ");
            String name = sc.nextLine();
            store.registerCustomer(customerId, name);
        } else if (opt == 2) {
            System.out.print("  Enter your Customer ID: ");
            customerId = sc.nextInt();
            if (!store.isRegistered(customerId)) {
                System.out.println("  Customer ID not found. Please register first.");
                return;
            }
            System.out.println("  Welcome back, Customer " + customerId + "!");
        } else {
            System.out.println("  Invalid choice.");
            return;
        }

        customerMenu(sc, store, customerId);
    }

    // ── CUSTOMER MENU 
    private static void customerMenu(Scanner sc, RetailStore store, int customerId) {
        for (;;) {
            System.out.println("\n ===== CUSTOMER MENU =====");
            System.out.println("  1.  Browse Products");
            System.out.println("  2.  Add Item to Bill");
            System.out.println("  3.  Undo Last Billed Item");
            System.out.println("  4.  View Receipt / Final Bill");
            System.out.println("  5.  Join Billing Queue");
            System.out.println("  6.  My Loyalty Profile");
            System.out.println("  7.  Redeem Loyalty Points");
            System.out.println("  8.  Raise a Complaint");
            System.out.println("  9.  Cancel My Last Complaint");
            System.out.println("  0.  Exit / Logout");
            System.out.print("\n  Your Choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    store.browseProducts();
                    break;
                case 2: {
                    System.out.print("  Enter Product ID to add: ");
                    store.billProduct(sc.nextInt());
                    break;
                }
                case 3:
                    store.undoLastBilling();
                    break;
                case 4: {
                    store.displayTransactions();
                    System.out.print("\n  Award loyalty points for this purchase? (1=Yes 0=No): ");
                    if (sc.nextInt() == 1) {
                        System.out.print("  Enter total amount spent (\u20b9): ");
                        store.awardPoints(customerId, sc.nextDouble());
                    }
                    break;
                }
                case 5:
                    store.addCustomer(customerId);
                    break;
                case 6:
                    store.viewLoyalty(customerId);
                    break;
                case 7: {
                    System.out.print("  Points to redeem: ");
                    store.redeemPoints(customerId, sc.nextInt());
                    break;
                }
                case 8: {
                    sc.nextLine();
                    System.out.print("  Describe your issue: ");
                    String issue = sc.nextLine();
                    System.out.println("  Priority: 1=High  2=Medium  3=Low");
                    System.out.print("  Enter priority: ");
                    store.raiseComplaint(customerId, issue, sc.nextInt());
                    break;
                }
                case 9:
                    store.cancelLastComplaint();
                    break;
                case 0:
                    System.out.println("  Thank you for shopping at RetailPulse!");
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // ── BANNER ────────────────────────────────────────────────────
    private static void printBanner() {
        System.out.println("         RETAILPULSE  v2.0              ");
        System.out.println("   Smart Retail Store & POS System      ");
        System.out.println("  Select your role to continue:\n");
    }
}