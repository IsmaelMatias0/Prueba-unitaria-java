import java.util.Scanner;
public class prac1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true){
        System.out.println("¿Qué tipo de artículo compró?");
        System.out.println("a. Frutas y Vegetales");
        System.out.println("b. Carnes");
        System.out.println("c. Delicateses");
        String op = sc.nextLine();
        switch (op) {
            case "a":
                System.out.println("¿Qué tipo de fruta compró?");
                System.out.println("Frutas exportadas (manzanas, uvas, peras) no tienen descuento y solo 10 libras se facturan.");
                System.out.println("¿Es una fruta roja (sí o no)?");
                String esRoja = sc.nextLine();
                System.out.println("Ingrese el precio por libra:");
                double precioFruta = sc.nextDouble();
                System.out.println("Ingrese la cantidad comprada (en libras):");
                int cantidadFruta = sc.nextInt();
                if (precioFruta <= 0 || cantidadFruta <= 0) {
                    System.out.println("Error: el precio y la cantidad deben ser mayores que cero.");
                } else if (cantidadFruta > 10 && (esRoja.equals("manzanas") || esRoja.equals("uvas") || esRoja.equals("peras"))) {
                    System.out.println("Frutas exportadas no aplican descuento y solo se facturan hasta 10 libras.");
                } else {
                    double montoBruto = precioFruta * cantidadFruta;
                    double descuento = esRoja.equals("sí") ? montoBruto * 0.20 : montoBruto * 0.05;
                    double montoNeto = montoBruto - descuento;

                    System.out.println("Monto bruto: " + montoBruto);
                    System.out.println("Descuento aplicado: " + descuento);
                    System.out.println("Monto neto a pagar: " + montoNeto);
                }
                continue;
            case "b":
                System.out.println("¿La carne es blanca (sí o no)?");
                String esBlanca = sc.nextLine();
                System.out.println("Ingrese el precio por libra:");
                double precioCarne = sc.nextDouble();
                System.out.println("Ingrese el peso total (en libras):");
                int pesoCarne = sc.nextInt();
                if (precioCarne <= 0 || pesoCarne <= 0) {
                    System.out.println("Error: el precio y el peso deben ser mayores que cero.");
                } else if (pesoCarne < 5 || pesoCarne > 20) {
                    System.out.println("El peso no cumple con las restricciones para aplicar descuento.");
                } else {
                    double montoBruto = precioCarne * pesoCarne;
                    double descuento = esBlanca.equals("sí") ? montoBruto * 0.10 : montoBruto * 0.08;
                    double montoNeto = montoBruto - descuento;
                    System.out.println("Monto bruto: " + montoBruto);
                    System.out.println("Descuento aplicado: " + descuento);
                    System.out.println("Monto neto a pagar: " + montoNeto);
                }
                continue;
            case "c":
                System.out.println("Ingrese el precio del artículo:");
                double precioDelicateses = sc.nextDouble();
                System.out.println("Ingrese la cantidad comprada:");
                int cantidadDelicateses = sc.nextInt();
                System.out.println("Ingrese el peso total (en libras):");
                int pesoDelicateses = sc.nextInt();
                if (precioDelicateses <= 0 || cantidadDelicateses <= 0 || pesoDelicateses <= 0) {
                    System.out.println("Error: los valores ingresados deben ser mayores que cero.");
                } else if (pesoDelicateses >= 2 && cantidadDelicateses >= 4) {
                    double montoBruto = precioDelicateses * cantidadDelicateses;
                    double descuento = montoBruto * 0.07;
                    double montoNeto = montoBruto - descuento;
                    System.out.println("Monto bruto: " + montoBruto);
                    System.out.println("Descuento aplicado: " + descuento);
                    System.out.println("Monto neto a pagar: " + montoNeto);
                } else {
                    System.out.println("La compra no cumple con las condiciones para aplicar descuento.");
                }
                continue;
            default:
                System.out.println("Opción no válida. Intente de nuevo.");
        }
    }
    }
}