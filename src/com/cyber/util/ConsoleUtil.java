package com.cyber.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public final class ConsoleUtil {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ConsoleUtil() {
    }

    public static int readInt(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Vui lòng nhập số hợp lệ.");
            }
        }
    }

    public static long readLong(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Vui lòng nhập số hợp lệ.");
            }
        }
    }

    public static BigDecimal readMoney(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Vui lòng nhập số tiền hợp lệ.");
            }
        }
    }

    public static BigDecimal readPositiveMoney(Scanner scanner, String message) {
        while (true) {
            BigDecimal value = readMoney(scanner, message);
            if (value.compareTo(BigDecimal.ZERO) > 0) {
                return value;
            }
            System.out.println("Giá trị phải lớn hơn 0.");
        }
    }

    public static String readRequiredString(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Không được để trống. Vui lòng nhập lại.");
        }
    }

    public static String readPassword(Scanner scanner, String message, int minLength) {
        while (true) {
            String value = readRequiredString(scanner, message);
            if (value.length() >= minLength) {
                return value;
            }
            System.out.println("Mật khẩu phải từ " + minLength + " ký tự. Vui lòng nhập lại.");
        }
    }

    public static String readPhoneNumber(Scanner scanner, String message) {
        while (true) {
            String value = readRequiredString(scanner, message);
            if (value.matches("0\\d{9,11}")) {
                return value;
            }
            System.out.println("Số điện thoại phải bắt đầu bằng số 0 và có từ 10 đến 12 chữ số.");
        }
    }

    public static String readOptionalString(Scanner scanner, String message, String currentValue) {
        System.out.print(message + " (" + currentValue + "): ");
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? currentValue : value;
    }

    public static BigDecimal readOptionalMoney(Scanner scanner, String message, BigDecimal currentValue) {
        while (true) {
            System.out.print(message + " (" + currentValue + "): ");
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                return currentValue;
            }
            try {
                BigDecimal money = new BigDecimal(value);
                if (money.compareTo(BigDecimal.ZERO) > 0) {
                    return money;
                }
                System.out.println("Giá trị phải lớn hơn 0.");
            } catch (NumberFormatException exception) {
                System.out.println("Vui lòng nhập số tiền hợp lệ.");
            }
        }
    }

    public static int readPositiveInt(Scanner scanner, String message) {
        while (true) {
            int value = readInt(scanner, message);
            if (value > 0) {
                return value;
            }
            System.out.println("Giá trị phải lớn hơn 0.");
        }
    }

    public static int readOptionalInt(Scanner scanner, String message, int currentValue) {
        while (true) {
            System.out.print(message + " (" + currentValue + "): ");
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                return currentValue;
            }
            try {
                int number = Integer.parseInt(value);
                if (number >= 0) {
                    return number;
                }
                System.out.println("Giá trị phải từ 0 trở lên.");
            } catch (NumberFormatException exception) {
                System.out.println("Vui lòng nhập số hợp lệ.");
            }
        }
    }

    public static LocalDateTime readDateTime(Scanner scanner, String message) {
        while (true) {
            System.out.print(message + " (yyyy-MM-dd HH:mm): ");
            try {
                return LocalDateTime.parse(scanner.nextLine().trim(), DATE_TIME_FORMATTER);
            } catch (DateTimeParseException exception) {
                System.out.println("Sai định dạng thời gian.");
            }
        }
    }

    public static void printMenuTable(String title, List<String> options) {
        int width = title.length();
        for (String option : options) {
            width = Math.max(width, option.length());
        }
        width += 6;

        String border = "+" + "-".repeat(width) + "+";
        System.out.println(border);
        System.out.println("| " + padRight(title, width - 2) + "|");
        System.out.println(border);
        for (String option : options) {
            System.out.println("| " + padRight(option, width - 2) + "|");
        }
        System.out.println(border);
    }

    public static void printDataTable(List<String> headers, List<List<String>> rows) {
        int[] widths = new int[headers.size()];
        for (int i = 0; i < headers.size(); i++) {
            widths[i] = headers.get(i).length();
        }

        for (List<String> row : rows) {
            for (int i = 0; i < headers.size(); i++) {
                String cell = i < row.size() ? row.get(i) : "";
                widths[i] = Math.max(widths[i], cell.length());
            }
        }

        String border = buildBorder(widths);
        System.out.println(border);
        System.out.println(buildRow(headers, widths));
        System.out.println(border);
        for (List<String> row : rows) {
            System.out.println(buildRow(row, widths));
        }
        System.out.println(border);
    }

    private static String buildBorder(int[] widths) {
        StringBuilder builder = new StringBuilder("+");
        for (int width : widths) {
            builder.append("-".repeat(width + 2)).append("+");
        }
        return builder.toString();
    }

    private static String buildRow(List<String> values, int[] widths) {
        StringBuilder builder = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++) {
            String value = i < values.size() ? values.get(i) : "";
            builder.append(" ").append(padRight(value, widths[i])).append(" |");
        }
        return builder.toString();
    }

    private static String padRight(String value, int width) {
        if (value.length() >= width) {
            return value;
        }
        return value + " ".repeat(width - value.length());
    }
}
