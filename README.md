# BleedingCraft - Plugin de Minecraft 26.3

Plugin para servidores **Paper 26.3** que añade un **sistema de sangrado**: al recibir
daño empiezas a desangrarte (post effect de sangre en pantalla desde un resourcepack,
sonidos y pérdida progresiva de corazones) hasta que te curas haciendo **click derecho
con un papel**, que se consume.

## 📋 Requisitos

- **Java 25** o superior
- **Maven 3.8+**
- Servidor: **Paper 26.3**
- Un **resourcepack con post effects** instalado en los clientes
  (ej: `rppe:sangre1`, `rppe:sangre2`...). El plugin solo envía el id del post effect;
  los archivos `.json/.jshn` los aporta tu pack.

## 🔨 Compilar

```bash
mvn clean package
```

El `.jar` se genera en `target/BleedingCraft-1.0.0.jar`.

## 📦 Instalación

1. Copia el `.jar` a `plugins/` de tu servidor Paper.
2. Inicia el servidor: se generan `config.yml` y `messages.yml` en `plugins/BleedingCraft/`.
3. Instala tu resourcepack de post effects (los nombres deben coincidir con `config.yml`).
4. ¡Listo!

## ⚙️ Configuración (`config.yml`)

Todo el comportamiento es configurable:

| Sección | Qué controla |
|---|---|
| `activation.mode` | `DAMAGE`, `HEARTS` o `BOTH` (por defecto) |
| `activation.damage-threshold` | Daño mínimo del golpe para empezar a sangrar |
| `activation.hearts-threshold` | Corazones por debajo de los cuales sangras |
| `progression.*` | Daño necesario para subir nivel de sangrado y nivel máximo |
| `tick.heart-loss` / `tick.interval-seconds` | Corazones perdidos cada X segundos |
| `tick.lethal` / `tick.min-health-hearts` | Si el sangrado puede matarte o dejarte al mínimo |
| `post-effect.namespace` + `directory` | Namespace (ej: `rppe`) y subcarpeta del pack |
| `post-effects` | Lista de nombres por nivel → `rppe:sangre1`, `rppe:sangre2`... |
| `sounds.start/level-up/tick/cure` | Sonido + volumen + pitch de cada evento |
| `curing.material` | Item que cura (por defecto `PAPER`), se consume al usarlo |

## 💬 Mensajes (`messages.yml`)

**TODOS los textos del plugin son configurables** en `messages.yml` usando formato
**MiniMessage** (`<red>`, `<bold>`, `<gradient>`...) con placeholders como `{level}`,
`{effect}`, `{hearts}`, `{item}`... Incluye mensajes de inicio de sangrado, empeoramiento,
tick, curación, crítico, ayuda del comando y errores de permisos.

## 🎮 Comandos

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/bleeding` (`/bleed`, `/bc`) | Ayuda | `bleeding.use` |
| `/bleeding status` | Tu estado de sangrado | `bleeding.use` |
| `/bleeding start [nivel]` | Forzar sangrado (pruebas) | `bleeding.admin` |
| `/bleeding stop [jugador]` | Curar sangrado | `bleeding.admin` |
| `/bleeding reload` | Recargar config.yml + messages.yml | `bleeding.admin` |

## 🩸 Cómo funciona

1. El jugador recibe daño → si cumple las condiciones de activación, empieza a sangrar:
   se le aplica el **post effect** configurado (`rppe:sangre1`), suena el **sonido**
   de activación y recibe el **mensaje** por chat.
2. Cada `interval-seconds` pierde `heart-loss` corazones (con sonido y aviso).
3. Si sigue recibiendo daño, sube de nivel → post effect más intenso (`sangre2`, `sangre3`...).
4. **Click derecho con papel** → se quita el post effect, suena la curación, mensaje verde
   y el papel **se consume**.

## 🛠️ Tecnologías

- Paper API 26.3 · Java 25 · Maven · Adventure/MiniMessage
- Envío de post effects vía API nativa `CustomEffect` de Paper (reflexión defensiva)
  + canal respaldo `bleedingcraft:post_effect` para packs/mods custom.

## 📝 Licencia

Uso personal / modificación libre.
