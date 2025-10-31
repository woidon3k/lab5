import java.util.ArrayList;
import java.util.List;

/**
 * Головний клас для демонстрації роботи програми.
 * Створює фургон, список товарів ("склад") та виконує з ними
 * всі необхідні операції (завантаження, сортування, пошук).
 * Демонструє обробку виняткових ситуацій.
 */
public class Main {

    public static void main(String[] args) {
        try {
            // 1. Створюємо фургон з обмеженнями
            // Обмеження: 0.1 м^3 та 5000 грн
            Van myVan = new Van(0.1, 5000.0);
            System.out.println("Створено фургон з лімітами: 0.1 м^3, 5000.00 грн.");

            // 2. Створюємо список доступних товарів (склад)
            List<Coffee> stock = createStock();

            // 3. Завантажуємо фургон (метод loadVan сам обробляє помилки)
            myVan.loadVan(stock);

            // 4. Друкуємо звіт про завантажений фургон
            myVan.printLoadReport();

            // 5. Сортуємо вантаж за співвідношенням ціна/вага
            myVan.sortLoadByPriceToWeightRatio();
            
            // 6. Друкуємо відсортований звіт
            myVan.printLoadReport();

            // 7. Пошук товару за якістю
            System.out.println("\n--- Пошук товарів якістю від 8.0 до 9.0 ---");
            double minQ = 8.0;
            double maxQ = 9.0;
            List<Coffee> foundItems = myVan.findCoffeeByQualityRange(minQ, maxQ);
            
            if (foundItems.isEmpty()) {
                System.out.println("Товарів у діапазоні якості [" + minQ + " - " + maxQ + "] не знайдено.");
            } else {
                System.out.println("Знайдено " + foundItems.size() + " товар(ів):");
                foundItems.forEach(System.out::println); // Використовуємо лямбда-вираз
            }

            // 8. Демонстрація винятків (спроба ручного додавання)
            demonstrateExceptions(myVan);

        } catch (IllegalArgumentException e) {
            // Цей блок спіймає помилки створення фургону або кави
            System.err.println("Критична помилка при ініціалізації: " + e.getMessage());
        } catch (Exception e) {
            // Загальний блок для будь-яких інших непередбачених помилок
            System.err.println("Сталася неочікувана системна помилка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Допоміжний метод для демонстрації обробки винятків.
     * @param van Фургон для тестів
     */
    private static void demonstrateExceptions(Van van) {
        System.out.println("\n--- Демонстрація винятків ---");
        
        // 8.1. Спроба додати занадто великий товар (перевищення обсягу)
        try {
            System.out.println("Спроба додати товар, що не влазить за обсягом (0.5 м^3):");
            Coffee hugeItem = new CoffeeBeans("Велетень", "Арабіка", 10, 10, 0.5, 5000, "Середня");
            van.addCoffee(hugeItem); // Цей метод кидає VanCapacityException
        } catch (VanCapacityException e) {
            System.err.println(">>> Спіймано очікуваний виняток: " + e.getMessage());
        }

        // 8.2. Спроба додати занадто дорогий товар (перевищення вартості)
        try {
            System.out.println("Спроба додати товар, що не влазить за вартістю (10000 грн):");
            Coffee luxuryItem = new CoffeeBeans("Лакшері", "Копі Лювак", 10, 0.1, 0.01, 10000, "Легка");
            van.addCoffee(luxuryItem);
        } catch (VanCapacityException e) {
            System.err.println(">>> Спіймано очікуваний виняток: " + e.getMessage());
        }

        // 8.3. Спроба пошуку з невірним діапазоном
        try {
            System.out.println("Спроба пошуку з невірним діапазоном (10 - 5):");
            van.findCoffeeByQualityRange(10, 5);
        } catch (IllegalArgumentException e) {
            System.err.println(">>> Спіймано очікуваний виняток: " + e.getMessage());
        }

        // 8.4. Спроба створити невірний об'єкт кави (від'ємна ціна)
        try {
            System.out.println("Спроба створити каву з від'ємною ціною:");
            new GraundCoffee("Брак", "Робуста", 5, 1, 0.1, -100, "Дрібний");
        } catch (IllegalArgumentException e) {
            System.err.println(">>> Спіймано очікуваний виняток: " + e.getMessage());
        }
    }

    /**
     * Створює початковий список товарів на "складі" для демонстрації.
     * @return Список об'єктів кави.
     * @throws IllegalArgumentException якщо при створенні кави виникне помилка
     */
    private static List<Coffee> createStock() {
        List<Coffee> stock = new ArrayList<>();
        
        // (Назва, Сорт, Якість, Вага_кг, Обсяг_м3, Ціна_грн, Дод. параметр)
        // 1л = 0.001 м^3. 
        // Пачка кави 1кг ~ 3л = 0.003 м^3
        // Банка кави 0.2кг ~ 1.5л = 0.0015 м^3
        // Коробка стіків ~ 1л = 0.001 м^3

        stock.add(new CoffeeBeans("Lavazza", "Арабіка", 8.5, 1.0, 0.0030, 800, "Середня"));
        stock.add(new GraundCoffee("Jacobs", "Робуста", 6.0, 0.5, 0.0018, 350, "Дрібний"));
        stock.add(new InstantCoffeeJar("Nespresso", "Бленд", 9.0, 0.2, 0.0015, 500, "Скло"));
        stock.add(new InstantCoffeeSachet("3в1", "Суміш", 3.0, 0.5, 0.0010, 150, 50)); // 50 стіків
        
        // Додамо ще для заповнення фургону
        stock.add(new CoffeeBeans("Starbucks", "Арабіка", 8.8, 1.0, 0.0030, 900, "Темна"));
        stock.add(new GraundCoffee("Illy", "Арабіка", 9.2, 0.25, 0.0014, 450, "Середній"));
        stock.add(new InstantCoffeeJar("Tchibo", "Голд", 7.0, 0.2, 0.0015, 300, "Скло"));
        
        // Ще багато дрібних
        stock.add(new InstantCoffeeSachet("3в1", "Суміш", 3.0, 0.5, 0.0010, 150, 50));
        stock.add(new InstantCoffeeSachet("3в1", "Суміш", 3.0, 0.5, 0.0010, 150, 50));
        
        // Цей товар перевищить ліміт вартості (5000), якщо його додати
        stock.add(new CoffeeBeans("Super-Premium", "Арабіка", 9.9, 1.0, 0.005, 4500, "Легка"));

        // Цей товар точно не влізе за обсягом (0.1)
        stock.add(new CoffeeBeans("Big-Pack", "Робуста", 5.0, 20.0, 0.15, 5000, "Темна"));

        return stock;
    }
}