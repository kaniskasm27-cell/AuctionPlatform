package auctionPlatform;
import java.util.*;

//================== User ==================
class User {
 protected String userId;
 protected String name;
 protected String email;
 protected double rating;
 protected String role; // Seller / Buyer

 public User(String userId, String name, String email, double rating, String role) {
     this.userId = userId;
     this.name = name;
     this.email = email;
     this.rating = rating;
     this.role = role;
 }

 public String getUserId() { return userId; }
 public String getName() { return name; }
 public String getEmail() { return email; }
 public double getRating() { return rating; }
 public String getRole() { return role; }
 public void setRating(double rating) { this.rating = rating; }

 public void display() {
     System.out.println("User: " + userId + " | " + name + " | " + role);
 }

 public double fees(double amount) {
     return amount * 0.05; // default 5% fee
 }
}

//================== VerifiedSeller ==================
class VerifiedSeller extends User {
 private double discountRate;

 public VerifiedSeller(String userId, String name, String email, double rating, double discountRate) {
     super(userId, name, email, rating, "Seller");
     this.discountRate = discountRate;
 }

 @Override
 public void display() {
     System.out.println("Verified Seller: " + name + " | Rating: " + rating + " | Fee Discount: " + discountRate);
 }

 @Override
 public double fees(double amount) {
     return amount * (0.05 - discountRate);
 }
}

//================== Item ==================
class Item {
 private String itemId;
 private String title;
 private String description;
 private double basePrice;
 private User seller;
 private String state; // LISTED, SOLD, CLOSED

 public Item(String itemId, String title, String description, double basePrice, User seller) {
     this.itemId = itemId;
     this.title = title;
     this.description = description;
     this.basePrice = basePrice;
     this.seller = seller;
     this.state = "LISTED";
 }

 public String getItemId() { return itemId; }
 public String getTitle() { return title; }
 public double getBasePrice() { return basePrice; }
 public User getSeller() { return seller; }
 public String getState() { return state; }
 public void setState(String state) { this.state = state; }

 public void display() {
     System.out.println("Item: " + itemId + " | " + title + " | Base: $" + basePrice + " | State: " + state);
 }
}

//================== Bid ==================
class Bid {
 private String bidId;
 private Item item;
 private User bidder;
 private double amount;
 private Date time;

 public Bid(String bidId, Item item, User bidder, double amount) {
     this.bidId = bidId;
     this.item = item;
     this.bidder = bidder;
     this.amount = amount;
     this.time = new Date();
 }

 public String getBidId() { return bidId; }
 public Item getItem() { return item; }
 public User getBidder() { return bidder; }
 public double getAmount() { return amount; }
 public Date getTime() { return time; }

 public void display() {
     System.out.println("Bid: " + bidId + " | $" + amount + " | Bidder: " + bidder.getName() + " | Item: " + item.getTitle());
 }
}

//================== AuctionService ==================
class AuctionService {
 private List<User> users = new ArrayList<>();
 private List<Item> items = new ArrayList<>();
 private List<Bid> bids = new ArrayList<>();
 private Map<String, Bid> winningBids = new HashMap<>();

 private Map<User, Double> sellerEarnings = new HashMap<>();
 private Map<User, List<Item>> buyerPurchases = new HashMap<>();

 public void registerUser(User user) {
     users.add(user);
     System.out.println("Registered User: " + user.getName());
 }

 public void listItem(Item item) {
     items.add(item);
     System.out.println("Item Listed: " + item.getTitle() + " by " + item.getSeller().getName());
 }

 // Overloaded placeBid()
 public void placeBid(String bidId, Item item, User bidder, double amount) {
     if (amount >= item.getBasePrice() && item.getState().equals("LISTED")) {
         Bid bid = new Bid(bidId, item, bidder, amount);
         bids.add(bid);
         System.out.println("Bid placed: " + bidder.getName() + " -> $" + amount);
     } else {
         System.out.println("Invalid Bid: too low or item closed.");
     }
 }

 public void placeBid(String bidId, Item item, User bidder, double amount, double maxAutoBid) {
     double finalAmount = Math.max(amount, maxAutoBid);
     placeBid(bidId, item, bidder, finalAmount);
 }

 public void closeAuction(String itemId) {
     Item item = findItem(itemId);
     if (item != null && item.getState().equals("LISTED")) {
         Bid highest = null;
         for (Bid b : bids) {
             if (b.getItem().getItemId().equals(itemId)) {
                 if (highest == null || b.getAmount() > highest.getAmount()) {
                     highest = b;
                 }
             }
         }
         if (highest != null) {
             item.setState("SOLD");
             winningBids.put(itemId, highest);

             double finalPrice = highest.getAmount();
             double fee = item.getSeller().fees(finalPrice);
             double earning = finalPrice - fee;
             sellerEarnings.put(item.getSeller(),
                     sellerEarnings.getOrDefault(item.getSeller(), 0.0) + earning);

             buyerPurchases.computeIfAbsent(highest.getBidder(), k -> new ArrayList<>()).add(item);

             System.out.println("Auction Closed. Winner: " + highest.getBidder().getName() +
                                " | $" + highest.getAmount());
         } else {
             item.setState("CLOSED");
             System.out.println("Auction closed. No bids received.");
         }
     }
 }

