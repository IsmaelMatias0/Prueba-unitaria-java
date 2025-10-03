import java.util.Scanner;
public class vida2{
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Solicitar el largo y ancho del rectángulo
        System.out.print("Digite el largo del rectángulo: ");
        double largo = scanner.nextDouble();
        System.out.print("Digite el ancho del rectángulo: ");
        double ancho = scanner.nextDouble();
        // Calcular el área usando la primera función
        double area = calcularArea(largo, ancho);
        // Calcular el perímetro usando la segunda función
        double perimetro = calcularPerimetro(largo, ancho);
        // Mostrar los resultados
        System.out.println("El área del rectángulo es: " + area + " unidades cuadradas.");
        System.out.println("El perímetro del rectángulo es: " + perimetro + " unidades.");
    }

    // Función para calcular el área de un rectángulo
    public static double calcularArea(double largo, double ancho) {
        return largo * ancho; // El área de un rectángulo es largo * ancho
    }
    // Función para calcular el perímetro de un rectángulo
    public static double calcularPerimetro(double largo, double ancho) {
        return 2 * (largo + ancho); // El perímetro de un rectángulo es 2 * (largo + ancho)
    }
}
