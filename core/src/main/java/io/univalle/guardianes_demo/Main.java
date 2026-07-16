package io.univalle.guardianes_demo;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.audio.Music;

public class Main extends ApplicationAdapter {
    // =====================================================
    // TAMAÑO DEL MUNDO
    // =====================================================
    //Define de forma fija el ancho para todas las plataformas
    private static final int ANCHO_MUNDO = 1820;
    //Define de forma fija el alto para todas las plataformas
    private static final int ALTO_MUNDO = 1040;

    // =====================================================
    // OBJETOS DE DIBUJO
    // =====================================================

    //Lapiz que dibuja
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private FitViewport viewport;

    // =====================================================
    // RECURSOS GRÁFICOS
    // =====================================================

    private Texture fondo;

    private Texture[] personajeWalk;
    private Texture[] personajeJump;
    private Texture[] personajeCrouch;

    private Texture[] bloques;

    private Texture personajeActual;

    // -----------------------------------------------------
    // Botones táctiles
    // -----------------------------------------------------
    private Texture btnIzquierdaActivo;
    private Texture btnIzquierdaInactivo;
    private Texture btnDerechaActivo;
    private Texture btnDerechaInactivo;
    private Texture btnArribaActivo;
    private Texture btnArribaInactivo;
    private Texture btnAbajoActivo;
    private Texture btnAbajoInactivo;
    private Texture pantallaVictoria;
    // =====================================================
// MONEDAS
// =====================================================

    private Texture moneda;

    private Array<Rectangle> monedas;

    private int monedasRecolectadas = 0;
    private Rectangle btnVolverJugar;
    private Rectangle btnSalirVictoria;
    private Music musicaFondo;
    private Rectangle rectBtnIzquierda;
    private Rectangle rectBtnDerecha;
    private Rectangle rectBtnArriba;
    private Rectangle rectBtnAbajo;

    private boolean botonIzquierdaActivo = false;
    private boolean botonDerechaActivo = false;
    private boolean botonArribaActivo = false;
    private boolean botonAbajoActivo = false;

    private boolean arribaPresionadoAnterior = false;
    private Vector3 tempCoords = new Vector3();

    // =====================================================
    // POSICIÓN Y TAMAÑO DEL PERSONAJE
    // =====================================================

    //El personaje inicia en la coordenada (150,370)
    private float posXPersonaje = 450;
    private float posYPersonaje = 1070;

    //El personaje mide 50 de ancho por 70 de alto
    private float ancho = 120;
    private float altoNormal = 200;
    //tamaño del personaje al agacharse
    private float altoCrouch = 150;

    //velocidad a la que se mueve el personaje 200 frames por seg.
    private float velocidadMovimiento = 300f;

    // =====================================================
    // CONSTANTES DE FÍSICA
    // =====================================================

    private static final float GRAVEDAD = -1000f;
    private static final float VELOCIDAD_SALTO = 450f;

    // =====================================================
    // CONTROL DE SALTO
    // =====================================================

    private boolean estaSaltando = false;
    private float velocidadY = 0f;
    // Doble salto
    private int saltosRealizados = 0;
    private static final int MAX_SALTOS = 2;
    // =====================================================
    // CONTROL DE AGACHARSE
    // =====================================================

    private boolean estaAgachado = false;

    // =====================================================
    // CONTROL DE MOVIMIENTO
    // =====================================================

    private boolean seEstaMoviendo = false;
    private boolean mirandoDerecha = true;

    // =====================================================
    // ANIMACIÓN
    // =====================================================

    private int frameActual = 0;

    private float tiempoAnimacion = 0;
    private float tiempoEntreFrames = 0.15f;

    private int jumpFrameIndex = 0;
    private int crouchFrameIndex = 0;

    // =====================================================
    // PLATAFORMAS
    // =====================================================
    private Rectangle meta;
    private Texture banderaMeta;
    private boolean juegoGanado = false;
    private Array<Rectangle> plataformas;
    private Array<Integer> plataformasTipo;
    // =====================================================
// PANTALLAS
// =====================================================

    private Texture pantallaSalida;

    private boolean mostrarPantallaSalida = false;

    // =====================================================
    // CREATE
    // =====================================================

    @Override
    public void create() {

        batch = new SpriteBatch();

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            ANCHO_MUNDO,
            ALTO_MUNDO,
            camera
        );

        viewport.apply();

