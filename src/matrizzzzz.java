import javax.swing.*;
import java.util.Scanner;
public class matrizzzzz {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int matriz [][], nfila, ncolumn;
        nfila = Integer.parseInt(JOptionPane.showInputDialog("Digite el numero de filas"));
        ncolumn = Integer.parseInt(JOptionPane.showInputDialog("Digite el numero de columnas"));
        matriz= new int [nfila][ncolumn];
        System.out.println("Digite la matriz: ");
        for (int i = 0; i < nfila; i++) {
            for (int j = 0; j < ncolumn; j++) {
                System.out.print("Matriz ["+i+"]" + "["+j+"]: " );
                matriz[i][j] = sc.nextInt();
            }
        }
        for (int i = 0; i < nfila; i++) {
            for (int j= 0; i < ncolumn; i++){
                System.out.println(matriz[i][j]);
            }
            System.out.println("");
        }
    }
}