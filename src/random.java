import java.util.Random;

public class random {
    public static void main(String[] args) {
        Random random= new Random();
        int aleatorio = random.nextInt(2);
        String resp = (aleatorio==0) ? "No": "Si";
        System.out.println(resp);
    }
}
