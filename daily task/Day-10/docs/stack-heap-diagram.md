# Stack and Heap Memory Diagram — Online Shopping Example

This document explains how **Stack Memory** (stack frames, local variables, method parameters, and references) and **Heap Memory** (objects and their relationships) work together in Java using a practical **Online Shopping** example.

---

## 1. Sample Business Code (`placeOrder()`)

Consider a simple Java flow in an online shopping application:

```java
class Customer {
    String name;
    Customer(String name) {
        this.name = name;
    }
}

class Product {
    String title;
    double price;
    Product(String title, double price) {
        this.title = title;
        this.price = price;
    }
}

class Order {
    int orderId;
    Customer customer;
    Product item;
    double totalAmount;

    Order(int orderId, Customer customer, Product item, double totalAmount) {
        this.orderId = orderId;
        this.customer = customer;
        this.item = item;
        this.totalAmount = totalAmount;
    }
}

public class ShoppingApp {
    public static void main(String[] args) {
        Customer loggedInCustomer = new Customer("Aarav");
        Order savedOrder = placeOrder(loggedInCustomer, 101);
        System.out.println("Order placed for: " + savedOrder.customer.name);
    }

    public static Order placeOrder(Customer customerParam, int orderIdParam) {
        double tax = 49.50;                                  // Local primitive
        Product laptop = new Product("Laptop", 55000.00);    // Heap object + stack ref
        double finalTotal = laptop.price + tax;              // Local primitive
        Order newOrder = new Order(orderIdParam, customerParam, laptop, finalTotal);
        return newOrder;
    }
}
```

---

## 2. ASCII Diagram: Memory State While `placeOrder()` Is Running

```text
+-----------------------------------+       +----------------------------------------------------+
|         JVM STACK (Thread)        |       |                 JVM HEAP (Shared)                  |
|   (LIFO: Last-In, First-Out)      |       |     (Stores all Objects & Instance Variables)      |
+-----------------------------------+       +----------------------------------------------------+
|                                   |       |                                                    |
|  [Stack Frame: placeOrder()]      |       |   +--------------------------------------------+   |
|  ----------------------------     |       |   | Order Object (@0x300)                      |   |
|  customerParam  (ref) -----------+|----+  |   |   orderId     = 101                        |   |
|  orderIdParam   (int) = 101       |    |  |   |   totalAmount = 55049.50                   |   |
|  tax         (double) = 49.50     |    |  |   |   customer  (ref) -----------------+       |   |
|  laptop         (ref) -----------+|---+|->|   |   item      (ref) -------+         |       |   |
|  finalTotal  (double) = 55049.50  |    |  |   +--------------------------|---------|-------+   |
|  newOrder       (ref) -----------+|---+|--+------------------------------+         |           |
|                                   |   ||  |                              |         |           |
+-----------------------------------+   ||  |                              v         |           |
|                                   |   ||  |   +-------------------------------+    |           |
|  [Stack Frame: main()]            |   |+->|   | Product Object (@0x200)       |    |           |
|  ----------------------------     |   |   |   |   title = "Laptop"            |    |           |
|  args           (ref) -> String[] |   |   |   |   price = 55000.00            |    |           |
|  loggedInCustomer (ref) ---------+|---|---+   +-------------------------------+    |           |
|  savedOrder     (ref) = (waiting) |   |                                            |           |
|                                   |   +-------------------------------------+      |           |
+-----------------------------------+                                         v      v           |
                                                +--------------------------------------------+   |
                                                | Customer Object (@0x100)                   |   |
                                                |   name = "Aarav"                           |   |
                                                +--------------------------------------------+   |
                                                                                                 |
                                            +----------------------------------------------------+
```

*(Note: Arrows from `newOrder` in the stack point to `Order Object (@0x300)`. Inside `Order Object`, `customer` points to `Customer Object (@0x100)` and `item` points to `Product Object (@0x200)`.)*

---

## 3. What Lives Where During `placeOrder()`?

### Inside the `placeOrder()` Stack Frame (Stack Memory)
Every time a method is called, the JVM creates a **Stack Frame** on top of the thread's call stack:
1. **Method parameters:**
   - `orderIdParam` (primitive `int` = `101` stored directly in the frame).
   - `customerParam` (reference pointing to the `Customer` object on the Heap).
2. **Local primitive variables:**
   - `tax` (`49.50`) and `finalTotal` (`55049.50`) are stored directly inside the stack frame.
3. **Local object references:**
   - `laptop` stores only the memory reference (pointer) to the `Product` object on the Heap.
   - `newOrder` stores only the memory reference to the `Order` object on the Heap.

### Inside Heap Memory
1. **`Customer` object (`@0x100`):** Created in `main()`, holds `"Aarav"`.
2. **`Product` object (`@0x200`):** Created in `placeOrder()`, holds `"Laptop"` and `55000.00`.
3. **`Order` object (`@0x300`):** Created in `placeOrder()`, holds:
   - `orderId = 101`
   - `totalAmount = 55049.50`
   - `customer` reference → points to `Customer (@0x100)`
   - `item` reference → points to `Product (@0x200)`

---

## 4. What Happens When `placeOrder()` Completes?

1. `placeOrder()` executes `return newOrder;`, returning the reference `@0x300` back to `main()`, where it is stored in `savedOrder`.
2. **The `placeOrder()` stack frame is immediately popped (destroyed):**
   - `orderIdParam`, `tax`, `finalTotal` are gone instantly.
   - Local reference variables `customerParam`, `laptop`, and `newOrder` are gone instantly.

```text
+-----------------------------------+       +----------------------------------------------------+
|         JVM STACK (Thread)        |       |                 JVM HEAP (Shared)                  |
+-----------------------------------+       +----------------------------------------------------+
|  (placeOrder() frame is POPPED)   |       |                                                    |
|                                   |       |   Order (@0x300)  <-- STILL REACHABLE via savedOrder |
|  [Stack Frame: main()]            |       |     ├── customer ---> Customer (@0x100) (REACHABLE)  |
|  ----------------------------     |       |     └── item     ---> Product  (@0x200) (REACHABLE)  |
|  loggedInCustomer (ref) ----------+-------+---> Customer (@0x100)                                |
|  savedOrder       (ref) ----------+-------+---> Order    (@0x300)                                |
+-----------------------------------+       +----------------------------------------------------+
```

---

## 5. Reachability & Garbage Collection Eligibility

| Object on Heap | Reachable After `placeOrder()` Returns? | Why? |
|---|---|---|
| `Order (@0x300)` | **Yes (Reachable)** | `main()` received the returned reference in `savedOrder`. |
| `Customer (@0x100)` | **Yes (Reachable)** | Referenced by both `loggedInCustomer` in `main()` and `savedOrder.customer`. |
| `Product (@0x200)` | **Yes (Reachable)** | Even though the local variable `laptop` disappeared with the stack frame, `savedOrder.item` still points to `Product (@0x200)`. |

### When Do They Become Eligible for Garbage Collection?
- **Scenario A (Temporary object not returned):** If `placeOrder()` had also created a `Product couponProduct = new Product("Free Mug", 0)` and **never** attached it to `newOrder` or returned it, then as soon as `placeOrder()` finishes, **no live reference** points to `couponProduct`. It becomes **immediately eligible for Garbage Collection**.
- **Scenario B (After `main()` finishes or sets `savedOrder = null`):** Once `savedOrder` is set to `null` (or `main()` exits), `Order (@0x300)` and `Product (@0x200)` lose their last reachable path from the Stack and become eligible for GC. Once `loggedInCustomer` also goes away, `Customer (@0x100)` becomes eligible for GC too.
