package converter;

import java.math.BigInteger;

public class DecimalConverter {
	private static final BigInteger MAX_MANTISSA = new BigInteger("2").pow(96).subtract(BigInteger.ONE);
	private static final int MAX_SCALE = 28;

	public static int[] decimalToBits(String decimalStr) {
		int[] bits = new int[4]; // [0, 0, 0, 0]

		try {
			if (decimalStr == null || decimalStr.isEmpty()) {
				return bits;
			}

			// 1. Очищаем строку от пробелов и запятых
			String cleanStr = decimalStr.replace(" ", "").replace(",", "");

			// 2. Проверяем знак
			boolean isNegative = cleanStr.startsWith("-");
			if (isNegative) {
				cleanStr = cleanStr.substring(1); // убираем минус
			}

			// 3. Разделяем целую и дробную части
			int scale = 0; // количество знаков после запятой
			String mantissaStr = cleanStr; // строка без точки

			if (cleanStr.contains(".")) {
				String[] parts = cleanStr.split("\\.");
				String integerPart = parts[0];
				String fractionalPart = parts[1];

				// Если целая часть пустая, ставим "0"
				if (integerPart.isEmpty()) {
					integerPart = "0";
				}

				// Убираем незначащие нули в конце дробной части
				while (fractionalPart.endsWith("0") && fractionalPart.length() > 1) {
					fractionalPart = fractionalPart.substring(0, fractionalPart.length() - 1);
				}

				scale = fractionalPart.length(); // сколько цифр после запятой
				mantissaStr = integerPart + fractionalPart; // склеиваем в одно число
			}

			// 4. Ограничиваем scale максимальным значением 28
			if (scale > MAX_SCALE) {
				scale = MAX_SCALE;
			}

			// 5. Преобразуем строку в число (BigInteger для больших чисел)
			BigInteger mantissa = new BigInteger(mantissaStr);

			// 6. Проверяем, не превышает ли мантисса максимальное значение (2^96 - 1)
			if (mantissa.compareTo(MAX_MANTISSA) > 0) {
				mantissa = MAX_MANTISSA;
			}

			// 7. Разбиваем 96-битную мантиссу на 3 части по 32 бита
			// bits[0] - младшие 32 бита (биты 0-31)
			// bits[1] - средние 32 бита (биты 32-63)
			// bits[2] - старшие 32 бита (биты 64-95)

			// Получаем младшие 32 бита
			BigInteger mask32 = new BigInteger("FFFFFFFF", 16);
			bits[0] = mantissa.and(mask32).intValue();

			// Получаем средние 32 бита (сдвигаем на 32 вправо и берем младшие 32)
			bits[1] = mantissa.shiftRight(32).and(mask32).intValue();

			// Получаем старшие 32 бита (сдвигаем на 64 вправо и берем младшие 32)
			bits[2] = mantissa.shiftRight(64).and(mask32).intValue();

			// 8. Формируем служебный бит bits[3]
			// bits[3] содержит:
			// - бит 31: знак (1 = минус, 0 = плюс)
			// - биты 16-23: scale (количество знаков после запятой)
			bits[3] = 0;

			// Устанавливаем знак
			if (isNegative) {
				bits[3] |= (1 << 31); // устанавливаем 31-й бит в 1
			}

			// Устанавливаем scale (сдвигаем на 16 бит влево)
			bits[3] |= (scale << 16);

		} catch (NumberFormatException e) {
			// Если ошибка парсинга, возвращаем все нули
			System.err.println("Ошибка конвертации: " + e.getMessage());
		}

		return bits;
	}

	public static String bitsToDecimal(int[] bits) {
		// 1. Собираем 96-битную мантиссу из трех 32-битных частей
		// bits[0] - младшие 32 бита
		// bits[1] - средние 32 бита
		// bits[2] - старшие 32 бита

		// Преобразуем каждый int в беззнаковый long (32 бита)
		long low = bits[0] & 0xFFFFFFFFL; // младшие 32 бита
		long mid = bits[1] & 0xFFFFFFFFL; // средние 32 бита
		long high = bits[2] & 0xFFFFFFFFL; // старшие 32 бита

		// Собираем 96-битное число: (high << 64) | (mid << 32) | low
		// Но так как в Java нет 96-битного типа, используем BigInteger
		BigInteger mantissa = BigInteger.valueOf(high)
				.shiftLeft(64) // high << 64
				.add(BigInteger.valueOf(mid).shiftLeft(32)) // mid << 32
				.add(BigInteger.valueOf(low)); // + low

		// 2. Извлекаем знак (31-й бит bits[3])
		int signBit = (bits[3] >> 31) & 1; // 1 = минус, 0 = плюс

		// 3. Извлекаем scale (биты 16-23 bits[3])
		int scale = (bits[3] >> 16) & 0xFF; // от 0 до 255, но используем 0-28

		// 4. Если мантисса равна 0, возвращаем "0" или "-0"
		if (mantissa.equals(BigInteger.ZERO)) {
			return signBit == 1 ? "-0" : "0";
		}

		// 5. Преобразуем мантиссу в строку
		String mantissaStr = mantissa.toString();
		String result;

		// 6. Добавляем десятичную точку если нужно
		if (scale > 0) {
			if (mantissaStr.length() > scale) {
				// Число больше 1: "12345" при scale=2 -> "123.45"
				String integerPart = mantissaStr.substring(0, mantissaStr.length() - scale);
				String fractionalPart = mantissaStr.substring(mantissaStr.length() - scale);

				// Убираем незначащие нули в конце дробной части
				while (fractionalPart.endsWith("0")) {
					fractionalPart = fractionalPart.substring(0, fractionalPart.length() - 1);
				}

				// Если дробная часть пустая, возвращаем только целую часть
				if (fractionalPart.isEmpty()) {
					result = integerPart;
				} else {
					result = integerPart + "." + fractionalPart;
				}
			} else {
				// Число меньше 1: "123" при scale=4 -> "0.0123"
				int zerosNeeded = scale - mantissaStr.length();
				String fractionalPart = "0".repeat(zerosNeeded) + mantissaStr;

				// Убираем незначащие нули в конце
				while (fractionalPart.endsWith("0")) {
					fractionalPart = fractionalPart.substring(0, fractionalPart.length() - 1);
				}

				result = "0." + fractionalPart;
			}
		} else {
			// Без дробной части
			result = mantissaStr;
		}

		// 7. Добавляем знак минус если нужно
		return signBit == 1 ? "-" + result : result;
	}
}