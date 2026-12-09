package calculadorapropinas;

//@author Elba Fernández
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class EasterEgg extends JPanel {

//================= VARIABLES VENTANA Y TIMERS ======================= 
    private CalculadoraPropinas programaPrincipal; // Referencia al programa de la calculadora
    private JFrame ventana; // Ventana del Easter Egg
    private Timer timerJuego; // Mueve y repinta el juego (se usa en varios metodos)
    private Timer timerPorcentajes; // Crea los porcentajes cada segundo
    private Random random = new Random();

    private boolean terminado = false; // Evita llamar dos veces a terminar()

//================= VARIABLES DE JUEGO ======================= 
    private int[] porcentajes = {5, 10, 15, 20}; // Porcentajes que pueden caer
    private int xCesta = 160; // Posicion y tamaño de la cesta (que recoge porcentajes)
    private int yCesta = 330;
    private int anchoCesta = 80;
    private int altoCesta = 20;
    private boolean izquierda; // Variables de dirección
    private boolean derecha;

    private ArrayList<Porcentaje> listaPorcentajes = new ArrayList<>(); // Lista de porcentajes que están cayendo en el momento

    private int recogido = 0; // Puntos que llevas
    private int objetivo = 50; // Puntos a alcanzar para salir (sube si no se recoge nada)
    private int ticksSinRecoger = 0; // Cuenta cuanto tiempo llevas sin recoger

//================= CONSTRUCTOR =======================
    public EasterEgg(CalculadoraPropinas programaPrincipal) {

        this.programaPrincipal = programaPrincipal; // Hacemos referencia al programa de calculadora para poder llamarlo

        setFocusable(true); // Pone el foco en la pantalla para que al tocar teclas interactuen con el programa y no cambie de pestaña
        setBackground(Color.BLACK); // Fondo de pantalla en negro

        addKeyListener(new KeyAdapter() { // Para la detección de las flechas
            @Override
            public void keyPressed(KeyEvent e) { // Al pulsar las teclas el booleano de direcion pasa a true
                if (e.getKeyCode() == KeyEvent.VK_LEFT) { // Flecha izq
                    izquierda = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) { // Flecha dcha
                    derecha = true;
                }
            }

            public void keyReleased(KeyEvent e) { // Cuando dejamos de pulsar las teclas el booleano de direcion pasa a false
                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    izquierda = false;
                }
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    derecha = false;
                }
            }
        });

        //---------- VENTANA ---------- 
        ventana = new JFrame("CASTIGO");
        ventana.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // La X no cierra el programa (ya que no puedes cancelar el Easter Egg)
        ventana.add(this); // Metemos este panel dentro de la ventana
        ventana.setSize(400, 400); // Tamaño de la ventana
        ventana.setLocationRelativeTo(null); // Para centrar el Easter Egg en la pantalla
        ventana.setVisible(true);

        //---------- TIMER PORCENTAJES ---------- 
        timerPorcentajes = new Timer(1000, new ActionListener() { // Timer que spawnea los porcentajes cada segundo
            @Override
            public void actionPerformed(ActionEvent e) {
                int x = random.nextInt(getWidth() - 40); // Posicion aleatoria en x al spawnear
                int valor = porcentajes[random.nextInt(porcentajes.length)]; // Valor de porcentaje aleatorio entre los que hay
                listaPorcentajes.add(new Porcentaje(x, 0, valor)); // Añadimos el porcentaje a la lista y lo spawneamos en su posición
            }
        });
        timerPorcentajes.start(); // Iniciamos el timer

        //---------- TIMER JUEGO ---------- 
        timerJuego = new Timer(10, new ActionListener() { // Timer del juego que repinta y actualiza
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizar(); // Llama a la lógica del juego
                repaint(); // Y redibuja todo
            }
        });
        timerJuego.start(); // Inicia el timer
    }

