# Informe de Zona Cero


Zona Cero sigue a un superviviente que atraviesa una ciudad infestada hasta
alcanzar la zona verde de evacuacion. Se juega con las flechas y Espacio.
La partida termina al evacuar o perder las tres vidas. Los obstaculos
interiores bloquean el movimiento y quitan una vida al chocar. El jugador
puede rodearlos durante los dos segundos de invulnerabilidad. Los muros
laterales solo bloquean. El dano por choque sustituye la derrota inmediata
descrita en la pagina 9 del PDF. Cuando un zombi golpea al jugador, retrocede
y tarda un momento en reanudar la persecucion, dejando espacio para dispararle.

- El jugador se mueve en ocho direcciones. Espacio apunta al zombi visible
  mas cercano, aunque este a un lado o detras. Abajo + Espacio fuerza el
  disparo hacia atras. Adelantar a un zombi conserva su posicion, vida y
  persecucion. El disparo multidireccional amplia la regla frontal del PDF.
- El comun es el enemigo base, el corredor se acerca mas rapido y el mutante
  resiste tres impactos. La lista de Enemigo contiene los tres tipos y usa
  el metodo de dibujo sobrescrito de cada uno. Los objetos comparten Item:
  el suministro suma puntos y Botiquin sobrescribe el efecto para recuperar
  una vida hasta el maximo de tres.
- La primera oleada sale a los 250 px. Cada oleada usa una de cuatro
  formaciones predefinidas en los corredores laterales. La cantidad y los
  tipos de enemigo se programan por nivel. Los nuevos enemigos ganan
  18 puntos porcentuales de velocidad base por nivel. Cada 850 px aumenta
  el nivel, hasta cuatro, con oleadas de 4 a 7 enemigos e intervalos de
  220, 195, 170 y 145 px.
- La matriz del Tile Map reserva los corredores laterales. El alambre de
  cuchillas, los derrames y los transformadores se activan al acercarse la
  camara y se retiran
  al quedar detras de la pantalla. Las posiciones se sortean al iniciar.
- La clasificacion guarda hasta diez puntajes en TXT. Al terminar, si el
  resultado califica se guarda automaticamente como Superviviente. Sigue
  leyendo los nombres existentes y el formato antiguo de solo puntajes.
  El guardado automatico sustituye el dialogo descrito en el PDF.
- Los potenciadores duran diez segundos y no se acumulan. Impulso acelera
  al jugador un 35%; Rafaga activa el disparo automatico al mantener Espacio;
  Municion pesada hace tres puntos de dano y tambien permite fuego automatico.
  Cada poder atrae de uno a tres refuerzos inmediatos, agrega ese mismo
  numero a las oleadas mientras esta activo y acelera a la horda entre
  un 10% y un 30%.
- Java 25, JavaFX 13, Canvas, GraphicsContext y AnimationTimer. Los PNG
  Top-down Shooter de Kenney (CC0) se cargan al inicio en un HashMap,
  junto con los obstaculos y el fondo de portada de ImageGen.
  Tile sobrecarga pintar para dibujar con o sin desplazamiento de camara.
  Tambien concentra la comprobacion geometrica que usa la persecucion.

El reto principal fue combinar movimiento libre, colisiones y una camara
que solo avanza. Verificar la trayectoria permite que los zombis persigan
en diagonal en espacios libres y rodeen los obstaculos cuando se cruzan.
La compilacion limpia y las pruebas funcionales y de dibujo pasaron.
La dificultad de una partida completa queda para prueba manual.

