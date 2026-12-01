# ⚔️ WahaCopilot

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Database](https://img.shields.io/badge/Database-SQLite-003B57?style=flat&logo=sqlite&logoColor=white)

**WahaCopilot** es una aplicación para Android desarrollada en **Java** diseñada como asistente táctico en tiempo real y gestor de ejércitos **100 % offline** para partidas de mesa de *Warhammer 40,000* (11.ª edición).

Durante una partida es habitual pasar por alto habilidades pasivas, auras, reglas de destacamento o el momento exacto en el que se activa cada estratagema. WahaCopilot resuelve este problema filtrando dinámicamente toda la información relevante según el turno activo, la fase en curso y las unidades que siguen con vida en el tablero.

---

## ✨ Características Principales

### 🎲 Modo Partida (`JugarActivity`)
* **Asistente dinámico por fases:** Organiza el turno en sus 7 fases (*Inicio de turno, Fase de Comando, Movimiento, Disparo, Carga, Pelea y Fin de turno*) mostrando únicamente las reglas de facción, habilidades de tropas vivas y estratagemas aplicables al turno activo (**Propio** o **Rival**).
* **Gestión de Puntos de Mando (CP) y Victoria (VP):** Contadores rápidos con incremento automático (`+1 CP` al pasar turno) y cálculo de diferencia de puntuación entre ambos jugadores.
* **Descuento automático de estratagemas:** Al pulsar sobre cualquier estratagema disponible en una fase, permite descontar su coste en CP directamente del marcador (incluyendo opción de uso a `0 CP` para habilidades de reducción de coste).
* **Control de bajas en tiempo real:** Permite marcar unidades destruidas durante la batalla para ocultar automáticamente sus habilidades en las siguientes fases sin borrarlas de la lista.
* **Persistencia y ahorro de batería:** Guarda el estado de la partida automáticamente en `SharedPreferences`, mantiene la pantalla encendida (`FLAG_KEEP_SCREEN_ON`) durante el juego y bloquea la orientación en vertical para uso cómodo con una sola mano.

### 🛡️ Gestor de Ejércitos (`EjercitoActivity` & `EditarTropaActivity`)
* **Creación completa de listas:** Soporte para múltiples ejércitos, cálculo automático de puntos totales y gestión de **Reglas de Facción / Destacamento** vinculadas a fases específicas.
* **Hojas de datos detalladas:** Registro de atributos principales (`M, T, Sv, InSv, W, Ld, OC`), palabras clave (*Keywords*), perfiles de armas a distancia y cuerpo a cuerpo (`R, A, BS/WS, S, AP, D`), y habilidades personalizadas por fase y turno.
* **Copia de seguridad offline (JSON):** Serialización y deserialización nativa (`org.json`) mediante `BackupHelper` para exportar, compartir por mensajería o importar ejércitos completos entre dispositivos sin depender de servidores externos.

### ⚡ Estratagemas y Reglamento Core (`EstratagemasActivity` & `CoreActivity`)
* **Estratagemas Core precargadas:** Incluye las estratagemas universales disponibles para cualquier facción, combinadas con las estratagemas exclusivas de cada ejército.
* **Compendio Core categorizado:** Guía rápida de referencia con buscador y filtros por categorías (*Conceptos básicos, Secuencia de ataque, Movimiento, Fases del turno, Terreno y objetivos, Habilidades de armas y Reglas avanzadas*).

---

## 📸 Capturas de Pantalla

> *Añade aquí 3 o 4 capturas tomadas desde tu dispositivo físico dentro de una carpeta `screenshots/` en la raíz del repositorio:*

| Menú Principal | Modo Partida (Fases y CP/VP) | Gestión de Ejército |
| :---: | :---: | :---: |
| ![Menú](screenshots/menu.png) | ![Jugar](screenshots/jugar.png) | ![Ejercito](screenshots/ejercito.png) |

---

## 🛠️ Stack Tecnológico y Arquitectura

* **Lenguaje:** Java 
* **Persistencia Relacional:** SQLite nativo (`SQLiteOpenHelper`) con claves foráneas y borrado en cascada (`ON DELETE CASCADE`) para ejércitos, tropas, armas, habilidades, reglas de facción y estratagemas.
* **Persistencia Ligera:** `SharedPreferences` para el estado de la partida en curso.
* **Interfaz de Usuario:** XML Layouts, `RecyclerView` con adaptadores personalizados (`FaseAdapter`, `TropaAdapter`, `EstratagemaAdapter`, `CoreAdapter`).
* **Intercambio de Datos:** Serialización/deserialización JSON sin dependencias de terceros (`org.json.JSONObject` / `JSONArray`).

### Estructura del Proyecto

```text
app/src/main/java/com/example/wahacopilot/
├── MainActivity.java           # Pantalla de inicio y navegación principal
├── JugarActivity.java          # Controlador de partida, turnos, CP, VP y bajas
├── EjercitoActivity.java       # Selector de ejércitos, reglas de facción y backup
├── EditarTropaActivity.java    # Formulario CRUD de unidades, armas y habilidades
├── EstratagemasActivity.java   # Gestor de estratagemas Core y de destacamento
├── CoreActivity.java           # Reglamento Core con filtrado por categorías
├── DBHelper.java               # Esquema SQLite, consultas por fase/turno y seed inicial
├── BackupHelper.java           # Exportación e importación de ejércitos en formato JSON
├── *Adapter.java               # Adaptadores de RecyclerView para listas y desplegables
└── [Modelos].java              # Ejercito, Tropa, Arma, Habilidad, Estratagema, FaseTurno
```

---

## 🚀 Instalación y Uso

1. **Instalación directa (APK):** Descarga la última versión desde la sección [Releases](../../releases) de este repositorio e instálala en cualquier dispositivo Android.
2. **Compilación desde código fuente:**
   ```bash
   git clone https://github.com/Antonio7225/WahaCopilot.git
   ```
   Abre el proyecto en **Android Studio**, sincroniza Gradle y ejecútalo en un dispositivo físico o emulador (API 24+).

---

## 📄 Licencia

Proyecto desarrollado con fines educativos y de uso personal para la comunidad de *wargames*. Las marcas y reglas de *Warhammer 40,000* pertenecen a Games Workshop Limited.