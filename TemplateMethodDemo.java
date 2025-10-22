import java.util.*;

// Негізгі сынып — сусын дайындау алгоритмі
abstract class Beverage {
    // Шаблондық әдіс — нақты тәртіп сақталады
    public final void prepareRecipe() {
        boilWater();
        brew();
        pourInCup();
        if (customerWantsCondiments()) {
            addCondiments();
        } else {
            System.out.println("Қосымша ингредиенттер қосылмады (пайдаланушы таңдауы бойынша).");
        }
    }

    private void boilWater() {
        System.out.println("Суды қайнату...");
    }

    protected abstract void brew();

    private void pourInCup() {
        System.out.println("Кесе құю...");
    }

    protected abstract void addCondiments();

    // Hook — подкласс оны қайта анықтай алады
    protected boolean customerWantsCondiments() { return true; }
}

// Шай
class Tea extends Beverage {
    protected void brew() {
        System.out.println("Шайды завару...");
    }
    protected void addCondiments() {
        System.out.println("Лимон қосу...");
    }
}

// Кофе
class Coffee extends Beverage {
    private final boolean addCondiments;
    Coffee(boolean addCondiments){ this.addCondiments = addCondiments; }
    protected void brew() {
        System.out.println("Кофе дайындау (эспрессо)...");
    }
    protected void addCondiments() {
        System.out.println("Сүт пен қант қосу...");
    }
    protected boolean customerWantsCondiments() {
        return addCondiments;
    }
}

// Ыстық шоколад
class HotChocolate extends Beverage {
    protected void brew() {
        System.out.println("Шоколад ұнтағын еріту...");
    }
    protected void addCondiments() {
        System.out.println("Крем және маршмеллоу қосу...");
    }
}

// Демонстрация
public class TemplateMethodDemo {
    public static void main(String[] args){
        System.out.println("=== Шайды дайындау ===");
        Beverage tea = new Tea();
        tea.prepareRecipe();

        System.out.println("\n=== Қантсыз кофені дайындау ===");
        Beverage coffeeNoSugar = new Coffee(false);
        coffeeNoSugar.prepareRecipe();

        System.out.println("\n=== Қантпен кофені дайындау ===");
        Beverage coffeeWithSugar = new Coffee(true);
        coffeeWithSugar.prepareRecipe();

        System.out.println("\n=== Ыстық шоколад дайындау ===");
        Beverage choc = new HotChocolate();
        choc.prepareRecipe();
    }
}
