# Álbum de Plantas · Proyecto Integrador (Aplicaciones Móviles)

App en **Kotlin + Jetpack Compose** con patrón **MVVM**. Sirve para tomar fotos de plantas con la **cámara** y guardarlas con nombre y descripción en **Firebase Realtime Database**. La lista se actualiza **en tiempo real** en todos los celulares.

## Cómo cumple cada criterio
| Criterio | Dónde está |
|---|---|
| 1) UI con Compose y buena UX | `ui/screens` (login, álbum en cuadrícula, pantalla para agregar, detalle) y `ui/components` (tarjeta y diálogo). Incluye login que recuerda tu nombre (DataStore), buscador, indicador de carga, mensajes cuando no hay plantas o no hay resultados, botón de guardar que solo se activa cuando hay nombre y foto, y confirmación antes de eliminar. |
| 2) Sensor del dispositivo | **Cámara**: `AgregarPlantaScreen` (pide el permiso y toma la foto con `TakePicture`) y `utils/ImagenUtils.kt` |
| 3) BD en la nube, tiempo real | `data/repository/PlantaRepository.kt`, con `addValueEventListener` |
| 4) APK + AAB publicados | Sección 4 de este archivo |

### MVVM
- **Model:** `data/model/Planta.kt` y `data/repository/PlantaRepository.kt` (Firebase)
- **View:** `ui/screens/*` y `ui/components/*`
- **ViewModel:** `ui/viewmodel/PlantaViewModel.kt`

---

## 1. Abrir el proyecto
1. Descomprime el zip.
2. En Android Studio: **File → Open** y elige la carpeta **`AlbumPlantas`**, la que tiene `settings.gradle.kts` adentro.
3. Si pregunta **Trust Project**, dale que sí.

El proyecto ya trae todas las dependencias configuradas, las mismas de Firebase4D y Navegacion4D.

> ⚠️ **No va a compilar hasta que agregues tu `google-services.json`** (paso 3), igual que pasó en Firebase4D.

## 3. Conectar con Firebase
1. Entra a https://console.firebase.google.com y crea un proyecto (por ejemplo, `album-plantas`).
2. **Agregar app → Android**. En el paquete escribe `mx.edu.utez.albumplantas`.
3. Descarga **`google-services.json`** y ponlo dentro de la carpeta **`app/`**.
4. En el menú de la izquierda: **Compilación → Realtime Database → Crear base de datos → Modo de prueba**.
5. Las reglas del modo de prueba **caducan en 30 días**. Para que no deje de funcionar antes de entregar, en la pestaña **Reglas** pon:
   ```json
   { "rules": { ".read": true, ".write": true } }
   ```
6. **Sync Now** y ejecuta la app.

> Las fotos se guardan como texto (Base64) dentro de Realtime Database. Así no hace falta Firebase Storage, que pide el plan de pago. Cada foto se reduce a un máximo de 800×800 y pesa unos 100 KB.

**Para demostrar el tiempo real:** abre la app en dos celulares, o en el emulador y un celular. Agrega una planta en uno y aparece sola en el otro.

---

## 4. Publicar: APK + AAB

### 4.1 Versión
En `app/build.gradle.kts` → `defaultConfig`, revisa `versionCode = 1` y `versionName = "1.0"`. Súbelos cada vez que publiques otra versión.

### 4.2 Generar el AAB (Android App Bundle)
1. **Build → Generate Signed App Bundle or APK…**
2. Elige **Android App Bundle** → Next.
3. En **Key store path**, haz clic en **Create new…**:
   - Guárdalo **fuera de la carpeta del proyecto**, por ejemplo `Documentos/album-plantas.jks`.
   - Ponle contraseña, un alias (`album`) y llena tu nombre.
   - ⚠️ **No pierdas este archivo ni las contraseñas**: sin ellos no podrás publicar actualizaciones.
4. Next → **release** → Create.
5. El archivo queda en `app/release/app-release.aab`.

### 4.3 Generar el APK
Repite los pasos, pero elige **APK** y usa **la misma llave**. Queda en `app/release/app-release.apk`.

> Prueba el APK instalándolo en un celular de verdad antes de entregarlo.

### 4.4 Subir a GitHub Releases
1. Sube el proyecto a GitHub (en Android Studio: **Git → GitHub → Share Project on GitHub**).
   - ⚠️ **Nunca subas el `.jks`** (por eso va fuera del proyecto).
2. En la página del repositorio: **Releases → Draft a new release**.
3. **Choose a tag** → escribe `v1.0` → Create new tag.
4. Título: `Álbum de Plantas v1.0`. Agrega una descripción corta.
5. Arrastra **`app-release.apk`** y **`app-release.aab`** a la sección de archivos.
6. **Publish release**. Ese enlace es el que entregas.
