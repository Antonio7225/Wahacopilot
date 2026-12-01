package com.example.wahacopilot;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wahacopilot.CoreAdapter;

import java.util.ArrayList;
import java.util.List;

public class CoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_core);

        EditText etBuscar = findViewById(R.id.etBuscarCore);
        Spinner spinnerFiltro = findViewById(R.id.spinnerFiltroCore);
        RecyclerView rvCore = findViewById(R.id.rvCore);

        List<CoreAdapter.ReglaCore> reglas = cargarReglasCore();

        rvCore.setLayoutManager(new LinearLayoutManager(this));
        CoreAdapter adapter = new CoreAdapter(reglas);
        rvCore.setAdapter(adapter);

        // Construir categorías automáticamente ("TODAS" + las que existan en la lista)
        List<String> categorias = new ArrayList<>();
        categorias.add("TODAS");
        for (CoreAdapter.ReglaCore r : reglas) {
            if (!categorias.contains(r.categoria)) {
                categorias.add(r.categoria);
            }
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, categorias);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerFiltro.setAdapter(spinnerAdapter);

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                adapter.filtrarCategoria(categorias.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrarTexto(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private List<CoreAdapter.ReglaCore> cargarReglasCore() {
        List<CoreAdapter.ReglaCore> lista = new ArrayList<>();

        // =========================================================================
        // 1. CONCEPTOS BÁSICOS
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Unidades y Miniaturas (Units & Models)",
                "CONCEPTOS BÁSICOS",
                "En Warhammer no mueves soldados sueltos, sino Unidades (escuadras de varias miniaturas o un vehículo/monstruo individual). Todas las miniaturas de una misma unidad mueven, disparan y luchan juntas como un solo grupo. Las reglas se miden siempre desde el borde de la peana de la miniatura."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Jugador Activo y Rival",
                "CONCEPTOS BÁSICOS",
                "El Jugador Activo es quien está jugando su turno en ese momento, y el Rival es su oponente. Excepción: cuando una unidad se mueve, dispara o pelea fuera de su turno (por ejemplo, al devolver golpes en combate), quien controla esa unidad pasa a ser el Jugador Activo hasta que termine esa acción."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Medir Distancias (Within vs Wholly Within)",
                "CONCEPTOS BÁSICOS",
                "Todo se mide en pulgadas (\") con cinta métrica y puedes medir en cualquier momento.\n• A alcance (Within X\"): Basta con que una pequeña parte de la peana de una miniatura esté a esa distancia o menos.\n• Completamente a alcance (Wholly Within X\"): Toda la peana (o todas las peanas de toda la unidad) debe caber entera dentro de esa distancia."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Dados y Modificadores (D6, D3, Críticos)",
                "CONCEPTOS BÁSICOS",
                "Se usan dados de 6 caras (D6).\n• D3: Tira 1D6 y divide entre 2 redondeando hacia arriba (1-2 = 1, 3-4 = 2, 5-6 = 3).\n• 2D6: Tira dos dados y súmalos.\n• Regla de oro del dado: Un 1 natural (sin modificar) siempre falla. Un 6 natural siempre tiene éxito y se considera un Crítico.\n• Repeticiones (Re-rolls): Nunca puedes repetir un mismo dado más de una vez, y siempre se repiten antes de aplicar sumas o restas."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Chequeo de Liderazgo (Leadership Roll)",
                "CONCEPTOS BÁSICOS",
                "Sirve para medir la valentía o temple de una unidad. Tiras 2D6 y sumas ambos dados: si el resultado es igual o mayor que el atributo de Liderazgo (Ld) de la unidad (ej. 7+), superas el chequeo. Si sacas menos, fallas."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Acobardamiento (Battle-shock)",
                "CONCEPTOS BÁSICOS",
                "Representa que una tropa entra en pánico por sufrir muchas bajas. Si falla un chequeo de Battle-shock (tirando 2D6 >= Ld), la unidad queda Acobardada hasta tu siguiente Fase de Mando:\n1. Su Control de Objetivos (OC) pasa a ser 0 (no puede capturar ni mantener zonas).\n2. No puedes gastar Estratagemas en ella.\n3. No puede iniciar ni completar Acciones de misión.\n4. Si intenta huir de un combate cuerpo a cuerpo, debe hacer una Huida Desesperada."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Línea de Visión (Visibility)",
                "CONCEPTOS BÁSICOS",
                "Para disparar o usar ciertas habilidades necesitas ver al enemigo. Debes poder trazar una línea recta imaginaria de 1 mm desde cualquier parte de tu miniatura hasta cualquier parte del enemigo (ignorando a los compañeros de ambas unidades).\n• Visible: Ves al menos una pequeña parte del enemigo.\n• Totalmente Visible (Fully Visible): Ves toda la parte frontal de la miniatura sin que ningún muro o elemento de terreno tape ni un trozo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Heridas Mortales (Mortal Wounds)",
                "CONCEPTOS BÁSICOS",
                "Es el daño más letal del juego (explosiones, poderes psíquicos, venenos). Ignora por completo las tiradas de Salvación normal e Invulnerable: cada Herida Mortal resta 1 punto de vida directamente. Además, el daño sobrante sí pasa de una miniatura muerta a la siguiente de la unidad. Si un ataque hace daño normal y heridas mortales a la vez, se aplica primero todo el daño normal."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Tirada de Peligro (Hazard Roll)",
                "CONCEPTOS BÁSICOS",
                "Representa armas que se sobrecalientan o maniobras suicidas. Tiras 1D6: si sacas un 1 o un 2, la tirada falla y la unidad sufre 1 Herida Mortal (o 3 Heridas Mortales si todas las miniaturas de esa unidad son MONSTER o VEHICLE)."
        ));

        // =========================================================================
        // 2. HOJA DE DATOS (ESTADÍSTICAS)
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Atributos de Tropa (M, T, Sv, InSv, W, Ld, OC)",
                "HOJA DE DATOS",
                "Cada unidad tiene 7 estadísticas básicas:\n• M (Movimiento): Pulgadas que mueve.\n• T (Resistencia / Toughness): Dureza física para aguantar golpes.\n• Sv (Salvación): Resultado en 1D6 necesario para que su armadura pare un golpe (ej. 3+).\n• InSv (Salvación Invulnerable): Escudo de energía o reflejos (ej. 4+). Nunca empeora por la Penetración (AP) del enemigo.\n• W (Heridas / Wounds): Puntos de vida de cada miniatura.\n• Ld (Liderazgo): Valor para pasar chequeos de moral (con 2D6).\n• OC (Control de Objetivos): Cuánto pesa cada miniatura al disputar un objetivo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Atributos de Armas (R, A, BS/WS, S, AP, D)",
                "HOJA DE DATOS",
                "Cada arma tiene 6 valores:\n• R (Alcance / Range): Distancia máxima de disparo. Si pone 'Melee', es cuerpo a cuerpo.\n• A (Ataques): Cuántos dados tiras al atacar con esa arma.\n• BS / WS (Habilidad de Proyectiles / Armas): Resultado necesario en 1D6 para impactar (ej. 3+).\n• S (Fuerza / Strength): Potencia del arma, se compara con la Resistencia (T) del enemigo.\n• AP (Penetración de Armadura): Resta valor a la salvación del enemigo (ej. -2 convierte una salvación de 3+ en 5+).\n• D (Daño): Cuántas heridas quita cada golpe que no sea salvado."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Palabras Clave (Keywords)",
                "HOJA DE DATOS",
                "Etiquetas en mayúsculas al final de la ficha (ej. INFANTRY, VEHICLE, PSYKER, FLY). No hacen nada por sí solas, pero activan sinergias o debilidades con otras reglas (por ejemplo, un arma [ANTI-VEHICLE 4+] será devastadora contra cualquier unidad con la palabra clave VEHICLE)."
        ));

        // =========================================================================
        // 3. SECUENCIA DE ATAQUE
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "1. Tirada para Impactar (Hit Roll)",
                "SECUENCIA DE ATAQUE",
                "Tiras 1D6 por cada ataque (A) del arma. Si sacas igual o más que tu BS (disparo) o WS (cuerpo a cuerpo), aciertas.\n• Un 1 natural siempre falla.\n• Un 6 natural siempre impacta y cuenta como Impacto Crítico."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "2. Tirada para Herir (Wound Roll)",
                "SECUENCIA DE ATAQUE",
                "Por cada impacto acertado, tiras 1D6 comparando la Fuerza (S) del arma con la Resistencia (T) del enemigo:\n• Fuerza es el DOBLE (o más) que Resistencia -> Hieres a 2+\n• Fuerza es MAYOR que Resistencia -> Hieres a 3+\n• Fuerza es IGUAL que Resistencia -> Hieres a 4+\n• Fuerza es MENOR que Resistencia -> Hieres a 5+\n• Fuerza es la MITAD (o menos) que Resistencia -> Hieres a 6+\n(Un 1 natural siempre falla; un 6 natural siempre hiere y es Herida Crítica)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "3. Tirada de Salvación (Save Roll)",
                "SECUENCIA DE ATAQUE",
                "El jugador defensor tira 1D6 por cada herida recibida para intentar bloquearla con su armadura:\n• Salvación Normal: Restas el AP del arma al dado (ej. sacas un 4 contra AP -1 = 3). Si igualas o superas tu Sv, bloqueas el golpe.\n• Salvación Invulnerable (InSv): Si la unidad tiene InSv, puede elegir usarla en su lugar sin restar el AP.\n• Un 1 natural siempre falla."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "4. Asignación e Infligir Daño",
                "SECUENCIA DE ATAQUE",
                "El defensor elige qué miniatura recibe las heridas salvadas fallidas (se resuelven de menor a mayor resultado del dado):\n• Si ya hay una miniatura herida en la unidad, debe recibir los golpes primero.\n• Los Personajes (CHARACTER) que lideran una unidad siempre reciben los golpes los últimos.\n• El daño normal NO se desborda: si un disparo de Daño 3 mata a un soldado de 1 herida, los 2 puntos sobrantes se pierden."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Dividir Ataques y Ataques Idénticos",
                "SECUENCIA DE ATAQUE",
                "• Ataques Idénticos: Si varios soldados disparan armas con exactamente los mismos atributos (BS/WS, S, AP, D y habilidades), puedes tirar todos sus dados a la vez para agilizar el juego.\n• Dividir Ataques: Tanto al disparar (con distintas armas) como en cuerpo a cuerpo (repartiendo los ataques de una misma arma entre varios enemigos trabados), debes declarar cuántos ataques van a cada objetivo antes de tirar ningún dado."
        ));

        // =========================================================================
        // 4. MOVIMIENTO
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Coherencia de Unidad (Coherency)",
                "MOVIMIENTO",
                "Las miniaturas de una misma escuadra no pueden dispersarse por todo el tablero. Al desplegar y al terminar cualquier movimiento, cada miniatura debe estar:\n1. A 2\" o menos en horizontal (y 5\" en vertical) de al menos otra miniatura de su unidad.\n2. A 9\" o menos en horizontal (y 5\" en vertical) de TODAS las demás miniaturas de su unidad.\nSi al final del turno alguna rompe esta formación, debes retirar miniaturas como bajas hasta recuperarla."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Zona de Amenaza (Engagement Range)",
                "MOVIMIENTO",
                "Es el área de combate cuerpo a cuerpo alrededor de cada miniatura: 2\" en horizontal y 5\" en vertical.\n• Si entras a 2\" o menos de un enemigo, ambas unidades quedan 'Trabadas' (Engaged).\n• No puedes entrar en Zona de Amenaza durante un Movimiento Normal o de Avance; solo puedes hacerlo mediante una Carga, Pile In o Consolidación."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Permanecer Estacionario (Remain Stationary)",
                "MOVIMIENTO",
                "La unidad decide no moverse ni rotar en la Fase de Movimiento. Es muy útil para activar armas con la regla [HEAVY] (+1 a impactar) o mejorar la puntería del fuego indirecto."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Movimiento Normal (Normal Move)",
                "MOVIMIENTO",
                "Disponible si la unidad no está trabada en combate. Cada miniatura mueve hasta un máximo de pulgadas igual a su atributo M. Puedes atravesar miniaturas amigas, pero nunca peanas enemigas ni terminar a 2\" o menos de un enemigo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Avanzar (Advance Move)",
                "MOVIMIENTO",
                "Correr a toda velocidad. Tiras 1D6 y sumas el resultado al atributo M de la unidad para saber cuántas pulgadas extra mueve.\nPenalización: Hasta el final del turno, la unidad no puede declarar cargas, no puede realizar acciones y solo podrá disparar armas con la etiqueta [ASSAULT]."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Destrabarse y Huida Desesperada (Fall-back)",
                "MOVIMIENTO",
                "Permite a una unidad trabada en cuerpo a cuerpo salir del combate moviendo hasta su atributo M. No podrá disparar, cargar ni hacer acciones ese turno.\n• Retirada Ordenada: Si no está Acobardada, se retira sin rodear enemigos.\n• Huida Desesperada (Desperate Escape): Obligatoria si está Acobardada (o si elige atravesar enemigos). Permite pasar por encima de miniaturas enemigas, pero debes tirar 1 Tirada de Peligro (falla con 1-2) por cada miniatura de la unidad y hacer un chequeo de Battle-shock al terminar."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Volar y Elevarse a los Cielos (Fly)",
                "MOVIMIENTO",
                "Las unidades con la palabra clave FLY pueden declarar que 'Se elevan a los cielos' (Take to the skies) antes de hacer un movimiento Normal, Avance, Retirada o Carga:\n• Restan 2\" a su distancia máxima de movimiento.\n• A cambio, ignoran por completo las distancias verticales al subir/bajar ruinas y pueden atravesar cualquier terreno y miniatura enemiga (incluidos monstruos y vehículos)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Movimiento de Oleada (Surge Move)",
                "MOVIMIENTO",
                "Movimiento reactivo otorgado por habilidades especiales (por ejemplo, al recibir disparos). Si la unidad no está trabada ni acobardada, mueve la distancia indicada hacia la unidad enemiga más cercana, debiendo terminar trabada en combate con ella si alcanza."
        ));

        // =========================================================================
        // 5. FASES DEL TURNO
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Estructura de la Ronda de Batalla",
                "FASES DEL TURNO",
                "Una partida dura 5 Rondas de Batalla. En cada ronda juegan ambos jugadores un turno completo dividido en:\n1. Inicio de Turno\n2. Fase de Mando (ganas 1 CP y chequeas Battle-shock)\n3. Fase de Movimiento (mueves tropas y llegan reservas)\n4. Fase de Disparo (disparas armas a distancia)\n5. Fase de Carga (cargas contra enemigos cercanos)\n6. Fase de Combate (luchas cuerpo a cuerpo por turnos)\n7. Fin de Turno"
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Mando (Command Phase)",
                "FASES DEL TURNO",
                "1. Ambos jugadores ganan 1 Punto de Mando (CP).\n2. Chequeo de Battle-shock: El jugador activo tira 2D6 >= Ld por cada unidad suya que ya estuviera acobardada o que esté a mitad de fuerza o menos (50% o menos de sus miniaturas iniciales, o menos de la mitad de heridas en unidades de 1 sola miniatura)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Disparo (Tipos de Disparo)",
                "FASES DEL TURNO",
                "Eliges tus unidades elegibles de una en una y resuelves todos sus disparos:\n• Disparo Normal: Unidad no trabada que no avanzó.\n• Disparo de Asalto: Si avanzaste, solo disparas armas [ASSAULT].\n• Disparo a Bocajarro (Close-Quarters): Si estás trabado en combate, solo disparas armas [CLOSE-QUARTERS]/[PISTOL] contra el enemigo trabado (o si eres MONSTER/VEHICLE, puedes disparar fuera o dentro con -1 a impactar).\n• Fuego Indirecto: Armas [INDIRECT FIRE] disparan sin línea de visión."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Carga (Charge Phase)",
                "FASES DEL TURNO",
                "Permite acercarte al enemigo para entrar en cuerpo a cuerpo (requiere no estar trabado, no haber avanzado/destrabado y tener un enemigo a 12\" o menos):\n1. Declaras qué unidad carga y tiras 2D6 (esa es tu distancia máxima).\n2. Eliges objetivos dentro de esa distancia.\n3. Mueves: debes terminar trabado (a 2\" o menos) con TODOS los objetivos elegidos y sin tocar a ningún enemigo no elegido. Si no puedes cumplirlo, la carga falla y no mueves.\n• Premio: Cargar otorga Fights First hasta el final del turno."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Combate: Paso 1 - Pile In (Apiñamiento)",
                "FASES DEL TURNO",
                "En 11ª edición, ANTES de que nadie tire dados para atacar, todas las unidades trabadas o que hayan cargado hacen su movimiento de Apiñamiento (primero el jugador activo, luego el rival).\n• Cada miniatura mueve hasta 3\" acercándose al enemigo más cercano (o a un enemigo a 5\" si cargó y su objetivo murió antes).\n• Las miniaturas que ya estén peana con peana con un enemigo no pueden moverse."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Combate: Paso 2 - Orden de Activación",
                "FASES DEL TURNO",
                "Los jugadores se alternan eligiendo una unidad cada vez para atacar, dividido en dos bloques:\n1. Bloque Fights First: Unidades con la habilidad Fights First o que hayan cargado este turno. Empieza eligiendo el jugador activo y os alternáis.\n2. Bloque Combates Restantes: El resto de unidades trabadas. Empieza eligiendo el jugador que NO pegó último en el bloque anterior (si no hubo Fights First, empieza el jugador activo)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Combate: Overrun Fight (Arrollamiento)",
                "FASES DEL TURNO",
                "Si una unidad tuya cargó (o estaba trabada al inicio del paso de combate), pero otra unidad aliada destruye por completo a su objetivo antes de que le toque pegar, no pierde su activación: puede hacer un movimiento adicional de Pile In de 3\" para trabarse con otro enemigo cercano y atacarlo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fase de Combate: Paso 3 - Consolidate (Consolidación)",
                "FASES DEL TURNO",
                "Cuando TODAS las unidades han terminado de pelear, todas las unidades que fueron elegibles para combatir pueden mover hasta 3\" (primero el jugador activo, luego el rival). Debes seguir este orden obligatorio según tu situación:\n1. Si sigues trabado: Acércate más al enemigo trabado.\n2. Si no estás trabado pero hay un enemigo a 3\" o menos: Puedes trabarte con él (OJO: si ese enemigo aún no había peleado esta fase, podrá pegarte ahora).\n3. Si hay un objetivo a 3\" o menos: Mueve dentro del alcance del objetivo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Realizar Acciones (Actions)",
                "FASES DEL TURNO",
                "Tareas especiales de misión (como activar balizas o sabotear). No puede iniciar una acción una unidad que esté Acobardada, tenga OC 0, esté trabada en combate (salvo TITANIC), o haya Avanzado/Destrabado.\n• Iniciar una acción impide disparar (salvo TITANIC) y cargar ese turno.\n• Si la unidad se mueve antes de que la acción se complete (salvo Pile In o Consolidación), la acción fracasa."
        ));

        // =========================================================================
        // 6. TERRENO Y OBJETIVOS
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Categorías de Terreno (Expuesto, Ligero, Denso)",
                "TERRENO Y OBJETIVOS",
                "La escenografía se divide en tres tipos:\n• Expuesto (Cráteres, escombros): No frena el movimiento ni tapa visión.\n• Ligero (Barricadas, muros bajos): Da cobertura contra disparos, pero cualquiera puede pasar por encima.\n• Denso (Ruinas, edificios, bosques, contenedores): Bloquea visión y frena a los vehículos/monstruos (solo Infantería, Bestias y Enjambres pueden atravesar paredes; los vehículos deben rodear muros de más de 2\" de alto)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Beneficio de Cobertura (Benefit of Cover)",
                "TERRENO Y OBJETIVOS",
                "Protege a tus tropas de los disparos enemigos. Una unidad tiene cobertura si TODAS sus miniaturas están dentro de un área de terreno (si son Infantería/Bestias/Enjambres) o si parte de ellas queda tapada por escenografía desde el punto de vista del tirador.\n• Efecto: Empeora en 1 la Habilidad de Proyectiles (BS) del atacante (es decir, le cuesta 1 punto más en el dado acertarte)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Oculto (Hidden) y Cuerpo a Tierra",
                "TERRENO Y OBJETIVOS",
                "Las miniaturas de INFANTRY, BEASTS o SWARM dentro de terreno Ligero o Denso que NO hayan disparado ni en este turno ni en el anterior están Ocultas:\n• El enemigo solo puede verlas y dispararles si se acerca a 15\" o menos (rango de detección).\n• Cuerpo a Tierra (Gone to Ground): Si además están ocultas detrás de terreno Denso (sin ser totalmente visibles), el enemigo debe acercarse a 12\" o menos para detectarlas."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Oscurecimiento (Obscuring) y Sólido (Solid)",
                "TERRENO Y OBJETIVOS",
                "• Oscurecimiento: Las áreas con terreno Ligero o Denso bloquean completamente la visión a través de ellas. Si dos unidades están a lados opuestos de una ruina (sin que ninguna esté pisando dentro del área), no pueden verse ni dispararse aunque haya huecos.\n• Sólido: Los muros de terreno Denso bloquean cualquier línea de visión a 3\" o menos del suelo (planta baja), ignorando puertas o ventanas abiertas para evitar disparos por rendijas minúsculas."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fuego en Picado (Plunging Fire)",
                "TERRENO Y OBJETIVOS",
                "Premia disparar desde posiciones elevadas. Si una miniatura dispara desde una altura de 3\" o más (por ejemplo, el segundo piso de una ruina) o tiene la palabra clave TOWERING y dispara a 12\" o menos contra un enemigo a nivel del suelo, mejora su BS en +1 (acierta con 1 punto menos en el dado)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Control de Objetivos y Objetivos Asegurados",
                "TERRENO Y OBJETIVOS",
                "Al final de cada fase, cada jugador suma el atributo OC de todas sus miniaturas dentro del área del objetivo (o a 3\" del marcador circular). Quien sume más controla el objetivo (en caso de empate, nadie lo controla).\n• Objetivo Asegurado (Secured): Algunas reglas permiten 'asegurar' un objetivo; una vez asegurado, sigue siendo tuyo incluso si te marchas de allí, hasta que el rival consiga superarte en OC al final de una fase."
        ));

        // =========================================================================
        // 7. ARMAS (HABILIDADES DE PERFIL)
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "[ANTI-X Y+]",
                "ARMAS",
                "Arma especializada contra un tipo de enemigo (ej. [ANTI-VEHICLE 4+]). Si disparas o golpeas a una unidad con esa palabra clave, cualquier tirada para herir sin modificar de Y+ cuenta automáticamente como Herida Crítica (sin importar lo alta que sea la Resistencia del objetivo)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[ASSAULT]",
                "ARMAS",
                "Permite disparar esta arma en la Fase de Disparo incluso si la unidad ha hecho un movimiento de Avanzar (correr) en ese mismo turno."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[BLAST] / [BLAST X]",
                "ARMAS",
                "Armas explosivas devastadoras contra grandes grupos. Sumas +1 ataque adicional (o +X ataques) por cada 5 miniaturas que tenga la unidad enemiga (redondeando hacia abajo). No puede usarse para disparar a unidades trabadas en cuerpo a cuerpo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[CLEAVE X]",
                "ARMAS",
                "Barridos amplios en cuerpo a cuerpo. Si diriges todos los ataques de esta arma contra una única unidad enemiga, sumas +X ataques adicionales por cada 5 miniaturas que tenga esa unidad objetivo (redondeando hacia abajo)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[CLOSE-QUARTERS] / [PISTOL]",
                "ARMAS",
                "Armas cortas diseñadas para el combate cerrado (ambas etiquetas funcionan exactamente igual). Permiten disparar en tu Fase de Disparo aunque tu unidad esté trabada en cuerpo a cuerpo, pero solo contra la unidad enemiga con la que está trabada. (La infantería no puede disparar pistolas y rifles a la vez el mismo turno)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[DEVASTATING WOUNDS]",
                "ARMAS",
                "Al sacar una Herida Crítica (normalmente un 6 natural al herir), el ataque ignora las tiradas de salvación e inflige Heridas Mortales iguales al Daño (D) del arma. Importante: en 11ª edición, las heridas mortales de cada crítico solo pueden dañar como máximo a 1 miniatura (el exceso de daño de ese disparo no salta a otros soldados)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[EXTRA ATTACKS]",
                "ARMAS",
                "Representa ataques adicionales con garras, colas o armas secundarias en cuerpo a cuerpo. La miniatura ataca con su arma principal de combate Y ADEMÁS realiza todos los ataques de esta arma extra."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[HAZARDOUS]",
                "ARMAS",
                "Armas inestables que pueden explotar. Después de que la unidad resuelva todos sus ataques, tira 1D6 por cada arma [HAZARDOUS] que hayas usado: por cada 1 o 2, tu propia unidad sufre 1 Herida Mortal (o 3 Heridas Mortales si toda la unidad son MONSTER o VEHICLE)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[HEAVY]",
                "ARMAS",
                "Armas pesadas que ganan precisión al apuntar con calma. Sumas +1 a la tirada para impactar si la unidad no está trabada, no entró desde reservas este turno y ninguna de sus miniaturas ha movido más de 3\"."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[IGNORES COVER]",
                "ARMAS",
                "Lanzallamas, sensores térmicos o munición especial: el objetivo no puede beneficiarse de Cobertura (ni de reglas como Stealth) contra los ataques de esta arma."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[INDIRECT FIRE]",
                "ARMAS",
                "Morteros y artillería que disparan por encima de muros sin ver al enemigo. Si disparas a un objetivo oculto:\n1. El enemigo gana cobertura.\n2. No puedes repetir tiradas para impactar.\n3. Solo impactas con un 6 natural (o con un 4+ si tu unidad permaneció estacionaria y otra unidad amiga sí ve al objetivo)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[LANCE]",
                "ARMAS",
                "Armas de impacto diseñadas para la embestida. Si la unidad portadora hizo un movimiento de Carga en este turno, sumas +1 a todas sus tiradas para herir."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[LETHAL HITS]",
                "ARMAS",
                "Cada vez que sacas un Impacto Crítico (6 natural al impactar), puedes elegir que ese golpe hiera automáticamente sin necesidad de tirar el dado para herir (pasa directo a la salvación del rival)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[MELTA X]",
                "ARMAS",
                "Rayos térmicos devastadores a quemarropa. Si disparas a una unidad enemiga que esté a mitad de alcance del arma o menos, sumas +X al atributo de Daño (D) de cada impacto."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[ONE SHOT]",
                "ARMAS",
                "Misiles o reliquias de un solo uso. Esta arma solo puede dispararse una única vez en toda la partida."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[PRECISION]",
                "ARMAS",
                "Armas de francotirador o duelista. Si el objetivo es una unidad con un Personaje (CHARACTER) visible, el atacante puede elegir asignar los impactos directamente al Personaje en lugar de a sus guardaespaldas."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[PSYCHIC]",
                "ARMAS",
                "Canaliza energía psíquica. Puedes ignorar cualquier modificador negativo a tu BS/WS o a tu tirada para impactar. Además, sus heridas cuentan como 'ataques psíquicos' a efectos de defensas especiales."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[RAPID FIRE X]",
                "ARMAS",
                "Ráfagas cortas a corta distancia. Si disparas a un enemigo que esté a mitad de alcance del arma o menos, sumas +X ataques adicionales por cada arma."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[SUSTAINED HITS X]",
                "ARMAS",
                "Cadencia de fuego brutal. Cada vez que sacas un Impacto Crítico (6 natural al impactar), generas X impactos adicionales gratis sobre el objetivo (tendrás que tirar para herir por todos ellos)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[TORRENT]",
                "ARMAS",
                "Lanzallamas y chorros de ácido: impactan automáticamente sin necesidad de tirar dados para impactar. (No pueden combinarse con Indirect Fire ni Precision)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "[TWIN-LINKED]",
                "ARMAS",
                "Armas acopladas que maximizan el daño. Te permite repetir todas las tiradas para herir fallidas con esta arma."
        ));

        // =========================================================================
        // 8. HABILIDADES CORE (DE UNIDAD)
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Deadly Demise X",
                "HABILIDADES CORE",
                "Cuando esta miniatura es destruida (tras desembarcar sus pasajeros si es un transporte), tira 1D6: con un 6, explota e inflige X Heridas Mortales a todas las unidades (amigas y enemigas) a 6\" o menos."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Deep Strike (Despliegue Rápido)",
                "HABILIDADES CORE",
                "Permite dejar la unidad en Reservas Estratégicas y desplegarla a partir de la Ronda 2 en cualquier punto del tablero (incluso en la zona enemiga) siempre que quede a más de 8\" de cualquier unidad enemiga."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Feel No Pain X+ (No Hay Dolor)",
                "HABILIDADES CORE",
                "Resistencia sobrenatural. Cada vez que esta miniatura vaya a perder 1 punto de vida (por daño normal o heridas mortales), tira 1D6: si sacas X o más, ignoras esa herida y no la pierdes."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Fights First (Combate Primero)",
                "HABILIDADES CORE",
                "Reflejos relámpago. En la Fase de Combate, esta unidad lucha en el primer bloque (junto con las unidades que hayan cargado ese turno), antes que las unidades normales."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Firing Deck X (Cubierta de Disparo)",
                "HABILIDADES CORE",
                "Permite a los pasajeros disparar desde dentro de un Transporte. Cuando el transporte dispara, elige hasta X miniaturas embarcadas: el transporte dispara como si llevara equipada una de las armas a distancia de cada pasajero elegido (salvo armas One Shot)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Hover (Flotar)",
                "HABILIDADES CORE",
                "Permite a aeronaves o vehículos con propulsores usar la maniobra 'Elevarse a los cielos' sin sufrir la penalización habitual de -2\" a su movimiento."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Infiltrators (Infiltradores)",
                "HABILIDADES CORE",
                "Durante el despliegue inicial antes de empezar la partida, puedes colocar esta unidad en cualquier lugar de tierra de nadie, siempre que esté a más de 8\" de la zona de despliegue enemiga y de cualquier miniatura rival."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Leader y Support (Líderes y Apoyo)",
                "HABILIDADES CORE",
                "Permite unir héroes o especialistas a una escuadra de Guardaespaldas (Bodyguard) antes de empezar la partida para formar una Unidad Adjunta. Por regla general, una escuadra puede llevar hasta 1 Leader y 1 Support unidos."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Lone Operative (Agente Solitario)",
                "HABILIDADES CORE",
                "Si no está unido a una escuadra, este personaje es invisible para los enemigos que estén a más de 12\" (no pueden dispararle ni siquiera con fuego indirecto a menos que se acerquen a 12\" o menos)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Scouts X\" (Exploradores)",
                "HABILIDADES CORE",
                "Antes de que empiece el primer turno, si toda la unidad tiene esta regla (o va dentro de un transporte dedicado), puede hacer un movimiento gratuito de hasta X\" terminando siempre a más de 8\" de cualquier enemigo."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Stealth (Sigilo)",
                "HABILIDADES CORE",
                "Si todas las miniaturas de la unidad tienen Stealth, siempre cuentan con el Beneficio de Cobertura (-1 a la BS del atacante) contra cualquier ataque a distancia."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Super-Heavy Walker",
                "HABILIDADES CORE",
                "Titanes y caminantes gigantes: pueden pasar por encima de miniaturas (salvo TITANIC) y atravesar muros de hasta 4\" de alto. Además, pueden ganar la palabra clave MOBILE durante un movimiento para atravesar terreno denso, aunque con un 1 en 1D6 quedan acobardados al terminar."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Damaged X (Dañado)",
                "HABILIDADES CORE",
                "Representa vehículos o monstruos gravemente averiados. Cuando a la miniatura le quedan X heridas o menos, sufre una penalización de -1 a todas sus tiradas para impactar."
        ));

        // =========================================================================
        // 9. REGLAS AVANZADAS
        // =========================================================================
        lista.add(new CoreAdapter.ReglaCore(
                "Monstruos y Vehículos (Movimiento y Combate)",
                "REGLAS AVANZADAS",
                "• Movimiento: Pueden atravesar infantería amiga y enemiga, pero no otros Monstruos o Vehículos.\n• Frame (Sin peana): Si el vehículo no tiene peana, todas las distancias se miden desde el punto más cercano de su casco.\n• Disparo trabado: Pueden disparar estando trabados en combate (con -1 a impactar salvo armas Close-Quarters) y también pueden recibir disparos desde fuera (con -1 a impactar, prohibido armas Blast)."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Transportes: Embarcar y Desembarcar",
                "REGLAS AVANZADAS",
                "• Embarcar: Si todas tus miniaturas terminan a 3\" o menos de un transporte amigo con capacidad libre, suben dentro.\n• Desembarco Táctico (el transporte no ha movido): Despliegas a 3\" y luego la unidad puede mover o avanzar normalmente.\n• Desembarco Rápido (el transporte ya movió): Despliegas a 3\", pero no puedes declarar cargas ese turno.\n• Desembarco de Combate / Emergencia: Despliegas a 6\", haces 1 Tirada de Peligro por miniatura, quedas Acobardado y no puedes cargar."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Unidades Adjuntas (Attached Units)",
                "REGLAS AVANZADAS",
                "Cuando un Líder se une a una escuadra, funcionan como una única unidad:\n• Se usa siempre la Resistencia (T) más alta de los guardaespaldas mientras quede alguno vivo.\n• La unidad suma todas las palabras clave de sus integrantes (si el líder es PSYKER, toda la unidad es vulnerable a armas Anti-Psyker).\n• Las bonificaciones del líder duran mientras siga vivo, y viceversa."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Reservas Estratégicas (Strategic Reserves)",
                "REGLAS AVANZADAS",
                "Puedes dejar hasta el 50% de los puntos de tu ejército fuera de la mesa para que lleguen como refuerzos a partir de la Ronda 2:\n• Movimiento de Ingreso: Despliegas completamente a 6\" o menos de un borde del tablero y a más de 8\" de cualquier enemigo (no puedes entrar en la zona enemiga hasta la Ronda 3).\n• Cualquier unidad en reservas que no haya entrado al final de la Ronda 3 queda destruida."
        ));

        lista.add(new CoreAdapter.ReglaCore(
                "Aeronaves (Aircraft)",
                "REGLAS AVANZADAS",
                "Cazas y bombarderos que sobrevuelan el campo de batalla:\n• Empiezan obligatoriamente en Reservas Estratégicas y salen del tablero al final del turno del rival.\n• No bloquean el paso ni traban a unidades terrestres.\n• No pueden declarar cargas, y solo las unidades con FLY pueden cargar o atacar cuerpo a cuerpo a una Aeronave."
        ));

        return lista;
    }
}