import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class FunctionalPatternsDemo {

    public static void main(String[] args) {
        System.out.println("--- Демонстрація патернів ---");

        OrderProcessor processor = OrderFactory.getProcessor("VIP");


        executeInContext(p -> {
            double rawPrice = 1000.0;


            Function<Double, Double> decoratedStrategy = Decorators
                    .withLogging(processor.getDiscountStrategy());

            double finalPrice = decoratedStrategy.apply(rawPrice);
            System.out.println("Фінальна ціна до сплати: " + finalPrice);
        });
    }

    // EXECUTE AROUND(Навколишнє виконання)
    public static void executeInContext(Consumer<OrderProcessor> action) {
        System.out.println("[Context] Підготовка середовища...");
        try {
            action.accept(new OrderProcessor());
        } finally {
            System.out.println("[Context] Очищення та закриття ресурсів.");
        }
    }
}

// STRATEGY
class DiscountStrategies {
    public static double normal(double price) { return price; }
    public static double vip(double price) { return price * 0.8; } // 20% знижка
}


class OrderProcessor {
    private Function<Double, Double> discountStrategy = DiscountStrategies::normal;

    public void setStrategy(Function<Double, Double> strategy) {
        this.discountStrategy = strategy;
    }

    public Function<Double, Double> getDiscountStrategy() {
        return discountStrategy;
    }
}

// FACTORY METHOD
class OrderFactory {
    private static final Map<String, Supplier<OrderProcessor>> registry = new HashMap<>();

    static {
        registry.put("STANDARD", OrderProcessor::new);
        registry.put("VIP", () -> {
            OrderProcessor op = new OrderProcessor();
            op.setStrategy(DiscountStrategies::vip);
            return op;
        });
    }

    public static OrderProcessor getProcessor(String type) {
        return registry.getOrDefault(type, OrderProcessor::new).get();
    }
}

// DECORATOR
class Decorators {
    public static <T, R> Function<T, R> withLogging(Function<T, R> strategy) {
        return (T input) -> {
            System.out.println("[Log] Початок розрахунку для входу: " + input);
            R result = strategy.apply(input);
            System.out.println("[Log] Розрахунок завершено: " + result);
            return result;
        };
    }
}