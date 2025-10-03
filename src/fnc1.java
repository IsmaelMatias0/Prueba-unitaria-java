public class fnc1 {
    public static void mostrarMensaje(int n) {
        for (int i = 0; i < n; i++) {
            System.out.println("Soy un número activo");
        }
    }
    public static void main(String[] args) {
        // Ejemplo: Llamar a la función con un número N
        int numero = 5; // Cambia este valor para probar con otros números
        mostrarMensaje(numero);
    }
}
