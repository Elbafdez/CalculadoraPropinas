package calculadorapropinas;

//@author Elba Fernández
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

public class CalculadoraPropinas {

//================= VARIABLES GRÁFICAS =======================
    private JFrame frame;
    private JTextArea pantalla;
    private JButton[] botones;
    private String historial = ""; // Historial de texto en pantalla
    private String entradaUsuario = ""; // Texto escrito por el usuario (para no confundirlo con el del programa)

//================= VARIABLES ÚTILES =======================
    public double precioBase; // Precio del servicio sin propina
    public double porcentajePropina; // Porcentaje para calcular la propina
    public double precioPropina; // Valor del porcentaje de porpina sobre el precio base
    public double precioFinal; // Precio con propina incluída

//================= VARIABLES DE ESTADO =======================
    private int pidiendoPrecio = 0; // Controlamos los estados con numeros
    private int pidiendoPorcentaje = 1;
    private int enMenu = 2;
    private int estado = pidiendoPrecio; // Asignamos el estado al primero necesario (usamos cada uo como int, es decir pidiendoPrecio es como un 0)
    private int contadorEnter = 0; // Cuenta los enter sin datos para Easter Egg
    private boolean enJuego = false; // Variable que avisa del cambio al Easter Egg

//================= CONSTRUCTOR =======================
    public CalculadoraPropinas() {

        //---------- VENTANA PRINCIPAL ----------
        frame = new JFrame("Calculadora de propinas");
        frame.setSize(800, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Para que aparezca centrada
        frame.setLayout(new GridLayout(1, 2)); // Para dividir el jframe en dos mitades (pantalla y teclado)

        //---------- PANTALLA ----------
        pantalla = new JTextArea(); // Creamos un area de texto
        pantalla.setEditable(false); // Se usa para que no se pueda modificar el texto del programa
        pantalla.setLineWrap(true); // Se usa para que haga salto de linea al legar al final de la pantalla
        pantalla.setWrapStyleWord(true); // Se usa para que el salto de linea se haga entre palabras y no quede una palabra cortada
        pantalla.setFont(new Font("Monospaced", Font.PLAIN, 15)); // Le ponemos una tipografía y estilo
        pantalla.setForeground(Color.GREEN); // Le damos un color a la letra
        pantalla.setBackground(Color.BLACK); // Le damos color al fondo de la pantalla
        frame.add(new JScrollPane(pantalla)); // Para crear una barra de scroll en la pantalla

        //---------- TECLADO NUMÉRICO ----------
        JPanel panelTeclado = new JPanel(new BorderLayout()); // Creamos un panel para el teclado y enter

        botones = new JButton[16];
        JPanel teclado = new JPanel(new GridLayout(4, 4));
        String[] etiquetas = {
            "7", "8", "9", " 5%",
            "4", "5", "6", "10%",
            "1", "2", "3", "15%",
            "C", "0", ".", "20%"
        };

        for (int i = 0; i < etiquetas.length; i++) {
            botones[i] = new JButton(etiquetas[i]);
            botones[i].setFont(new Font("Monospaced", Font.PLAIN, 24));
            botones[i].setForeground(Color.GREEN);
            botones[i].setBackground(Color.DARK_GRAY);
            botones[i].addActionListener(new BotonListener()); // Configuramos los action listener a cada botón
            teclado.add(botones[i]); // Añadimos los botones al teclado
        }
        panelTeclado.add(teclado, BorderLayout.CENTER); // Añadimos el teclado al panel

        //---------- BOTON ENTER ----------  
        JButton enter = new JButton("ENTER");
        enter.setFont(new Font("Monospaced", Font.PLAIN, 24));
        enter.setForeground(Color.GREEN);
        enter.setBackground(Color.DARK_GRAY);
        enter.setPreferredSize(new Dimension(0, 60)); // Para darle un tamaño fijo
        enter.addActionListener(new BotonListener());
        panelTeclado.add(enter, BorderLayout.SOUTH); // Añadimos el boton enter al panel

        frame.add(panelTeclado); // Añadimos el panel teclado (con teclado y enter) al jframe y lo hacemos todo visible
        frame.setVisible(true);

        escribir("-$$$$ CALCULADORA DE PROPINAS $$$$-\n");
        preguntarPrecio(); //Hacemos la preguna y esperamos que el usuario escriba algo para iniciar el programa con el enter
        actualizarPantalla(); //Actualizamos la pantalla para mostrar todo
    }

//================= ACCIONES DE BOTONES =======================
    private class BotonListener implements ActionListener {

        @Override

        public void actionPerformed(ActionEvent e) {
            String comando = e.getActionCommand();
            
            if (enJuego) { // Si el Easter Egg está abierto, el teclado de la calculadora no hace nada
                return;
            }

            if (comando.matches("[0-9]") || comando.equals(".")) { // Si es un número de 0 a 9 o un "." se pasa por pantalla
                entradaUsuario = entradaUsuario + comando; // Se escribe despues de lo tecleado anteriormente (para que sea dinámico)

            } else if (comando.equals("C")) { // Si presionas C borra lo escrito por el usuario anteriormente
                entradaUsuario = "";

            } else if (comando.endsWith("%")) { // Cuando pulsamos cualquier boton que termine en "%" mientras estemos pidiendo el porcentaje (sino no funciona)
                if (estado == pidiendoPorcentaje) {
                    entradaUsuario = comando.replace("%", ""); // Eliminamos el "%" y lo tratamos como un número para las operaciones
                }

            } else if (comando.equals("ENTER")) { // Cuando pulsamos el enter llama a su método para cambiar de estado
                enter();
            }
            actualizarPantalla(); // Para actualizar la pantalla con cada interacion con los botones
        }
    }

//================= MÉTODO DE ENTER ======================= 
    private void enter() { // Procesa el cambio de estado y llama al metodo correspondiente según desde que momento del programa se presione el enter
        switch (estado) {
            case 0: // Estado pidiendoPrecio
                procesarPrecioBase();
                break;
            case 1: // Estado pidiendoPorcentaje
                comprobarContadorEnter(); // Comprobamos cuantos errores hay 
                procesarPorcentaje();
                break;
            case 2: // Estado enMenu
                comprobarContadorEnter();
                procesarMenu();
                break;
        }
        entradaUsuario = ""; // Borramos lo escrito por el usuario para la siguiente pregunta
    }

//================= MÉTODO PARA GESTIONAR PRECIO BASE ======================= 
    private void procesarPrecioBase() {

        escribir(entradaUsuario); // Dejamos escrito por pantalla lo que tecleó el usuario (para que se guarde en el historial)

        try {
            precioBase = Double.parseDouble(entradaUsuario); // Le damos el valor ecrito por el usuario a precioBase y comprobamos si hay algun error
            if (precioBase <= 0) {
                throw new NumberFormatException(); // Si el precio es menor de 0 salta el error
            }
            estado = pidiendoPorcentaje; // Si es todo correcto pasamos al siguiente estado y preguntamos por el porcentaje
            preguntarPorcentaje();

        } catch (NumberFormatException e) { // Gestionamos el error si saltó anteriormente
            escribir("ERROR: Tienes que escribir un precio valido (mayor que 0)."); // Mostramos el mensaje de error para el usuario
            preguntarPrecio(); // Vuelve a preguntar el precio. Cuando el usuario presione enter segurá en este estado, pidiendoPrecio, y volverá aquí como un bucle
        }
    }

//================= MÉTODO PARA GESTIONAR PORCENTAJE ======================= 
    private void procesarPorcentaje() {

        escribir(entradaUsuario); // Igual que con el precioBase dejamos escrito el porcentaje en el historial

        try {
            porcentajePropina = Double.parseDouble(entradaUsuario); // Le damos el valor del porcentaje escrito a la variable

            if (porcentajePropina < 0 || porcentajePropina > 100) { // Gestionamos el error si el porcentaje es menos que 0 o mayor de 100
                throw new NumberFormatException();
            }
            estado = enMenu; // Cambiamos de estado a menu si todo es correcto
            mostrarRecibo();

        } catch (NumberFormatException e) {
            contadorEnter++; // Aumentamos en 1 el error de porcentaje para el Easter Egg
            escribir("ERROR: El porcentaje tiene que ser un numero entre 0 y 100."); // Mostramos el mensaje de error
            preguntarPorcentaje(); // Si no llega a los 3 errores vuelve a preguntar porcentaje
        }
    }

//================= MÉTODO PARA ESCRIBIR RECIBO ======================= 
    private void mostrarRecibo() { // Metodo que escribe el recibo e inicia el menú

        calcularRecibo(); // Llamamos al método para obtener el precioFinal y el precioPropina

        // Escribimos el recibo con los datos obtenidos y lo guardamos en una variable
        String recibo = "======== RECIBO ========\n"
                + "Precio base:     " + String.format("%.2f", precioBase) + " €\n"
                + "Propina (" + porcentajePropina + "%): " + String.format("%.2f", precioPropina) + " €\n"
                + "TOTAL:           " + String.format("%.2f", precioFinal) + " €\n"
                + "========================";

        escribir("\n" + recibo); // Lo mostramos por pantalla
        guardarRecibo(recibo); // Y lo guardamos en un fichero .txt

        preguntarMenu(); // Al terminar damos la opción de abrir un nuevo cálculo o salir
    }

//================= MÉTODO PARA GUARDAR RECIBO ======================= 
    private void guardarRecibo(String recibo) {

        StringBuilder contenido = new StringBuilder();
        String linea;
        File archivo = new File("Recibos.txt");

        if (archivo.exists()) { // Si el fichero ya existe, leemos todo lo que tiene para dejarlo como está
            try {
                BufferedReader lector = new BufferedReader(new FileReader(archivo));
                while ((linea = lector.readLine()) != null) {
                    contenido.append(linea).append("\n"); // Copiamos las líneas antiguas
                }
                lector.close();
                
            } catch (IOException e) {
                escribir("ERROR: No se pudo leer el archivo.");
                return; // Salimos para no sobrescribir y perder los recibos anteriores
            }
        }
        
        contenido.append(recibo).append("\n\n");    // Añadimos el nuevo recibo debajo de los antiguos

        try {   // Escribir el contenido modificado de nuevo en el archivo
            BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo));
            escritor.write(contenido.toString());
            escritor.close();
            
        } catch (IOException e) {
            escribir("ERROR: No se pudo escribir en el archivo.");
        }
    }

