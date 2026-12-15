package tool;

public class Text {
    public static String padSpaces(String in, int space, boolean dir) { // true = left align, false = right align
        String out = in;
        if (out.length()>=space) {
            return out;
        } else {
            if (dir) {
                while (out.length()<space) {
                    out = out.concat(" ");
                }
            } else {
                while (out.length()<space) {
                    out = " ".concat(out);
                }
            }

            return out;
        }
    }

    public static String capitalize(String in) {
        String out = in.substring(0,1).toUpperCase()+in.substring(1);
        for (int i = 1; i < in.length(); i++) {
            if (in.charAt(i)==' ') {
                out = out.substring(0,i+1)+out.substring(i+1,i+2).toUpperCase()+out.substring(i+2);
            }
        }
        return out;
    }

    public static String cash(double amount) {
        if (amount >= 0)
            return "$%,.2f".formatted(amount);
        else
            return "-$%,.2f".formatted(-amount);
    }
}
