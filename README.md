# StyloSBBAPP - Frontend (Android)

Aplicación móvil nativa para **Android** desarrollada en **Java** y **XML** que permite a los clientes de la peluquería **StyloSBB** consultar el catálogo, reservar y gestionar sus citas, e incluye un panel de administración para la gestión del salón. Proyecto de **2º DAM**.

Este repositorio corresponde a la **aplicación móvil (frontend)**. El servidor API REST se encuentra en:
- **Backend (Spring Boot + MySQL):** https://github.com/AlejandroMoralesMadrigal77/StyloSBBAPP-Backend

---

## Funcionalidades por rol

### Cliente (`CLIENTE`)
- Registro de nuevas cuentas e inicio de sesión.
- Consulta del catálogo de servicios con precio, duración e icono personalizado.
- Reserva de cita seleccionando fecha en calendario en español (lunes como primer día) y hora disponible.
- Consulta del historial en **Mis Citas**, con etiqueta visual de estado (`PENDIENTE`, `CONFIRMADA`, `COMPLETADA`, `CANCELADA`).
- Cancelación de citas pendientes o confirmadas.

### Administrador (`ADMIN`)
- Acceso directo al panel de gestión al iniciar sesión.
- **Gestión de citas:** visualizar todas las reservas de clientes, cambiar su estado o eliminarlas.
- **Gestión de servicios:** crear nuevos servicios, editarlos y eliminarlos mediante formulario emergente.

---

## Pantallas de la aplicación

| Activity | Descripción |
| --- | --- |
| `MainActivity` | Inicio de sesión y redirección automática según rol (`CLIENTE` / `ADMIN`) |
| `RegistroActivity` | Alta de nuevos clientes |
| `CatalogoActivity` | Listado de servicios del salón y acceso a reservas / Mis Citas |
| `ReservarCitaActivity` | Selección de fecha y hora para confirmar una reserva |
| `MisCitasActivity` | Listado de reservas del usuario y opción de cancelar |
| `AdminActivity` | Panel de administración con pestañas de **Citas** y **Servicios** |

---

## Tecnologías y librerías

- **Lenguaje:** Java
- **Interfaz:** XML + Material Components (`MaterialCardView`, `MaterialButton`, `TextInputLayout`)
- **Listas:** `RecyclerView` (`ServicioAdapter`, `CitaAdapter`, `CitaAdminAdapter`, `ServicioAdminAdapter`)
- **Consumo de API REST:** Retrofit (`RetrofitClient`)
- **Sesión local:** `SessionManager` (almacenamiento de sesión e identificación de rol)
- **IDE:** Android Studio

---

## Identidad visual

Diseño minimalista con el logotipo oficial **SB** (`logosilviabbapp`) e iconos vectoriales propios por tipo de servicio (tijeras, mechas, cepillo y tinte).

- **Fondo principal:** `#FFFFFF` (blanco)
- **Tarjetas:** `#F8F7F4` (crema suave)
- **Dorado principal / acento:** `#8F6A16` / `#C6A45A`
- **Verde salvia / confirmaciones:** `#7D9990` / `#E4EFEA`

---

## Estructura del proyecto

```text
app/src/main/java/com/example/stylosbbapp/
├── adapter/       # Adaptadores de RecyclerView (clientes y admin)
├── model/         # Clases modelo y DTOs (Servicio, CitaDTO, CitaRequest...)
├── network/       # Configuración de Retrofit y servicio de endpoints
├── util/          # Gestión de sesión (SessionManager)
├── MainActivity.java
├── RegistroActivity.java
├── CatalogoActivity.java
├── ReservarCitaActivity.java
├── MisCitasActivity.java
└── AdminActivity.java
```

---

## Requisitos y puesta en marcha

1. **Arrancar el backend:**
   Sigue las instrucciones de [StyloSBBAPP-Backend](https://github.com/AlejandroMoralesMadrigal77/StyloSBBAPP-Backend) para tener MySQL y Spring Boot corriendo en `http://localhost:8080`.

2. **Clonar este repositorio:**
   ```bash
   git clone [https://github.com/AlejandroMoralesMadrigal77/StyloSBBAPP-FRONTEND.git](https://github.com/AlejandroMoralesMadrigal77/StyloSBBAPP-Frontend.git)
   ```
   *(Ajusta la URL si tu repositorio tiene otro nombre).*

3. **Abrir en Android Studio:**
   Abre la carpeta clonada y espera a que finalice la sincronización de Gradle.

4. **Configurar el túnel local con el emulador (o móvil por USB):**
   Con el emulador encendido (o el dispositivo conectado con depuración USB), ejecuta en una terminal:
   ```bash
   adb reverse tcp:8080 tcp:8080
   ```
   *(El proyecto incluye `network_security_config.xml` para permitir tráfico HTTP local durante el desarrollo).*

5. **Ejecutar:**
   Pulsa **Run `app`** en Android Studio.

   ## Autor

**Alejandro Morales Madrigal** — [@AlejandroMoralesMadrigal77](https://github.com/AlejandroMoralesMadrigal77)  
Proyecto de **2º DAM** (Desarrollo de Aplicaciones Multiplataforma).