//================= MÉTODO PARA EL MENÚ ======================= 
    private void procesarMenu() {
        escribir(entradaUsuario);

        try {
            int opcion = Integer.parseInt(entradaUsuario); // Le damos valor a la variable para saber la eleción

            if (opcion < 1 || opcion > 2) { // Si es diferente a 1 o 2 salta el error
                throw new NumberFormatException();
            }

            if (opcion == 1) { // Si pulsa 1 reiniciamos todo para el nuevo calculo

                contadorEnter = 0;
                estado = pidiendoPrecio;
                escribir("\n--- Nueva propina ---");
                preguntarPrecio(); // Iniciamos el bucle de programa haciendo la pregunta y espeando al enter

            } else { // Si es 2 sale del programa
                System.exit(0);
            }

        } catch (NumberFormatException e) { // Salta el error y muestra el mensaje
            contadorEnter++; // Aumentamos en 1 el error de porcentaje para el Easter Egg
            escribir("ERROR: Tienes que escoger 1 o 2.");
            preguntarMenu(); // Pregunta de nuevo el menú
        }
    }

//================= MÉTODO COMPROBAR ERRORES ======================= 
    private void comprobarContadorEnter() {
        if (contadorEnter >= 3) {
            iniciarEasterEgg();
        }
    }

