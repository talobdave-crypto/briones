package basecalc;

import java.math.BigInteger;

public class BaseConverter {

    public static boolean validateInput(String value, int base) {
        try {
            new BigInteger(value.trim(), base);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static long convertToDecimal(String value, int base) {
        return new BigInteger(value.trim(), base).longValue();
    }

    public static String convertFromDecimal(long value) {
        return Long.toString(value);
    }

    public static String performArithmetic(String n1, String n2, int b1, int b2, String op) {
        BigInteger v1 = new BigInteger(n1.trim(), b1);
        BigInteger v2 = new BigInteger(n2.trim(), b2);
        BigInteger res = BigInteger.ZERO;
        switch (op) {
            case "+"  -> res = v1.add(v2);
            case "−"  -> res = v1.subtract(v2);
            case "×"  -> res = v1.multiply(v2);
            case "÷"  -> {
                if (v2.equals(BigInteger.ZERO)) throw new ArithmeticException("Division by zero");
                res = v1.divide(v2);
            }
        }
        return res.toString(10);
    }
}