//================= LÓGICA DE JUEGO ======================= 
    private void actualizar() {

        //---------- MOVIMIENTO CESTA ---------- 
        if (izquierda && xCesta > 0) {
            xCesta -= 4;
        }
        if (derecha && xCesta < getWidth() - anchoCesta) {
            xCesta += 4;
        }

        //---------- MOVIMIENTO PORCENTAJES E INTERSECCIONES ---------- 
        Rectangle colliderCesta = new Rectangle(xCesta, yCesta, anchoCesta, altoCesta); // Collider de la cesta (rectangulo de su tamaño)
        ArrayList<Porcentaje> porcentajesRemover = new ArrayList<>(); // Lista para borrar los porcentajes

        for (Porcentaje porcentajillo : listaPorcentajes) {
            porcentajillo.y += 2; // Cada porcentaje baja 2 píxeles
            Rectangle colliderPorcentaje = new Rectangle(porcentajillo.x, porcentajillo.y, 45, 25); // Collider del porcentaje

            if (colliderCesta.intersects(colliderPorcentaje)) { // Si la cesta intersecta con el porcentaje
                recogido += porcentajillo.valor; // Sumamos su valor a lo recogido
                ticksSinRecoger = 0; // Reiniciamos el contador del tiempo sin recoger
                porcentajesRemover.add(porcentajillo); // Lo añadimos a la lista para borrarlo

            } else if (porcentajillo.y > getHeight()) { // Si llega al suelo sin ser recogido
                porcentajesRemover.add(porcentajillo); // También se borra
            }
        }
        listaPorcentajes.removeAll(porcentajesRemover); // Eliminamos todos los porcentajes de la lista

        ticksSinRecoger++;
        if (ticksSinRecoger >= 500 && ticksSinRecoger % 100 == 0) {   // Si pasan 5s sin recoger (500 ticks), cada segundo (100 ticks) el objetivo sube un 5%
            objetivo += 5;
        }

        //---------- FIN DE JUEGO ---------- 
        if (objetivo >= 100) { // Si el objetivo llega a 100 (no se recogieron porcentajes)
            terminar(100); // Termina el juego y pasa un 100% de propina, se paga el doble

        } else if (recogido >= objetivo) { // Si llegas al objetivo, sea el que sea
            terminar(objetivo); // Termina el juego y pasa el objetivo como porcentaje de propina (mínimo un 50%, el inicial)
        }
    }

//================= METODO DE JUEGO TERMINADO ======================= 
    private void terminar(int porcentajeFinal) {
        if (terminado) { // Si ya habíamos terminado, no hacemos nada
            return;
        }
        terminado = true;
        timerJuego.stop(); // Paramos los dos timers
        timerPorcentajes.stop();
        ventana.dispose(); // Cerramos la ventana del Easter Egg
        programaPrincipal.terminarEasterEgg(porcentajeFinal); // Le devolvemos a la calculadora el porcentaje de propina
    }

//================= METODO DE DIBUJADO ======================= 
    @Override
    public void paintComponent(Graphics graficos) {
        super.paintComponent(graficos); // Limpia la pantalla anterior

        graficos.setFont(new Font("Monospaced", Font.BOLD, 16)); // Le damos una tipografía y estilo al texto
        graficos.setColor(Color.GREEN);
        graficos.drawString("RECOGIDO: " + recogido + "%", 10, 20); // Lo que llevas

        if (objetivo > 50) { // Si el objetivo supera el 50% (es decir está subiendo)
            graficos.setColor(Color.RED); // El texto se pone rojo
        } else { // Si el objetivo sigue en 50%
            graficos.setColor(Color.YELLOW); // El texto es amarillo
        }
        graficos.drawString("OBJETIVO: " + objetivo + "%", 10, 40); // Lo que te falta alcanzar

        graficos.setColor(Color.ORANGE);
        graficos.fillRect(xCesta, yCesta, anchoCesta, altoCesta); // Dibujamos la cesta de color naranja

        for (Porcentaje porcentajillo : listaPorcentajes) { // Dibujamos cada porcentaje que está cayendo
            graficos.setColor(Color.CYAN);
            graficos.drawString(porcentajillo.valor + "%", porcentajillo.x, porcentajillo.y + 20);
        }
    }

//================= CLASE PORCENTAJE =======================
    public class Porcentaje {

        private int x;  // Posiciones de cada porcentaje
        private int y;
        private int valor; // Valor de cada porcentaje

        //---------- CONSTRUCTOR ----------  
        public Porcentaje(int x, int y, int valor) {
            this.x = x;
            this.y = y;
            this.valor = valor;
        }
    }
}
