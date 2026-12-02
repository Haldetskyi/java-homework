
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

class Product {
    private String sku;
    private String name;
    private double price;

    public Product(String sku, String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна має бути більшою за 0");
        }
        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return sku + " (" + name + ")";
    }
}

class Warehouse {
    private HashMap<String, Product> catalog = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p != null && initialQty >= 0 && !catalog.containsKey(p.getSku())) {
            catalog.put(p.getSku(), p);
            stock.put(p.getSku(), initialQty);
            return true;
        }
        return false;
    }

    public boolean restock(String sku, int amount) {
        if (catalog.containsKey(sku) && amount > 0) {
            stock.put(sku, stock.getOrDefault(sku, 0) + amount);
            return true;
        }
        return false;
    }

    public boolean sell(String sku, int qty) {
        if (qty > 0 && stock.getOrDefault(sku, 0) >= qty) {
            stock.put(sku, stock.get(sku) - qty);
            return true;
        }
        return false;
    }

    public int removeOutOfStock() {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalInventoryValue() {
        double sum = 0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            sum += catalog.get(entry.getKey()).getPrice() * entry.getValue();
        }
        return sum;
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        Warehouse warehouse = new Warehouse();
        Product[] products = {
                new Product("SKU-1", "Ноутбук Lenovo", 28000.0),
                new Product("SKU-2", "Мишка Logitech", 1200.0),
                new Product("SKU-3", "Клавіатура Keychron", 3500.0),
                new Product("SKU-4", "Кабель USB-C", 250.0)
        };
        warehouse.addProduct(products[0], 3);
        warehouse.addProduct(products[1], 5);
        warehouse.addProduct(products[2], 2);
        warehouse.addProduct(products[3], 4);

        System.out.println("================ 📦 СКЛАД ТОВАРІВ (WAREHOUSE) ================");
        System.out.printf("Початкова вартість складу (%d позиції): %.2f грн%n",
                warehouse.getStockCopy().size(), warehouse.getTotalInventoryValue());

        System.out.println();
        System.out.println("--- Операції руху товарів ---");
        warehouse.restock("SKU-2", 3);
        System.out.println("  ➕ Поповнення SKU-2 (+3 шт.) -> залишок: " + warehouse.getStockCopy().get("SKU-2"));

        if (warehouse.sell("SKU-1", 1)) {
            System.out.println("  ✅ Продаж SKU-1 (-1 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-1"));
        }
        if (warehouse.sell("SKU-3", 2)) {
            System.out.println("  ✅ Продаж SKU-3 (-2 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-3"));
        }
        if (!warehouse.sell("SKU-4", 10)) {
            System.out.println("  ⚠️ Відхилено продаж SKU-4 (10 шт.) — на складі лише "
                    + warehouse.getStockCopy().get("SKU-4") + " шт.!");
        }
        if (warehouse.sell("SKU-4", 4)) {
            System.out.println("  ✅ Продаж SKU-4 (-4 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-4"));
        }

        String empty = "";
        for (Map.Entry<String, Integer> entry : warehouse.getStockCopy().entrySet()) {
            if (entry.getValue() == 0) {
                if (!empty.isEmpty()) {
                    empty += ", ";
                }
                empty += entry.getKey();
            }
        }

        int removed = warehouse.removeOutOfStock();
        HashMap<String, Integer> stock = warehouse.getStockCopy();

        System.out.println();
        System.out.println("--- Очищення нульових залишків через Iterator ---");
        System.out.println("  🗑️ Видалено позицій із залишком 0: " + removed + " (" + empty + ")");
        System.out.println("  • Активних позицій залишилось: " + stock.size());
        for (Product p : products) {
            if (stock.containsKey(p.getSku())) {
                int qty = stock.get(p.getSku());
                System.out.printf("  • %s: %d шт. x %.2f = %.2f грн%n", p, qty, p.getPrice(), p.getPrice() * qty);
            }
        }
        System.out.printf("  💰 Підсумкова вартість складу: %.2f грн%n", warehouse.getTotalInventoryValue());
        System.out.println("==============================================================");
    }
}