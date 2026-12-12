
public class Constants {
 // this class about initializing variables and in each case what will it produce 
    
    public static final int FIRST_PRODUCT_ID = 1001;  // later product would be 1002,1003 and so on 
    public static final int FIRST_ORDER_ID = 5001;   // we used 5000 not 1000 to eas from the first glance separate bet the product & the order (circular queue) 
    public static final int ORDER_QUEUE_CAPACITY = 5; // can hold at most  pending orders , and when it is full will send " err queue full "
    public static final int HISTORY_CAPACITY = 10; // max no of recent actions or completed orders (stack by array)
    public static final int HASH_BUCKETS = 11; // the number is prime bec a prime table size spreads keys more evenly and reduces collision 

    // Result codes used by StoreService
    public static final int OK = 0;   
    public static final int ERR_NOT_FOUND = 1;  // the product or order the user asked for doesn't exist 
    public static final int ERR_IN_CART = 2;  // the operation is blocked bec the product is currently in a cart (can't remove product customer is about to buy)
    public static final int ERR_IN_PENDING_ORDER = 3;  // the operation is blocked bec a random product is part of order still waiting to be processed 
    public static final int ERR_INSUFFICIENT_STOCK = 4;  // the customer want products aren't available 
    public static final int ERR_INVALID_VALUE = 5;  // negative quantity 'out of stock or the price is zero'
    public static final int ERR_CART_EMPTY = 6;  // customer tries to check out and the cart is empty 
    public static final int ERR_QUEUE_FULL = 7;  // queue have her 5 order so it can not have a new ones 
    public static final int ERR_QUEUE_EMPTY = 8;  // the customer tries to process an order but the queue has none waiting 
}



