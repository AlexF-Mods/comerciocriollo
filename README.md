# Comercio Criollo (`comerciocriollo`)

Fabric, Minecraft 26.3, Java 25. Pesos colombianos y quienes los reciben. Hay que tenerlo en cliente y servidor.

- **Peso colombiano (`peso_colombiano`)**: se cambia por esmeraldas con el tendero.
- **Tendero de barrio (`tendero`)**: cambia divisas, compra cosechas y vende víveres y la **ruana**.
- **Vendedor ambulante (`vendedor_ambulante`)**: de frutas o de café. Vende el **sombrero vueltiao**.
- **Mecánico (`mecanico`)**: vende vehículos armados y carbón vegetal, y compra hierro. Vive en el taller de `pueblocriollo`; no aparece suelto.
- **Ruana (`ruana`)**: evita el congelamiento y da Resistencia de noche o en biomas fríos.
- **Sombrero vueltiao (`sombrero_vueltiao`)**: Suerte, Velocidad bajo el sol y 25 % de descuento con estos comerciantes.

## Con otros mods

Ninguno es obligatorio. Si están instalados:

| Mod | Qué se añade |
|---|---|
| `gastronomia` | Los comerciantes venden frutas, tinto, café campesino, empanadas, chocoramo y bon bon bum. Sin él, el vendedor de frutas ofrece fruta vanilla |
| `faunacriolla` | El vendedor ambulante vende plumas de cóndor |
| `garage` | El mecánico vende los siete vehículos, de 36 pesos (moto) a 64 (chiva). Las recetas de crafteo no cambian |
| `homestead` | El tendero vende sillas Rimax (6) y hamacas (16) |
| `musicacriolla` | El tendero vende los cuatro discos (24) |
| `mitosyfauna` | Los mitos sueltan pesos: 6–12, y El Sombrerón 8–16 |

## Configuración

`config/comerciocriollo.json` se crea en el primer arranque. Los valores fuera de rango se corrigen; un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `pesosPerEmerald` | `16` | 1–64 | Pesos por esmeralda |
| `enableGastronomiaIntegration` | `true` | | Vender comida de `gastronomia` si está instalado |

## Viene de `mitosyfauna`

Este contenido estaba en `mitosyfauna` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada entidad e ítem. Las opciones que tuvieras en `config/mitosyfauna.json` se copian la primera vez. No se puede combinar con `mitosyfauna` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.
