package hk.edu.polyu.comp.comp2021.clevis.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
A utility class for common functions, like rounding.
 This class is final and has a private constructor to prevent instantiation.
 */
public final class Util {
    // The number of decimal places to round to, as per project spec.
    private static final int DECIMAL_PLACES = 2;

    //Private constructor to prevent instantiation of this utility class.
    private Util() {
        // Utility class
    }

    /**
     * Rounds a double value to 2 decimal places.
     *
     *
     * @param value The double value to round.
     * @return A string representation of the rounded value.
     */
    public static String round(double value) {
        BigDecimal bd =  new BigDecimal(Double.toString(value) );
        bd = bd.setScale(DECIMAL_PLACES,  RoundingMode.HALF_UP);
        return String.format("%." +  DECIMAL_PLACES + "f", bd) ;
    }
}

