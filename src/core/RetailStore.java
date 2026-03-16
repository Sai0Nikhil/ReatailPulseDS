package core;

import model.Product;
import model.TransactionNode;
import model.ProductNode;
import model.Customer;
import model.Complaint;
import java.util.Stack;
import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.HashMap;

public class RetailStore {

    private Product[] inventory;
    private int productCount;

    private TransactionNode head;
    private Stack<Product> undoStack;

    private ProductNode[] hashTable;
    private int tableSize;

    // ================= CIRCULAR QUEUE =================
    private int[] customerQueue;
    private int front, rear, queueCount;
    private int size;
    private int maxQueueSize;

    // ================= HEAP / PRIORITY QUEUE (CO5) =================
    private PriorityQueue<Product> restockHeap;
    private HashMap<Integer, Integer> salesCount;

    // ================= CUSTOMER LOYALTY (CO6) =================
    private HashMap<Integer, Customer> customerMap = new HashMap<>();

    // ================= COMPLAINTS (CO4 + CO5) =================
    private PriorityQueue<Complaint> complaintHeap = new PriorityQueue<>();
    private Stack<Complaint> complaintUndoStack = new Stack<>();

    public RetailStore(int capacity) {
        inventory = new Product[capacity];
        productCount = 0;
        head = null;
        undoStack = new Stack<>();
        tableSize = 10;
        hashTable = new ProductNode[tableSize];
        size = capacity;
        customerQueue = new int[size];
        front = rear = -1;
        queueCount = 0;
        maxQueueSize = 0;
        restockHeap = new PriorityQueue<>(Comparator.comparingInt(p -> p.quantity));
        salesCount = new HashMap<>();
    }

    // ================= HASH FUNCTION =================
    private int hashFunction(int id) {
        return id % tableSize;
    }

    // ================= ADD PRODUCT (ADMIN) =================
    public void addProduct(Product p) {
        if (productCount < inventory.length) {
            inventory[productCount++] = p;
        } else {
            System.out.println("Inventory Full!");
            return;
        }
        int index = hashFunction(p.id);
        ProductNode newNode = new ProductNode(p);
        if (hashTable[index] == null) {
            hashTable[index] = newNode;
        } else {
            ProductNode temp = hashTable[index];
            while (temp.next != null) temp = temp.next;
            temp.next = newNode;
        }
        restockHeap.offer(p);
        System.out.println("Product added: " + p.name);
    }

    // ================= REMOVE PRODUCT (ADMIN) =================
    public void removeProduct(int id) {
        Product p = findProduct(id);
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        // Remove from inventory array (shift left)
        int idx = -1;
        for (int i = 0; i < productCount; i++) {
            if (inventory[i].id == id) { idx = i; break; }
        }
        for (int i = idx; i < productCount - 1; i++) {
            inventory[i] = inventory[i + 1];
        }
        inventory[--productCount] = null;

        // Remove from hash table chain
        int bucket = hashFunction(id);
        ProductNode curr = hashTable[bucket], prev = null;
        while (curr != null) {
            if (curr.product.id == id) {
                if (prev == null) hashTable[bucket] = curr.next;
                else prev.next = curr.next;
                break;
            }
            prev = curr;
            curr = curr.next;
        }
        System.out.println("Product removed: " + p.name);
    }

    // ================= VIEW INVENTORY (ADMIN) =================
    public void viewInventory() {
        if (productCount == 0) { System.out.println("No products in inventory."); return; }
        System.out.println("\n========== FULL INVENTORY ==========");
        System.out.printf("%-6s %-12s %-20s %8s %6s%n", "ID", "Barcode", "Name", "Price", "Qty");
        System.out.println("-----------------------------------------------------");
        for (int i = 0; i < productCount; i++) {
            Product pr = inventory[i];
            System.out.printf("%-6d %-12s %-20s %8.2f %6d%s%n",
                    pr.id, pr.barcode, pr.name, pr.price, pr.quantity,
                    pr.quantity <= 3 ? "  \u26a0" : "");
        }
        System.out.println("=====================================================");
    }

    // ================= FIND PRODUCT USING HASHING =================
    public Product findProduct(int id) {
        int index = hashFunction(id);
        ProductNode temp = hashTable[index];
        while (temp != null) {
            if (temp.product.id == id) return temp.product;
            temp = temp.next;
        }
        return null;
    }

