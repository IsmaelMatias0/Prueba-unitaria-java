import java.util.Scanner;
public class fnc3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Solicitar el primer número
        System.out.print("Digite el primer número: ");
        int numero1 = scanner.nextInt();
        // Solicitar el segundo número
        System.out.print("Digite el segundo número: ");
        int numero2 = scanner.nextInt();
        // Solicitar el tercer número
        System.out.print("Digite el tercer número: ");
        int numero3 = scanner.nextInt();
        // Llamar a la función para calcular el máximo
        int maximo = calcularMaximo(numero1, numero2, numero3);
        // Mostrar el resultado
        System.out.println("El número máximo es: " + maximo);
    }
    // Función para calcular el máximo de tres números
    public static int calcularMaximo(int a, int b, int c) {
        int max = a; // Asumimos que el primero es el mayor inicialmente
        if (b > max) {
            max = b; // Actualizamos si el segundo es mayor
        }
        if (c > max) {
            max = c; // Actualizamos si el tercero es mayor
        }
        return max;
    }
}