        camera.position.set(
            ANCHO_MUNDO / 2f,
            ALTO_MUNDO / 2f,
            0
        );
        btnVolverJugar = new Rectangle(
            120,
            130,
            360,
            360
        );

        btnSalirVictoria = new Rectangle(
            1340,
            130,
            360,
            360
        );
        camera.update();
        moneda = new Texture("coin.png");
        pantallaSalida = new Texture("salida.png");
        pantallaVictoria = new Texture("victoria.png");
        btnVolverJugar = new Rectangle(120,130,360,360);
        btnSalirVictoria = new Rectangle(1340,130,360,360);

        inicializarPlataformas();

        fondo = new Texture("background.png");
        musicaFondo = Gdx.audio.newMusic(Gdx.files.internal("musica.ogg"));
        musicaFondo.setLooping(true);   // Repetir infinitamente
        musicaFondo.setVolume(1.0f);    // Volumen entre 0 y 1
        musicaFondo.play();
        monedas = new Array<>();

        monedas.add(new Rectangle(720, 470, 40, 40));
        monedas.add(new Rectangle(820, 520, 40, 40));
        monedas.add(new Rectangle(920, 570, 40, 40));
        monedas.add(new Rectangle(1020, 440, 40, 40));
        monedas.add(new Rectangle(1120, 520, 40, 40));
        monedas.add(new Rectangle(1220, 590, 40, 40));
        monedas.add(new Rectangle(1320, 670, 40, 40));
        monedas.add(new Rectangle(1470, 590, 40, 40));
        monedas.add(new Rectangle(1620, 500, 40, 40));
        System.out.println("Existe: " + Gdx.files.internal("musica.ogg").exists());
        System.out.println("Reproduciendo: " + musicaFondo.isPlaying());
        // ---------------------------------------------
        // Animación caminar
        // ---------------------------------------------

        personajeWalk = new Texture[4];

        personajeWalk[0] = new Texture("characters/player/guardian/walk/walk_1.png");
        personajeWalk[1] = new Texture("characters/player/guardian/walk/walk_2.png");
        personajeWalk[2] = new Texture("characters/player/guardian/walk/walk_3.png");
        personajeWalk[3] = new Texture("characters/player/guardian/walk/walk_4.png");

        // ---------------------------------------------
        // Animación salto
        // ---------------------------------------------

        personajeJump = new Texture[3];

        personajeJump[0] = new Texture("characters/player/guardian/jump/jump_1.png");
        personajeJump[1] = new Texture("characters/player/guardian/jump/jump_2.png");
        personajeJump[2] = new Texture("characters/player/guardian/jump/jump_3.png");

        // ---------------------------------------------
        // Animación agacharse
        // ---------------------------------------------

        personajeCrouch = new Texture[2];

        personajeCrouch[0] = new Texture("characters/player/guardian/crouch/crouch_1.png");
        personajeCrouch[1] = new Texture("characters/player/guardian/crouch/crouch_2.png");

        // ---------------------------------------------
        // Texturas de bloques
        // ---------------------------------------------

        bloques = new Texture[4];

        bloques[0] = new Texture("blocks/block_1.png");
        bloques[1] = new Texture("blocks/block_2.png");
        bloques[2] = new Texture("blocks/block_3.png");
        bloques[3] = new Texture("blocks/block_4.png");

        personajeActual = personajeWalk[0];

        // ---------------------------------------------
        // Inicializar botones táctiles
        // ---------------------------------------------
        btnIzquierdaActivo = new Texture("buttons/izquierda_activo.png");
        btnIzquierdaInactivo = new Texture("buttons/izquierda_inactivo.png");
        btnDerechaActivo = new Texture("buttons/derecha_activo.png");
        btnDerechaInactivo = new Texture("buttons/derecha_inactivo.png");
        btnArribaActivo = new Texture("buttons/arriba_activo.png");
        btnArribaInactivo = new Texture("buttons/arriba_inactivo.png");
        btnAbajoActivo = new Texture("buttons/abajo_activo.png");
        btnAbajoInactivo = new Texture("buttons/abajo_inactivo.png");
        banderaMeta = new Texture("meta.png");

        // Regiones táctiles para los dedos pulgares (tamaño 160x160)
        rectBtnIzquierda = new Rectangle(80, 80, 160, 160);
        rectBtnDerecha = new Rectangle(280, 80, 160, 160);
        rectBtnAbajo = new Rectangle(1360, 80, 160, 160);
        rectBtnArriba = new Rectangle(1560, 240, 160, 160);