    // ================= BROWSE PRODUCTS (CUSTOMER) =================
    public void browseProducts() {
        if (productCount == 0) { System.out.println("No products available."); return; }
        System.out.println("\n========== PRODUCTS ==========");
        System.out.printf("%-6s %-20s %10s %8s%n", "ID", "Name", "Price(\u20b9)", "Stock");
        System.out.println("------------------------------------------");
        for (int i = 0; i < productCount; i++) {
            Product pr = inventory[i];
            String stock = pr.quantity > 0 ? String.valueOf(pr.quantity) : "OUT OF STOCK";
            System.out.printf("%-6d %-20s %10.2f %8s%n", pr.id, pr.name, pr.price, stock);
        }
        System.out.println("==========================================");
    }

    // ================= BILLING =================
    public void billProduct(int id) {
        Product p = findProduct(id);
        if (p != null && p.quantity > 0) {
            p.quantity--;
            undoStack.push(p);
            salesCount.put(p.id, salesCount.getOrDefault(p.id, 0) + 1);
            TransactionNode node = new TransactionNode(p.name, p.price);
            node.next = head;
            head = node;
            System.out.println("  Billed: " + p.name + "  \u20b9" + p.price);
            if (p.quantity <= 3)
                System.out.println("  \u26a0 LOW STOCK: " + p.name + " only " + p.quantity + " left!");
        } else {
            System.out.println("Product unavailable or out of stock.");
        }
    }

    public void undoLastBilling() {
        if (!undoStack.isEmpty()) {
            Product p = undoStack.pop();
            p.quantity++;
            salesCount.put(p.id, Math.max(0, salesCount.getOrDefault(p.id, 1) - 1));
            System.out.println("Undo billing: " + p.name);
        } else {
            System.out.println("Nothing to undo.");
        }
    }

    // ================= RECEIPT =================
    public void displayTransactions() {
        TransactionNode temp = head;
        double total = 0;
        System.out.println("\n========== RECEIPT ==========");
        if (temp == null) { System.out.println("  No items billed yet."); }
        while (temp != null) {
            System.out.printf("  %-22s \u20b9%.2f%n", temp.productName, temp.price);
            total += temp.price;
            temp = temp.next;
        }
        System.out.println("-----------------------------");
        System.out.printf("  TOTAL:                 \u20b9%.2f%n", total);
        System.out.println("=============================");
    }

    // ================= CIRCULAR QUEUE =================
    public void addCustomer(int id) {
        if (queueCount == size) { System.out.println("Queue Full! Cannot add: " + id); return; }
        if (front == -1) { front = 0; rear = 0; }
        else rear = (rear + 1) % size;
        customerQueue[rear] = id;
        queueCount++;
        if (queueCount > maxQueueSize) maxQueueSize = queueCount;
        System.out.println("Customer " + id + " added to queue. Position: " + queueCount);
    }

    public void serveCustomer() {
        if (queueCount == 0) { System.out.println("No customers in queue."); return; }
        System.out.println("Now serving customer: " + customerQueue[front]);
        if (front == rear) { front = rear = -1; }
        else front = (front + 1) % size;
        queueCount--;
    }

    public void showQueueStatus() {
        System.out.println("Current queue : " + queueCount + " customer(s)");
        System.out.println("Peak load     : " + maxQueueSize);
    }

    public void showPeakLoad() {
        System.out.println("Peak customer load observed: " + maxQueueSize);
    }

    // ================= HEAP FEATURES (ADMIN) =================
    public void showRestockAlerts(int topN) {
        System.out.println("\n--- URGENT RESTOCK ALERTS (Top " + topN + ") ---");
        if (productCount == 0) { System.out.println("No products."); return; }
        PriorityQueue<Product> tmp = new PriorityQueue<>(Comparator.comparingInt(p -> p.quantity));
        for (int i = 0; i < productCount; i++) tmp.offer(inventory[i]);
        int count = 0;
        while (!tmp.isEmpty() && count < topN) {
            Product p = tmp.poll();
            System.out.println((count + 1) + ". " + p.name + " [ID:" + p.id + "]"
                    + "  Qty: " + p.quantity + (p.quantity <= 3 ? "  \u26a0 CRITICAL" : ""));
            count++;
        }
        System.out.println("--------------------------------------------------");
    }

    public void showTopSellingItems(int topK) {
        System.out.println("\n--- TOP " + topK + " FAST-MOVING ITEMS ---");
        if (salesCount.isEmpty()) { System.out.println("No sales recorded yet."); return; }
        PriorityQueue<Product> tmp = new PriorityQueue<>((a, b) ->
                salesCount.getOrDefault(b.id, 0) - salesCount.getOrDefault(a.id, 0));
        for (int i = 0; i < productCount; i++) {
            if (salesCount.getOrDefault(inventory[i].id, 0) > 0) tmp.offer(inventory[i]);
        }
        if (tmp.isEmpty()) { System.out.println("No sales yet."); return; }
        int rank = 1;
        while (!tmp.isEmpty() && rank <= topK) {
            Product p = tmp.poll();
            System.out.println(rank++ + ". " + p.name + " [ID:" + p.id + "]"
                    + "  Sold: " + salesCount.getOrDefault(p.id, 0) + " units");
        }
        System.out.println("-------------------------------");
    }

