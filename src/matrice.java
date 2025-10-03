import java.util.Scanner;

public class matrice {
    public static void main(String[] args) {
        // Declarar la matriz de meses y días
        String[][] meses = {
                {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"},
                {"lunes", "martes", "miércoles", "jueves", "viernes"}
        };
        for (String [] mese : meses){
            for (String mesei : mese){
                System.out.println(mesei);
            }
        }
        System.out.println(" ");

        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("Digite el índice del mes (0-11):");
            int res = sc.nextInt();


            if (res < 0 || res > 11) {
                System.out.println("Índice de mes inválido. Debe estar entre 0 y 11.");
                return;
            }


            System.out.println("Digite el índice del día (0-4):");
            int res2 = sc.nextInt();

            if (res2 < 0 || res2 > 4) {
                System.out.println("Índice de día inválido. Debe estar entre 0 y 4.");
                return;
            }
            System.out.println("El mes es " + meses[0][res] + " y el día es " + meses[1][res2]);
        } catch (Exception e) {
            System.out.println("Entrada inválida. Por favor, ingrese números enteros.");
        }
    }
}