//================= MÉTODOS DE EASTER EGG ======================= 
    private void iniciarEasterEgg() {

        escribir("\nAl programa no le gusta tu actitud...");
        contadorEnter = 0;
        enJuego = true;
        new EasterEgg(this); // Abre la ventana del Easter Egg y le pasa como referencia esta clase
    }

    //---------- AL TERMINAR EL JUEGO ---------- 
    public void terminarEasterEgg(double porcentajeFinal) {

        porcentajePropina = porcentajeFinal; // La propina se actualiza según tu puntuacion del juego
        enJuego = false;
        frame.toFront(); // Traemos esta ventana al frente

        escribir("\nHas salido del juego. Tu propina sera del " + porcentajePropina + "%.");

        estado = enMenu; // Cambia al menú
        mostrarRecibo(); // Muestra el recibo actualizado con el nuevo porcentaje
        actualizarPantalla(); // Actualizamos para mostrar todo lo escrito, ya que no se ha pulsado ningun boton
    }

//================= MÉTODOS DE TEXTO ======================= 
    private void escribir(String texto) { // Para trabajar con la pantalla y que se mantenga e texto anterior
        historial = historial + texto + "\n"; // Termina con un salto de línea para separar frases
    }

    private void actualizarPantalla() { // Muestra el historial + lo que se está tecleando
        pantalla.setText(historial + entradaUsuario + "_");
        pantalla.setCaretPosition(pantalla.getText().length()); // Baja la barra de scroll al final
    }

    //---------- METODOS DE PREGUNTAS ---------- 
    private void preguntarPrecio() {
        escribir("Teclee el precio del servicio y pulse ENTER:");
    }

    private void preguntarPorcentaje() {
        escribir("Teclee el % de propina deseado o uno de los % fijos, y pulse ENTER:");
    }

    private void preguntarMenu() {
        escribir("\nPulsa 1 para iniciar un nuevo calculo de propina o 2 para salir. Finaliza con ENTER:");
    }

//================= MÉTODO CALCULAR RECIBO =======================
    public void calcularRecibo() {
        precioPropina = precioBase * porcentajePropina / 100; // Fórmula de porcentaje
        precioFinal = precioBase + precioPropina; // Fórmula para precio final (con propina incluída)
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CalculadoraPropinas();
            }
        });
    }
}