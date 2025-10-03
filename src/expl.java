import java.util.Arrays;
import java.util.Scanner;
public class expl {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String[] numero = new String[10];
        for (int i = 0; i < numero.length; i++) {
            numero[i] = "-" + i;
            if (i % 2 != 0) {
                System.out.print(numero[i] + ", ");
            }
        }
        int [] nn = {21,33,1,-8};
        Arrays.sort(nn);
        for (int j : nn) {
            System.out.println(j);
        }
        // long
        long[] longArray = {10000000000L, 21L, -8L, 33L};
        Arrays.sort(longArray);
        System.out.println("\nlong array:");
        for (long value : longArray) {
            System.out.println(value);
        }

        // short
        short[] shortArray = {1200, -150, 33, 21};
        Arrays.sort(shortArray);
        System.out.println("\nshort array:");
        for (short value : shortArray) {
            System.out.println(value);
        }

        // byte
        byte[] byteArray = {12, 127, -128, 33};
        Arrays.sort(byteArray);
        System.out.println("\nbyte array:");
        for (byte value : byteArray) {
            System.out.println(value);
        }

        // float
        float[] floatArray = {21.5f, 33.3f, 1.0f, -8.8f};
        Arrays.sort(floatArray);
        System.out.println("\nfloat array:");
        for (float value : floatArray) {
            System.out.println(value);
        }

        // double
        double[] doubleArray = {21.5, 33.3, 1.0, -8.8};
        Arrays.sort(doubleArray);
        System.out.println("\ndouble array:");
        for (double value : doubleArray) {
            System.out.println(value);
        }

        // char
        char[] charArray = {'z', 'a', 'm', 'k'};
        Arrays.sort(charArray);
        System.out.println("\nchar array:");
        for (char value : charArray) {
            System.out.println(value);
        }
        String [] dias = {"hoy", "es", "un", "dia", "hermoso"};
        System.out.print(dias[4] +" " + dias[3] +" " + dias[1] +" " + dias[0]);

        int num=2;
        int [] arraymulti= {0,1,2,3,4,5,6,7,8,9};
        int resultado;
        for (int i = 0; i < arraymulti.length; i++) {
            resultado = num * i;
            System.out.println(arraymulti[i]+"x 2 = " + resultado);
        }

    }
}