    // ================= CUSTOMER LOYALTY =================
    public void registerCustomer(int id, String name) {
        if (customerMap.containsKey(id)) {
            System.out.println("Already registered: " + name);
        } else {
            customerMap.put(id, new Customer(id, name));
            System.out.println("Welcome, " + name + "! [ID:" + id + "] Registration successful.");
        }
    }

    public void awardPoints(int customerId, double amountSpent) {
        Customer c = customerMap.get(customerId);
        if (c == null) { System.out.println("Customer not found."); return; }
        int pts = (int) amountSpent;
        c.loyaltyPoints += pts;
        System.out.println("+" + pts + " pts \u2192 " + c.name
                + " | Balance: " + c.loyaltyPoints + " | Tier: " + c.getTier());
    }

    public void viewLoyalty(int customerId) {
        Customer c = customerMap.get(customerId);
        if (c == null) { System.out.println("Customer not found."); return; }
        System.out.println("\n--- Loyalty Profile ---");
        System.out.println("Name   : " + c.name);
        System.out.println("Points : " + c.loyaltyPoints);
        System.out.println("Tier   : " + c.getTier());
        System.out.println("-----------------------");
    }

    public void redeemPoints(int customerId, int points) {
        Customer c = customerMap.get(customerId);
        if (c == null) { System.out.println("Customer not found."); return; }
        if (c.loyaltyPoints < points) {
            System.out.println("Insufficient points. Available: " + c.loyaltyPoints);
        } else {
            c.loyaltyPoints -= points;
            System.out.println("Redeemed " + points + " pts \u2192 Discount: \u20b9" + points
                    + " | Remaining: " + c.loyaltyPoints + " pts");
        }
    }

    public boolean isRegistered(int customerId) {
        return customerMap.containsKey(customerId);
    }

    // ================= COMPLAINTS =================
    public void raiseComplaint(int customerId, String issue, int priority) {
        if (!customerMap.containsKey(customerId)) {
            System.out.println("Please register before raising a complaint.");
            return;
        }
        Complaint c = new Complaint(customerId, issue, priority);
        complaintHeap.offer(c);
        complaintUndoStack.push(c);
        System.out.println("Complaint raised [" + c.priorityLabel()
                + "] for Customer " + customerId + ": " + issue);
    }

    public void resolveNextComplaint() {
        if (complaintHeap.isEmpty()) { System.out.println("No pending complaints."); return; }
        Complaint c = complaintHeap.poll();
        System.out.println("Resolved [" + c.priorityLabel() + "] \u2192 Customer "
                + c.customerId + ": " + c.issue);
    }

    public void cancelLastComplaint() {
        if (complaintUndoStack.isEmpty()) { System.out.println("No complaint to cancel."); return; }
        Complaint c = complaintUndoStack.pop();
        complaintHeap.remove(c);
        System.out.println("Cancelled: " + c.issue);
    }

    public void viewPendingComplaints() {
        if (complaintHeap.isEmpty()) { System.out.println("No pending complaints."); return; }
        System.out.println("\n--- Pending Complaints ---");
        PriorityQueue<Complaint> tmp = new PriorityQueue<>(complaintHeap);
        int i = 1;
        while (!tmp.isEmpty()) {
            Complaint c = tmp.poll();
            System.out.println(i++ + ". [" + c.priorityLabel()
                    + "] Customer " + c.customerId + " \u2192 " + c.issue);
        }
        System.out.println("--------------------------");
    }

    // ================= QUICK SORT =================
    public void sortInventoryByPrice() {
        if (productCount > 1) quickSort(0, productCount - 1);
        System.out.println("Inventory sorted by price.");
    }

    private void quickSort(int low, int high) {
        if (low < high) {
            int pi = partition(low, high);
            quickSort(low, pi - 1);
            quickSort(pi + 1, high);
        }
    }

    private int partition(int low, int high) {
        double pivot = inventory[high].price;
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (inventory[j].price <= pivot) {
                i++;
                Product tmp = inventory[i];
                inventory[i] = inventory[j];
                inventory[j] = tmp;
            }
        }
        Product tmp = inventory[i + 1];
        inventory[i + 1] = inventory[high];
        inventory[high] = tmp;
        return i + 1;
    }
}