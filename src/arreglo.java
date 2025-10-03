import java.util.Scanner;
public class arreglo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String [] apellido= {"Matias", "Perez", "Rodriguez"};
        for (int i = 0; i < apellido.length; i++) {
            System.out.println(apellido[i]);
        }
        double [] precio= new double[4];
        for (int i = 0; i < precio.length ; i++) {
            System.out.println("Digite precios");
            precio [i]= sc.nextDouble();
        }
        for (int i = 0; i < precio.length; i++) {
            System.out.println(precio[i]);
        }
        double suma=0;
        for (int i = 0; i < precio.length; i++) {
            suma += precio[i];
        }
        System.out.println(suma);
    }
}
