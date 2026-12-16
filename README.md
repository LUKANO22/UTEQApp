# UTEQ App

App Android (Kotlin) de la Universidad Técnica Estatal de Quevedo (UTEQ) con **3 perfiles**: Estudiante, Profesor y Visitante externo. Cada perfil tiene su propio menú lateral y su propia pantalla de inicio.

---

## Funciones

| Sección | Qué hace | Datos |
|---|---|---|
| **Inicio** | Saludo según el perfil, cuadrícula de secciones y redes sociales | — |
| **Noticias UTEQ** | Tarjetas con imagen, categoría, titular y fecha; abren la noticia completa | Supabase · `noticias` |
| **Resúmenes semanales** | Videos de YouTube con miniatura y fecha | Supabase · `videos_youtube` |
| **Revistas UTEQ** | Revista Mensual, o Revistas científicas → ediciones → artículos (resumen, PDF y HTML) | Supabase · `revistas` y servicios web UTEQ |
| **Clientes** | Lista y detalle de cada cliente | Datos de ejemplo |
| **Productos** | Catálogo | Datos de ejemplo |
| **Redes sociales** | TikTok, YouTube y Facebook de la UTEQ | — |

### Perfiles

| Perfil | Nombre en la cabecera | Opciones del menú |
|---|---|---|
| Estudiante | Diego Lucas | Inicio, Noticias, Resúmenes, Revistas, Clientes, Productos, Redes |
| Profesor | Ing. Docente UTEQ | Inicio docente, Estudiantes / Tutorías, Noticias, Revistas científicas, Resúmenes, Redes |
| Visitante externo | Visitante | Bienvenida, Noticias, Resúmenes, Revistas, Servicios y productos, Redes |

Se cambia de perfil en el **menú lateral (☰)**, tocando el nombre o la flecha de la cabecera.

La app recuerda el último perfil usado.

## Cómo ejecutar

1. Android Studio → **File → Open** → carpeta `Miapp`.
2. Esperar el **Gradle Sync**.
3. Elegir emulador o celular y presionar **Run ▶** (necesita Internet).

## Navegación

```mermaid
flowchart LR
    Home[Inicio] --> Noticias
    Home --> Videos[Resúmenes semanales]
    Home --> Revistas
    Home --> Clientes --> Detalle
    Home --> Productos
    Home --> Redes[Redes sociales]
    Revistas --> Mensual[Revista Mensual]
    Revistas --> Journals[Revistas científicas]
    Journals -- journal_id --> Issues[Ediciones]
    Issues -- issue_id --> Pubs[Artículos]
    Pubs -- HTML --> Html[Visor HTML]
    Pubs -- PDF --> DM((Descarga))
```

Una sola actividad (`MainActivity`) con **Navigation Component**: cada pantalla es un *fragment* y el mapa está en `res/navigation/nav_graph.xml`.

## Estructura

```
app/src/main/
├── java/com/example/miapp/
│   ├── MainActivity.kt          Barra superior, menú lateral, cambio de perfil
│   ├── Perfil.kt                Los 3 perfiles y la sesión (recuerda el último)
│   ├── HomeFragment.kt          Inicio
│   ├── ListaFragment.kt         Base de las listas: carga, vacío, error y "tocar para actualizar"
│   ├── NoticiasFragment.kt      ┐
│   ├── VideosFragment.kt        ├ Listas desde Supabase
│   ├── RevistaMensualFragment.kt┘
│   ├── RevistasFragment.kt      Elegir Mensual o Científicas
│   ├── JournalsFragment.kt      Nivel 1: revistas científicas
│   ├── IssuesFragment.kt        Nivel 2: ediciones
│   ├── PubsFragment.kt          Nivel 3: artículos
│   ├── HtmlFragment.kt          Visor HTML restringido
│   ├── ClientesFragment.kt      Lista de clientes
│   ├── DetalleFragment.kt       Detalle del cliente
│   ├── ProductosFragment.kt     Catálogo
│   ├── TikTokFragment.kt        Redes sociales
│   ├── Tarjetas.kt              Adaptador genérico y cómo se llena cada tarjeta
│   ├── Modelos.kt               Noticia, VideoYt, Revista, Journal, Numero, Articulo, Cliente, Producto
│   └── Red.kt                   Volley, Supabase (API REST), servicios web y enlaces
└── res/
    ├── layout/                  fragment_*.xml (pantallas), item_*.xml (tarjetas), view_lista.xml (lista común)
    ├── menu/                    drawer_menu (estudiante), drawer_menu_profesor, drawer_menu_externo
    ├── navigation/nav_graph.xml Mapa de pantallas
    └── values/                  colors, dimens, strings, themes (estilos)
```

## Fuentes de datos

**Supabase** (API REST con Volley; URL y clave en `Red.kt`): tablas `noticias`, `videos_youtube` y `revistas`.

**Revistas científicas** — base `https://revistas.uteq.edu.ec/ws/`:

| Nivel | Pantalla | Endpoint | Recibe | Envía |
|---|---|---|---|---|
| Revistas | `JournalsFragment` | `journals.php` | — | `journal_id` |
| Ediciones | `IssuesFragment` | `issues.php?j_id=` | `journal_id` | `issue_id` |
| Artículos | `PubsFragment` | `pubs.php?i_id=` | `issue_id` | PDF / HTML |

- El PDF se descarga con `DownloadManager` (`/article/view/` → `/article/download/`).
- El visor HTML tiene JavaScript desactivado y no sale del dominio `revistas.uteq.edu.ec`.
- Tocar un artículo muestra su resumen.

## Diseño

Todo el aspecto se controla en `res/values/`:

| Color | Valor | Uso |
|---|---|---|
| `uteq_green` | `#0B7A1A` | Barra superior, acciones, íconos |
| `uteq_green_dark` | `#064E10` | Degradados |
| `uteq_green_light` | `#E3F1E5` | Fondos suaves, perfil activo |
| `uteq_gold` | `#8A6D00` | Etiquetas |
| `fondo` | `#F5F7F5` | Fondo de pantallas |

Estilos principales (`themes.xml`): `Tarjeta`, `Tarjeta.Lista`, `Texto.*`, `BotonContorno`, `BotonRed`, `CategoriaNoticia`.

## Personalizar

| Quiero cambiar… | Dónde |
|---|---|
| Nombre, rol o foto de un perfil | `Perfil.kt` |
| Opciones del menú de un perfil | `res/menu/drawer_menu*.xml` |
| Enlaces de redes sociales | `Red.kt` → `Enlaces.YOUTUBE`, `TIKTOK`, `FACEBOOK` |
| Clientes o productos | `ClientesFragment.kt`, `ProductosFragment.kt` |
| Colores | `res/values/colors.xml` |

## Integración con UTEQ News (conexión a Supabase)
- Noticias, Resúmenes semanales y Revista Mensual usan ahora el **SDK oficial de Supabase**
  (`SupabaseProvider.kt` → `SupabaseProvider` + `Repo`), igual que el proyecto UTEQ News.
- Las revistas científicas siguen con Volley (`Red.kt` → `RevistasWs`), igual que en UTEQ News.
- El diseño no cambió: se siguen usando `ListaFragment`, `Tarjetas` y los mismos layouts.
- Si una consulta falla, el mensaje muestra entre paréntesis el detalle real del error.
