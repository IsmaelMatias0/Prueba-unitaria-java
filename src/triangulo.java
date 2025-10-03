public class triangulo {
    public static void main(String[] args) {
        for (int i = 0; i < 5; i++) {
            for (int j = 5 - i - 1; j > 0; j--) {
                System.out.print(" ");
            }
            for (int j = 0; j < i + 3; j++) {
                System.out.print("*");
            }
            System.out.println("");
        }
    }
}