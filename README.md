# Calculadora de Propinas

> Calculadora de propinas con interfaz gráfica desarrollada en Java, con un Easter Egg escondido en forma de minijuego.

<img width="977" height="482" alt="image" src="https://github.com/user-attachments/assets/f5736b6b-a45c-4968-9bea-5e20b3147123" />

## Sobre el programa

**Calculadora de Propinas** es una aplicación de escritorio que calcula cuánto dejar de propina a partir del precio de un servicio o producto y de un porcentaje elegido por el usuario.

El programa va preguntando los datos y el usuario responde con un teclado numérico en pantalla. Se puede elegir uno de los porcentajes fijos (**5%, 10%, 15% y 20%**) o escribir cualquier otro. Al terminar, muestra un recibo con el precio base, la propina y el total, y permite hacer otro cálculo o salir.

---

## Desarrollo

La idea era tenerlo todo en una misma ventana. A un lado, una pantalla donde el programa pregunta y el usuario ve lo que escribe, como si de un chat se tratase; al otro lado, el teclado para poder responder. De esta forma, las preguntas, las respuestas y el recibo final aparecen en el mismo sitio, uno debajo de otro.

En cuanto al diseño, se buscó un aspecto retro, como el de una terminal antigua, con fondo oscuro y letras en verde. No se ha usado ninguna imagen: todo, incluido el minijuego, está dibujado con código.

Cada vez que se calcula una propina, el recibo se guarda en un archivo `Recibos.txt` dentro de la carpeta del proyecto. Si se hacen más cálculos, los nuevos recibos se van añadiendo al mismo archivo, uno debajo de otro, de modo que queda un historial con todos ellos.

El programa también esconde un **Easter Egg**. Para llegar a él hay que equivocarse **tres veces** al introducir los datos, por ejemplo pulsando ENTER sin escribir nada. Al tercer fallo, el programa abrirá una ventana llamada **CASTIGO**, un minijuego en el que caen porcentajes desde la parte superior de la pantalla y hay que recogerlos moviendo una cesta con las flechas del teclado.</p>
      <p>Para salir del juego hay que llegar a un objetivo del **50%** recogiendo dichos porcentajes. Si pasa un rato sin recoger nada, el objetivo empieza a subir poco a poco, y si llega al **100%**, el juego se cierra solo y se paga el doble del precio original. El objetivo con el que se sale del juego se convierte en el porcentaje de propina del recibo, así que el usuario no elige cuánto paga: lo decide el castigo.

<p align="center">
  <img width="276" height="280" alt="image" src="https://github.com/user-attachments/assets/f68962ad-02e6-480d-8935-f863fa29b818" />
</p>

---

## Contexto del proyecto

Este proyecto se realizó como actividad académica para la asignatura de Programación del ciclo de Desarrollo de Aplicaciones Multiplataforma del Instituto Karbo.

Se partió de varios programas realizados anteriormente durante el curso, de los que se reutilizaron y adaptaron distintas partes: una calculadora con interfaz gráfica, un conversor de temperatura con menú y control de errores, y un juego de recoger frutas con una cesta, el cual dio lugar al Easter Egg.

Para ejecutarlo, abre el proyecto con **NetBeans** y ejecuta la clase `CalculadoraPropinas`.
