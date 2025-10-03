import javax.swing.*; // Importa la librería para cuadros de diálogo

public class fnnomina {
    public static void main(String[] args) {
        // Solicitar el nombre del empleado
        String nombre = JOptionPane.showInputDialog("Digite el nombre:");

        // Solicitar el sueldo bruto e ingresarlo como número
        String sueldobruto = JOptionPane.showInputDialog("Digite el sueldo bruto:");
        double sueldoBruto = Double.parseDouble(sueldobruto);

        // Crear una instancia de la clase fnnomina para llamar los métodos
        fnnomina nomina = new fnnomina();

        // Calcular descuentos
        double descuentoSFS = nomina.SFS(sueldoBruto); // Seguro Familiar de Salud (3.04%)
        double descuentoAFP = nomina.AFP(sueldoBruto); // Fondo de Pensiones (2.87%)
        double descuentoISR = sueldoBruto > 36000 ? nomina.IRS(sueldoBruto) : 0; // Impuesto Sobre la Renta
        double descuentoPrestamo = 0;

        // Preguntar si el empleado tiene préstamo
        String tienePrestamo = JOptionPane.showInputDialog("¿Tiene préstamo? (si/no):");
        if (tienePrestamo.equalsIgnoreCase("si")) {
            String montoPrestamoStr = JOptionPane.showInputDialog("Digite el monto del préstamo:");
            double montoPrestamo = Double.parseDouble(montoPrestamoStr);
            descuentoPrestamo = nomina.PRESTAMO(montoPrestamo); // Calcular descuento por préstamo
        }

        double descuentoFarmacia = 0;
        // Preguntar si el empleado tiene gastos en farmacia
        String tieneFarmacia = JOptionPane.showInputDialog("¿Tiene gasto en farmacia? (si/no):");
        if (tieneFarmacia.equalsIgnoreCase("si")) {
            String montoFarmaciaStr = JOptionPane.showInputDialog("Digite el monto del gasto en farmacia:");
            double montoFarmacia = Double.parseDouble(montoFarmaciaStr);
            descuentoFarmacia = nomina.FARMACIA(montoFarmacia); // Calcular descuento por farmacia
        }

        // Calcular el total de descuentos y el sueldo neto
        double totalDescuentos = descuentoSFS + descuentoAFP + descuentoISR + descuentoPrestamo + descuentoFarmacia;
        double sueldoNeto = sueldoBruto - totalDescuentos;

        // Mostrar los resultados en un cuadro de diálogo
        JOptionPane.showMessageDialog(null,
                "Nombre: " + nombre +
                        "\nSueldo Bruto: RD$ " + sueldoBruto +
                        "\nDescuento SFS (3.04%): RD$ " + descuentoSFS +
                        "\nDescuento AFP (2.87%): RD$ " + descuentoAFP +
                        "\nDescuento ISR: RD$ " + descuentoISR +
                        "\nDescuento Préstamo: RD$ " + descuentoPrestamo +
                        "\nDescuento Farmacia: RD$ " + descuentoFarmacia +
                        "\nTotal Descuentos: RD$ " + totalDescuentos +
                        "\nSueldo Neto: RD$ " + sueldoNeto
        );
    }

    // Método para calcular el descuento del Seguro Familiar de Salud (SFS)
    public double SFS(double sueldo) {
        return sueldo * 0.0304;
    }

    // Método para calcular el descuento de la Administradora de Fondos de Pensiones (AFP)
    public double AFP(double sueldo) {
        return sueldo * 0.0287;
    }

    // Método para calcular el Impuesto Sobre la Renta (ISR) según el excedente del salario
    public double IRS(double sueldo) {
        double excedente = sueldo - 416220 / 12; // Se calcula la parte gravable del sueldo mensual
        if (excedente <= 0) return 0;
        else if (excedente <= 8331) return excedente * 0.15;
        else if (excedente <= 13875) return (8331 * 0.15) + ((excedente - 8331) * 0.20);
        else return (8331 * 0.15) + ((13875 - 8331) * 0.20) + ((excedente - 13875) * 0.25);
    }

    // Método para calcular la cuota mensual de un préstamo con una tasa de interés del 12% anual
    public double PRESTAMO(double monto) {
        double tasaMensual = 0.12 / 12;
        return (monto * tasaMensual) / (1 - Math.pow(1 + tasaMensual, -12));
    }

    // Método para calcular el descuento mensual por gastos en farmacia (se divide entre 12 meses)
    public double FARMACIA(double monto) {
        return monto / 12;
    }
}
