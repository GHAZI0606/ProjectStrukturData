/**
 * Exception yang dilempar ketika sebuah kata tidak ditemukan di dalam kamus
 * (yaitu ketika HashMap.get(k) mengembalikan null).
 */
public class WordNotFoundException extends Exception {

    public WordNotFoundException(String message) {
        super(message);
    }
}