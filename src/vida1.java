import java.util.Scanner;
public class vida1 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Solicitar el peso del usuario
        System.out.print("Digite su peso en kilogramos (kg): ");
        double peso = scanner.nextDouble();
        // Solicitar la altura del usuario
        System.out.print("Digite su altura en metros (m): ");
        double altura = scanner.nextDouble();
        // Calcular el IMC
        double imc = calcularIMC(peso, altura);
        // Obtener la clasificación del IMC
        String clasificacion = clasificarIMC(imc);
        // Mostrar los resultados
        System.out.println("\nSu IMC es: " + imc);
        System.out.println("Clasificación: " + clasificacion);
    }
    // Función para calcular el IMC
    public static double calcularIMC(double peso, double altura) {
        return peso / (altura * altura);
    }
    // Función para clasificar el IMC
    public static String clasificarIMC(double imc) {
        if (imc < 18.5) {
            return "Bajo peso";
        } else if (imc >= 18.5 && imc < 24.9) {
            return "Peso normal";
        } else if (imc >= 25 && imc < 29.9) {
            return "Sobrepeso";
        } else {
            return "Obesidad";
        }
    }
}