        inicializarPlataformas();
    }

    // =====================================================
    // CREAR PLATAFORMAS
    // =====================================================

    private void inicializarPlataformas() {

        plataformas = new Array<>();
        plataformasTipo = new Array<>();

        // Plataforma principal (suelo)

        //plataformas.add(new Rectangle(0, 400, 600, 20));
        //plataformasTipo.add(0);
// Nuevas plataformas
        plataformas.add(new Rectangle(1100, 450, 50, 50));
        plataformasTipo.add(0);

        plataformas.add(new Rectangle(1200, 520, 50, 50));
        plataformasTipo.add(1);

        plataformas.add(new Rectangle(1300, 600, 50, 50));
        plataformasTipo.add(2);

        plataformas.add(new Rectangle(1450, 520, 50, 50));
        plataformasTipo.add(3);

        plataformas.add(new Rectangle(1600, 430, 50, 50));
        plataformasTipo.add(0);
        meta = new Rectangle(1700, 420, 80, 120);

        // Bloques elevados

        plataformas.add(new Rectangle(700, 400, 50, 50));
        plataformasTipo.add(0);

        plataformas.add(new Rectangle(800, 450, 50, 50));
        plataformasTipo.add(1);

        plataformas.add(new Rectangle(900, 500, 50, 50));
        plataformasTipo.add(2);

        plataformas.add(new Rectangle(1000, 370, 50, 50));
        plataformasTipo.add(3);
    }

    // =====================================================
    // CICLO PRINCIPAL DEL JUEGO
    // =====================================================

    @Override
    public void render() {
        if (juegoGanado) {

            ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

            camera.update();
            batch.setProjectionMatrix(camera.combined);

            batch.begin();

            // Dibujar el fondo del juego
            batch.draw(
                fondo,
                0,
                0,
                ANCHO_MUNDO,
                ALTO_MUNDO
            );
            if (mostrarPantallaSalida) {

                ScreenUtils.clear(0,0,0,1);

                batch.setProjectionMatrix(camera.combined);

                batch.begin();

                batch.draw(
                    pantallaSalida,
                    0,
                    0,
                    ANCHO_MUNDO,
                    ALTO_MUNDO);

                batch.end();

                return;
            }
            // Dibujar la pantalla de victoria
            batch.draw(
                pantallaVictoria,
                0,
                0,
                ANCHO_MUNDO,
                ALTO_MUNDO
            );

            batch.end();
            if (Gdx.input.justTouched()) {

                tempCoords.set(
                    Gdx.input.getX(),
                    Gdx.input.getY(),
                    0);

                viewport.unproject(tempCoords);

                // -------------------------
                // BOTÓN VOLVER A JUGAR
                // -------------------------

                if (btnVolverJugar.contains(tempCoords.x, tempCoords.y)) {

                    reiniciarJuego();
                }

                // -------------------------
                // BOTÓN SALIR
                // -------------------------

                if (btnSalirVictoria.contains(tempCoords.x, tempCoords.y)) {

                    mostrarPantallaSalida = true;
                    juegoGanado = false;
                }

            }

            return;
        }
        float deltaTime = Gdx.graphics.getDeltaTime();

        // 1. Leer teclado
        handleInput(deltaTime);

        // 2. Actualizar física
        updatePhysics(deltaTime);
        Rectangle jugador = new Rectangle(
            posXPersonaje,
            posYPersonaje,
            ancho,
            altoNormal
        );
        for (int i = monedas.size - 1; i >= 0; i--) {

            if (jugador.overlaps(monedas.get(i))) {

                monedas.removeIndex(i);

                monedasRecolectadas++;

                System.out.println("Monedas: " + monedasRecolectadas);

            }

        }
        if (jugador.overlaps(meta)) {
            juegoGanado = true;
        }
        // 3. Actualizar animaciones
        updateAnimation(deltaTime);

        // 4. Dibujar pantalla
        dibujar();
    }

    // =====================================================
    // DIBUJAR
    // =====================================================


    @Override
    public void resize(int width, int height) {

        viewport.update(width, height);
    }

    private void dibujar() {

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        camera.update();

        batch.setProjectionMatrix(
            camera.combined
        );

        batch.begin();

        // Fondo

        batch.draw(
            fondo,
            0,
            0,
            ANCHO_MUNDO,
            ALTO_MUNDO
        );

        batch.draw(
            banderaMeta,
            meta.x,
            meta.y,
            meta.width,
            meta.height
        );

        // Plataformas

        for (int i = 0; i < plataformas.size; i++) {

            Rectangle plataforma = plataformas.get(i);
            int tipo = plataformasTipo.get(i);

            batch.draw(
                bloques[tipo],
                plataforma.x,
                plataforma.y,
                plataforma.width,
                plataforma.height
            );
        }
// =======================
// Dibujar monedas
// =======================

        for (Rectangle monedaActual : monedas) {

            batch.draw(
                moneda,
                monedaActual.x,
                monedaActual.y,
                monedaActual.width,
                monedaActual.height
            );

        }
        // Personaje

        // Determinar la altura que tendrá el personaje

        float altoActual;

        if (estaAgachado) {

            // Si está agachado usamos la altura de agachado
            altoActual = altoCrouch;

        } else {

            // Si está de pie usamos la altura normal
            altoActual = altoNormal;
        }

        // Dibujar personaje con giro horizontal según hacia donde mira
        batch.draw(
            personajeActual,
            posXPersonaje,
            posYPersonaje,
            ancho,
            altoActual,
            0,
            0,
            personajeActual.getWidth(),
            personajeActual.getHeight(),
            !mirandoDerecha, // Voltear horizontalmente si NO mira a la derecha
            false            // No voltear verticalmente
        );

        // Dibujar botones táctiles en pantalla (Activo/Inactivo según la pulsación)
        batch.draw(botonIzquierdaActivo ? btnIzquierdaActivo : btnIzquierdaInactivo, rectBtnIzquierda.x, rectBtnIzquierda.y, rectBtnIzquierda.width, rectBtnIzquierda.height);
        batch.draw(botonDerechaActivo ? btnDerechaActivo : btnDerechaInactivo, rectBtnDerecha.x, rectBtnDerecha.y, rectBtnDerecha.width, rectBtnDerecha.height);
        batch.draw(botonAbajoActivo ? btnAbajoActivo : btnAbajoInactivo, rectBtnAbajo.x, rectBtnAbajo.y, rectBtnAbajo.width, rectBtnAbajo.height);
        batch.draw(botonArribaActivo ? btnArribaActivo : btnArribaInactivo, rectBtnArriba.x, rectBtnArriba.y, rectBtnArriba.width, rectBtnArriba.height);

        batch.end();
    }

    // =====================================================
    // ENTRADAS (TECLADO Y PANTALLA TÁCTIL)
    // =====================================================

    private void handleInput(float deltaTime) {

        seEstaMoviendo = false;
        estaAgachado = false;

        // Apagar todos los estados activos de los botones táctiles por defecto
        botonIzquierdaActivo = false;
        botonDerechaActivo = false;
        botonArribaActivo = false;
        botonAbajoActivo = false;

        // -----------------------------------------------------
        // Detección de toque táctil (Multi-touch de hasta 10 dedos)
        // -----------------------------------------------------
        for (int i = 0; i < 10; i++) {
            if (Gdx.input.isTouched(i)) {
                // Obtener coordenadas de toque en pantalla
                tempCoords.set(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                // Convertir coordenadas de pantalla a coordenadas lógicas del mundo (1820x1040)
                viewport.unproject(tempCoords);

                // Comprobar si el toque está dentro de la caja de colisión (Rectangle) de cada botón
                if (rectBtnIzquierda.contains(tempCoords.x, tempCoords.y)) {
                    botonIzquierdaActivo = true;
                }
                if (rectBtnDerecha.contains(tempCoords.x, tempCoords.y)) {
                    botonDerechaActivo = true;
                }
                if (rectBtnArriba.contains(tempCoords.x, tempCoords.y)) {
                    botonArribaActivo = true;
                }
                if (rectBtnAbajo.contains(tempCoords.x, tempCoords.y)) {
                    botonAbajoActivo = true;
                }
            }
        }

        // -----------------------------------------------------
        // Combinar entradas de teclado y toques táctiles
        // -----------------------------------------------------
        boolean moverIzq = Gdx.input.isKeyPressed(Input.Keys.LEFT) || botonIzquierdaActivo;
        boolean moverDer = Gdx.input.isKeyPressed(Input.Keys.RIGHT) || botonDerechaActivo;
        boolean agacharsePresionado = Gdx.input.isKeyPressed(Input.Keys.DOWN) || botonAbajoActivo;

        // Para saltar, detectamos cuando RECIÉN se pulsa UP, o cuando RECIÉN se toca el botón Arriba
        boolean saltarJustPressed = Gdx.input.isKeyJustPressed(Input.Keys.UP) || (botonArribaActivo && !arribaPresionadoAnterior);

        // Guardamos el estado actual del botón para la siguiente iteración (evita saltos infinitos al mantener el dedo pulsado)
        arribaPresionadoAnterior = botonArribaActivo;

        // 1. Mover a la izquierda
        if (moverIzq) {
            posXPersonaje -= velocidadMovimiento * deltaTime;
            seEstaMoviendo = true;
            mirandoDerecha = false; // El personaje mira a la izquierda
        }

        // 2. Mover a la derecha
        if (moverDer) {
            posXPersonaje += velocidadMovimiento * deltaTime;
            seEstaMoviendo = true;
            mirandoDerecha = true; // El personaje mira a la derecha
        }

        // 3. Saltar
        // 3. Saltar (permite doble salto)
        if (saltarJustPressed && saltosRealizados < MAX_SALTOS) {

            estaSaltando = true;

            velocidadY = VELOCIDAD_SALTO;

            saltosRealizados++;

            jumpFrameIndex = 0;
            tiempoAnimacion = 0;

            personajeActual = personajeJump[0];
        }

        // 4. Agacharse
        if (!estaSaltando && agacharsePresionado) {
            estaAgachado = true;

            crouchFrameIndex = 1;
            tiempoAnimacion = 0;

            personajeActual = personajeCrouch[1];
        }

        // 5. Estado de reposo (Quieto)
        if (!seEstaMoviendo && !estaSaltando && !estaAgachado) {
            frameActual = 0;
            tiempoAnimacion = 0;

            personajeActual = personajeWalk[0];
        }
    }

    // =====================================================
    // FÍSICA Y COLISIONES
    // =====================================================

    private void updatePhysics(float deltaTime) {

        //System.out.println("Saltando = " + estaSaltando);
        // --------------------------------------------------
        // Verificar si existe una plataforma debajo
        // del personaje
        // --------------------------------------------------

        boolean haySueloDebajo = false;

        // Calcular el centro de los pies del personaje
        float centroJugador = posXPersonaje + (ancho / 2);

        // Recorrer todas las plataformas
        for (int i = 0; i < plataformas.size; i++) {

            Rectangle plataforma = plataformas.get(i);

            // Parte superior de la plataforma
            float parteSuperiorPlataforma =
                plataforma.y + plataforma.height;

            // Verificar si el centro del personaje
            // está dentro del ancho de la plataforma

            boolean estaDentroDelAncho =
                centroJugador >= plataforma.x
                    &&
                    centroJugador <= plataforma.x + plataforma.width;

            // Verificar si los pies están sobre la plataforma

            boolean estaSobreLaPlataforma =
                Math.abs(posYPersonaje - parteSuperiorPlataforma) < 2;

            if (estaDentroDelAncho && estaSobreLaPlataforma) {

                haySueloDebajo = true;
                break;
            }
        }

        // Si ya no existe suelo debajo,
        // el personaje debe comenzar a caer

        // Si está por encima del suelo principal
        if (posYPersonaje > 370) {

            // Si ya no hay plataforma debajo
            if (!haySueloDebajo) {

                // Comienza a caer
                estaSaltando = true;
            }
        }

        // Si no está saltando ni cayendo,
        // no es necesario continuar

        if (!estaSaltando) {
            return;
        }

        // --------------------------------------------------
        // Guardar la posición anterior de los pies
        // --------------------------------------------------

        float posicionAnteriorY = posYPersonaje;

        // --------------------------------------------------
        // Aplicar gravedad
        // --------------------------------------------------

        velocidadY += GRAVEDAD * deltaTime;

        // --------------------------------------------------
        // Mover personaje verticalmente
        // --------------------------------------------------

        posYPersonaje += velocidadY * deltaTime;

        // --------------------------------------------------
        // Rectángulo de colisión del personaje
        // --------------------------------------------------

        Rectangle jugador = new Rectangle(
            posXPersonaje,
            posYPersonaje,
            ancho,
            altoNormal
        );

        // --------------------------------------------------
        // Verificar colisiones con plataformas
        // --------------------------------------------------

        for (int i = 0; i < plataformas.size; i++) {

            Rectangle plataforma = plataformas.get(i);

            // Parte superior de la plataforma

            float parteSuperiorPlataforma =
                plataforma.y + plataforma.height;

            // Verificar si el personaje coincide con el ancho
            // de la plataforma

            boolean entraPorLaIzquierda =
                jugador.x + jugador.width > plataforma.x;

            boolean entraPorLaDerecha =
                jugador.x < plataforma.x + plataforma.width;

            boolean coincideEnX =
                entraPorLaIzquierda && entraPorLaDerecha;

            // Verificar que el personaje esté cayendo

            boolean estaCayendo =
                velocidadY <= 0;

            // Antes del movimiento los pies estaban arriba

            boolean estabaArriba =
                posicionAnteriorY >= parteSuperiorPlataforma;

            // Después del movimiento los pies quedaron abajo

            boolean ahoraEstaAbajo =
                posYPersonaje <= parteSuperiorPlataforma;

            // Si estaba arriba y ahora abajo,
            // cruzó la superficie de la plataforma

            if (coincideEnX
                && estaCayendo
                && estabaArriba
                && ahoraEstaAbajo) {

                // Colocar los pies sobre la plataforma

                posYPersonaje = parteSuperiorPlataforma;

                // Detener la caída

                velocidadY = 0;

                // Ya no está saltando

                estaSaltando = false;
                saltosRealizados = 0;
                // Reiniciar animación

                jumpFrameIndex = 0;
                tiempoAnimacion = 0;

                personajeActual = personajeWalk[0];

                break;
            }
        }

        // --------------------------------------------------
        // Evitar que caiga fuera de la pantalla
        // --------------------------------------------------

        if (posYPersonaje < 370) {

            posYPersonaje = 370;

            velocidadY = 0;

            estaSaltando = false;

            saltosRealizados = 0;

            personajeActual = personajeWalk[0];
        }
    }

    // =====================================================
    // ANIMACIONES
    // =====================================================

    private void updateAnimation(float deltaTime) {

        if (estaSaltando) {

            tiempoAnimacion += deltaTime;

            if (tiempoAnimacion >= tiempoEntreFrames) {

                tiempoAnimacion = 0;

                if (jumpFrameIndex < personajeJump.length - 1) {
                    jumpFrameIndex++;
                }

                personajeActual = personajeJump[jumpFrameIndex];
            }

        } else if (estaAgachado) {

            tiempoAnimacion += deltaTime;

            if (tiempoAnimacion >= tiempoEntreFrames * 2) {

                tiempoAnimacion = 0;

                crouchFrameIndex =
                    (crouchFrameIndex + 1)
                        % personajeCrouch.length;

                personajeActual =
                    personajeCrouch[crouchFrameIndex];
            }

        } else if (seEstaMoviendo) {

            tiempoAnimacion += deltaTime;

            if (tiempoAnimacion >= tiempoEntreFrames) {

                tiempoAnimacion = 0;

                frameActual =
                    (frameActual + 1)
                        % personajeWalk.length;

                personajeActual =
                    personajeWalk[frameActual];
            }
        }
    }

    // =====================================================
    // LIBERAR MEMORIA
    // =====================================================

    @Override
    public void dispose() {

        batch.dispose();
        if (musicaFondo != null) {
            musicaFondo.dispose();
        }
        fondo.dispose();

        for (Texture texture : personajeWalk) {
            texture.dispose();
        }

        for (Texture texture : personajeJump) {
            texture.dispose();
        }

        for (Texture texture : personajeCrouch) {
            texture.dispose();
        }

        for (Texture texture : bloques) {
            texture.dispose();
        }
        moneda.dispose();
        // Liberar texturas de los botones táctiles
        if (btnIzquierdaActivo != null) btnIzquierdaActivo.dispose();
        if (btnIzquierdaInactivo != null) btnIzquierdaInactivo.dispose();
        if (btnDerechaActivo != null) btnDerechaActivo.dispose();
        if (btnDerechaInactivo != null) btnDerechaInactivo.dispose();
        if (btnArribaActivo != null) btnArribaActivo.dispose();
        if (btnArribaInactivo != null) btnArribaInactivo.dispose();
        if (btnAbajoActivo != null) btnAbajoActivo.dispose();
        if (btnAbajoInactivo != null) btnAbajoInactivo.dispose();
    }
    private void reiniciarJuego() {

        juegoGanado = false;

        posXPersonaje = 450;
        posYPersonaje = 1070;

        velocidadY = 0;

        estaSaltando = false;

        frameActual = 0;

        personajeActual = personajeWalk[0];

    }
}
