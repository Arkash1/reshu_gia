import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    // Включить/выключить отладку
    private static final boolean DEBUG = true;

    public static void main(String[] args) {
        String filePath = "src\\26.txt";

        DebugLogger logger = new DebugLogger(DEBUG);
        ArrayDebugPrinter arrayPrinter = new ArrayDebugPrinter(DEBUG);

        try {
            Result result = processFile(filePath, logger, arrayPrinter);
            System.out.println(result.total + " " + result.maxPrice);
        } catch (FileProcessingException | InvalidDataException e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }

    private static Result processFile(
            String filePath,
            DebugLogger logger,
            ArrayDebugPrinter arrayPrinter
    ) throws FileProcessingException, InvalidDataException {

        List<Double> pricesForDiscount = new ArrayList<>();
        double sum = 0.0;
        int n;

        try (BufferedReader br = Files.newBufferedReader(Paths.get(filePath))) {
            String firstLine = br.readLine();

            if (firstLine == null) {
                throw new InvalidDataException("Файл пустой.");
            }

            try {
                n = Integer.parseInt(firstLine.trim());
            } catch (NumberFormatException e) {
                throw new InvalidDataException("Первая строка должна содержать целое число n.");
            }

            logger.info("Количество чисел n = " + n);

            for (int i = 1; i <= n; i++) {
                String line = br.readLine();

                if (line == null) {
                    throw new InvalidDataException(
                            "Ожидалось " + n + " чисел после первой строки, но файл закончился раньше."
                    );
                }

                double num = parseDouble(line, i + 1);
                logger.value("Считано число", num);

                if (num < 51) {
                    sum += num;
                    logger.info("Цена < 51, добавляем без скидки. sum = " + sum);
                } else {
                    pricesForDiscount.add(num);
                    logger.info("Цена >= 51, добавляем в список скидок: " + num);
                }
            }

            // Проверка на лишние данные
            String extraLine;
            while ((extraLine = br.readLine()) != null) {
                if (!extraLine.trim().isEmpty()) {
                    throw new InvalidDataException("В файле больше данных, чем указано в n.");
                }
            }

        } catch (IOException e) {
            throw new FileProcessingException("Ошибка чтения файла: " + filePath, e);
        }

        // Сортировка по возрастанию
        Collections.sort(pricesForDiscount);
        arrayPrinter.print("Отсортированный список цен >= 51", pricesForDiscount);

        int discountedCount = pricesForDiscount.size() / 2;
        int maxPrice = 0;

        logger.info("Количество товаров со скидкой = " + discountedCount);

        for (int i = 0; i < pricesForDiscount.size(); i++) {
            double price = pricesForDiscount.get(i);

            if (i < discountedCount) {
                sum += price * 0.75;
                maxPrice = (int) Math.round(price);
                logger.info("Скидка 25% на " + price + ", sum = " + sum + ", maxPrice = " + maxPrice);
            } else {
                sum += price;
                logger.info("Без скидки: " + price + ", sum = " + sum);
            }
        }

        long total = Math.round(sum + 0.5);
        logger.info("Итоговая сумма = " + total);

        return new Result(total, maxPrice);
    }

    private static double parseDouble(String line, int lineNumber) throws InvalidDataException {
        try {
            return Double.parseDouble(line.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Некорректное число в строке " + lineNumber + ": " + line);
        }
    }
}

class Result {
    final long total;
    final int maxPrice;

    Result(long total, int maxPrice) {
        this.total = total;
        this.maxPrice = maxPrice;
    }
}

class DebugLogger {
    private final boolean enabled;

    public DebugLogger(boolean enabled) {
        this.enabled = enabled;
    }

    public void info(String message) {
        if (enabled) {
            System.out.println("[DEBUG] " + message);
        }
    }

    public void value(String name, Object value) {
        if (enabled) {
            System.out.println("[DEBUG] " + name + ": " + value);
        }
    }
}

class ArrayDebugPrinter {
    private final boolean enabled;

    public ArrayDebugPrinter(boolean enabled) {
        this.enabled = enabled;
    }

    public void print(String title, List<Double> list) {
        if (enabled) {
            System.out.println("[DEBUG] " + title + ": " + list);
        }
    }
}

class FileProcessingException extends Exception {
    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}

class InvalidDataException extends Exception {
    public InvalidDataException(String message) {
        super(message);
    }
}