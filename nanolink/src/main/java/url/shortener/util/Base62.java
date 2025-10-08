package url.shortener.util;

public class Base62 {
    private static final char[] ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
            .toCharArray();

    public static String encode(long value) {
        if (value == 0)
            return "0";
        StringBuilder sb = new StringBuilder(); 
        while (value > 0) {
            int idx = (int) (value % 62); // remainder in [0,61]
            sb.append(ALPHABET[idx]); // append the corresponding Base62 char
            value /= 62; // reduce the value for next iteration
        }
        // Reverse the string since remainders were added in reverse order
        return sb.reverse().toString();
    }
    
}

// Say we want to encode the number 125.

// 125%62=1→"1"
// 125/62=2
// 2%62=2→"2"

// String built = "12"(but reversed order, so we flip at end).
// Final result = "21"(Base62 representation of 125)
