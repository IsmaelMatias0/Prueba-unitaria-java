import java.util.Scanner;
public class fnc2 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Solicitar el primer número
        System.out.print("Digite el primer número: ");
        int numero1 = scanner.nextInt();

        // Solicitar el segundo número
        System.out.print("Digite el segundo número: ");
        int numero2 = scanner.nextInt();

        // Llamar a la función para calcular el máximo
        int maximo = calcularMaximo(numero1, numero2);

        // Mostrar el resultado
        System.out.println("El número máximo es: " + maximo);
    }
    // Función para calcular el máximo de dos números
    public static int calcularMaximo(int a, int b) {
        return (a > b) ? a : b;
    }
}