 public void generateInvoice(String itemId) {
     Bid winningBid = winningBids.get(itemId);
     if (winningBid != null) {
         Item item = winningBid.getItem();
         User seller = item.getSeller();
         User buyer = winningBid.getBidder();

         double finalPrice = winningBid.getAmount();
         double sellerFee = seller.fees(finalPrice);
         double sellerEarnings = finalPrice - sellerFee;

         System.out.println("\n--- Invoice ---");
         System.out.println("Item: " + item.getTitle());
         System.out.println("Buyer: " + buyer.getName());
         System.out.println("Seller: " + seller.getName());
         System.out.println("Final Price: $" + finalPrice);
         System.out.println("Seller Fee: $" + sellerFee);
         System.out.println("Seller Earnings: $" + sellerEarnings);
     } else {
         System.out.println("No winning bid for " + itemId);
     }
 }

 public void printSellerEarnings() {
     System.out.println("\n--- Seller Earnings Summary ---");
     for (Map.Entry<User, Double> entry : sellerEarnings.entrySet()) {
         System.out.println(entry.getKey().getName() + " earned: $" + entry.getValue());
     }
 }

 public void printBuyerPurchases() {
     System.out.println("\n--- Buyer Purchase Summary ---");
     for (Map.Entry<User, List<Item>> entry : buyerPurchases.entrySet()) {
         double totalSpent = 0;
         System.out.print(entry.getKey().getName() + " bought: ");
         for (Item item : entry.getValue()) {
             Bid win = winningBids.get(item.getItemId());
             totalSpent += win.getAmount();
             System.out.print(item.getTitle() + " ($" + win.getAmount() + ")  ");
         }
         System.out.println(" | Total: $" + totalSpent);
     }
 }

 public User findUser(String userId) {
     for (User u : users) if (u.getUserId().equals(userId)) return u;
     return null;
 }

 public Item findItem(String itemId) {
     for (Item i : items) if (i.getItemId().equals(itemId)) return i;
     return null;
 }

 public void showItems() {
     for (Item i : items) i.display();
 }

 public void showUsers() {
     for (User u : users) u.display();
 }
}

//================== AuctionAppMain (Interactive) ==================
public class AuctionAppMain {
 public static void main(String[] args) {
     Scanner sc = new Scanner(System.in);
     AuctionService service = new AuctionService();
     int choice = -1;

     while (choice != 0) {
         System.out.println("\n=== Auction Platform Menu ===");
         System.out.println("1. Register User");
         System.out.println("2. List Item");
         System.out.println("3. Place Bid");
         System.out.println("4. Close Auction");
         System.out.println("5. Generate Invoice");
         System.out.println("6. Show Seller Earnings");
         System.out.println("7. Show Buyer Purchases");
         System.out.println("8. Show All Items");
         System.out.println("9. Show All Users");
         System.out.println("0. Exit");
         System.out.print("Enter choice: ");
         choice = sc.nextInt();
         sc.nextLine();

         switch (choice) {
             case 1:
                 System.out.print("Enter User ID: ");
                 String uid = sc.nextLine();
                 System.out.print("Enter Name: ");
                 String uname = sc.nextLine();
                 System.out.print("Enter Email: ");
                 String uemail = sc.nextLine();
                 System.out.print("Enter Role (Seller/Buyer): ");
                 String role = sc.nextLine();
                 if (role.equalsIgnoreCase("Seller")) {
                     System.out.print("Verified? (yes/no): ");
                     String ans = sc.nextLine();
                     if (ans.equalsIgnoreCase("yes")) {
                         service.registerUser(new VerifiedSeller(uid, uname, uemail, 5.0, 0.02));
                     } else {
                         service.registerUser(new User(uid, uname, uemail, 5.0, "Seller"));
                     }
                 } else {
                     service.registerUser(new User(uid, uname, uemail, 5.0, "Buyer"));
                 }
                 break;

             case 2:
                 System.out.print("Enter Item ID: ");
                 String iid = sc.nextLine();
                 System.out.print("Enter Title: ");
                 String title = sc.nextLine();
                 System.out.print("Enter Description: ");
                 String desc = sc.nextLine();
                 System.out.print("Enter Base Price: ");
                 double price = sc.nextDouble();
                 sc.nextLine();
                 System.out.print("Enter Seller ID: ");
                 String sid = sc.nextLine();
                 User seller = service.findUser(sid);
                 if (seller != null && seller.getRole().equals("Seller")) {
                     service.listItem(new Item(iid, title, desc, price, seller));
                 } else {
                     System.out.println("Invalid Seller ID.");
                 }
                 break;

             case 3:
                 System.out.print("Enter Bid ID: ");
                 String bidid = sc.nextLine();
                 System.out.print("Enter Item ID: ");
                 String itid = sc.nextLine();
                 System.out.print("Enter Bidder ID: ");
                 String biduid = sc.nextLine();
                 System.out.print("Enter Bid Amount: ");
                 double amt = sc.nextDouble();
                 sc.nextLine();
                 Item item = service.findItem(itid);
                 User bidder = service.findUser(biduid);
                 if (item != null && bidder != null && bidder.getRole().equals("Buyer")) {
                     service.placeBid(bidid, item, bidder, amt);
                 } else {
                     System.out.println("Invalid Item or Bidder.");
                 }
                 break;

             case 4:
                 System.out.print("Enter Item ID to close: ");
                 String closeId = sc.nextLine();
                 service.closeAuction(closeId);
                 break;

             case 5:
                 System.out.print("Enter Item ID for Invoice: ");
                 String invId = sc.nextLine();
                 service.generateInvoice(invId);
                 break;

             case 6:
                 service.printSellerEarnings();
                 break;

             case 7:
                 service.printBuyerPurchases();
                 break;

             case 8:
                 service.showItems();
                 break;

             case 9:
                 service.showUsers();
                 break;

             case 0:
                 System.out.println("Exiting Auction Platform...");
                 break;

             default:
                 System.out.println("Invalid choice.");
         }
     }
     sc.close();
 }
}


