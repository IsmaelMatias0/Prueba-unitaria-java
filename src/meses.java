import java.util.Scanner;
public class meses{
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("digite el numero del mes");
        int a = sc.nextInt();
        String[] meses = {"","Enero", "Febrero", "Marzo","Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
        System.out.println(meses[a]);
    }
}
