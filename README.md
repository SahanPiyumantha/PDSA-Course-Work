# Inventory and Stock Management System (Java Swing, MVC)

A small inventory app for shops, supermarkets, pharmacies and warehouses.

## Run
```
javac -d out Main.java model/*.java view/*.java controller/*.java
java -cp out Main
```
Requires JDK 11 or newer.

## MVC structure
| Layer | File(s) | Responsibility |
|---|---|---|
| Model | `model/Inventory.java`, `Product`, `StockRequest`, `Prediction` | Data structures and all algorithms. No GUI code. |
| View | `view/MainView.java` | Swing window only. Shows data, exposes input, no business logic. |
| Controller | `controller/InventoryController.java` | Reads input from the view, validates it, calls the model, updates the view. |
| Entry point | `Main.java` | Creates the three parts and connects them. |

## Data structures
- `HashMap<String, Product>`: products by unique ID, O(1) average add, search, update, delete
- `ArrayList<Product>`: product records for display and name search
- `Queue<StockRequest>`: incoming stock requests, processed first in first out

## Functionalities
Existing: add product, update stock, search, delete, display stock, stock request queue, record daily sale.

New:
1. **Low Stock Alert** (`Inventory.lowStockAlert`): linear traversal of the HashMap, O(n).
2. **Sales-Based Stock Prediction** (`Inventory.predictRestock`): average daily sales, estimated days of stock left, then Merge Sort so the product running out soonest is listed first, O(n log n).
