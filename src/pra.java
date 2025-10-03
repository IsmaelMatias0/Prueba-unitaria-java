import javax.swing.*;
import java.util.Scanner;

public class pra {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String [] marcas= new String[3];
        for (int i = 0; i < marcas.length ; i++) {
           marcas[i] = JOptionPane.showInputDialog("Digite una marca");
        }
        for (int i = 0; i < marcas.length; i++) {
            System.out.println(marcas[i]);
        }
    }
}