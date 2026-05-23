# Esquiva las Aves

**Integrantes:**
- Juan Alejandro Henao Alzate
- Mariana Gutiérrez Calle

**Docente:** Leonardo Montes
**Asignatura:** Programación Orientada a Objetos
**Universidad Autónoma de Manizales (UAM)**

## Descripción General

Esquiva las Aves es un videojuego 2D desarrollado en Java con Swing, usando el patrón arquitectónico **MVC (Modelo-Vista-Controlador)**. El jugador controla un avión que se desplaza entre tres carriles y debe sobrevivir el mayor tiempo posible esquivando palomas que caen desde la parte superior de la pantalla.

## Mecánicas del Juego

- **Carriles:** El avión salta instantáneamente entre 3 carriles usando las **flechas izquierda y derecha**.
- **Enemigos:** Tres palomas descienden simultáneamente. Chocar con una reduce 1 vida. El juego garantiza siempre al menos un carril libre.
- **Power-ups:** Aparecen cada 15 segundos en un carril aleatorio. Existen dos tipos:
  - ❤️ **Corazón (Vida):** otorga +1 vida (máximo 5) y +50 puntos.
  - 🛡️ **Estrella (Escudo):** otorga +20 puntos y activa un aura de invencibilidad ~4,5 s. Con el escudo activo, las colisiones destruyen la paloma y suman +10 puntos sin restar vidas.
- **Dificultad progresiva:** Cada 10 segundos el nivel sube y las palomas caen más rápido.
- **Ciclo día/noche:** El cielo se oscurece cada 20 segundos y luego amanece de nuevo.
- **Puntaje:** +10 puntos por cada segundo sobrevivido, más bonificaciones por power-ups.
- **Top 3 y Guardado:** Los 3 mejores puntajes se guardan de forma persistente en `puntajes.txt` y se muestran en la pantalla de Game Over.
- **Múltiples partidas:** Se puede jugar de nuevo sin cerrar la aplicación.

## Cómo ejecutar

1. Abrir el proyecto en **IntelliJ IDEA**.
2. Ejecutar la clase `vista.JuegoMain`.

## Estructura del proyecto

```
src/
├── modelo/        → Sprite, Ave, Jugador, PowerUp, ResourceLoader
├── controlador/   → Avion, Historial, SoundManager
└── vista/         → JuegoMain, PantallaInicio, PantallaInstrucciones, Tablero
resources/
├── images/        → sprites PNG (avion, ave, fondo, vida, escudo, logo)
└── sounds/        → efectos WAV (juego, colision, gameover, powerup)
```

## Requisitos Técnicos Aplicados

- **POO:** Herencia (`Avion`, `Ave` y `PowerUp` extienden `Sprite`), encapsulamiento, polimorfismo (`paintComponent` sobreescrito) y abstracción (`Sprite`, `ResourceLoader`).
- **Hilos:** `Thread` independientes en `SoundManager` para reproducir audio sin bloquear el hilo de eventos de Swing.
- **Timer:** `javax.swing.Timer` para el bucle de juego (15 ms), reloj, dificultad, puntaje y aparición de power-ups.
- **Recursos multimedia:** Sprites PNG con transparencia aplicada dinámicamente, y efectos de sonido WAV (inicio, durante el juego, colisión y game over).
- **Persistencia:** Archivo de texto (`puntajes.txt`) con una línea por jugador en formato `nombre,puntaje,tiempo`.
