# Comercio Criollo (`comerciocriollo`)

Fabric, Minecraft 26.3, Java 25. Pesos colombianos y quienes los reciben. Hay que tenerlo en cliente y servidor.

- **Peso colombiano (`peso_colombiano`)**: se cambia por esmeraldas con el tendero.
- **Tendero de barrio (`tendero`)**: cambia divisas, compra cosechas y vende víveres, la **ruana** y, por 20 pesos, un mapa de otro pueblo.
- **Vendedor ambulante (`vendedor_ambulante`)**: de frutas o de café. Vende el **sombrero vueltiao**.
- **Mecánico (`mecanico`)**: vende vehículos armados, sus mejoras y carbón vegetal, y compra hierro. Vive en el taller de `pueblocriollo`; no aparece suelto.
- **Panadera (`panadera`)**: compra huevos y maíz, y vende amasijos de `gastronomia` y repostería.
- **Pescador (`pescador`)**: compra bacalao, pez tropical y pez globo, y vende nenúfares, pepinos de mar, escamas de tortuga y conchas de nautilo.
- **Artesana (`artesana`)**: vende las cuatro **artesanías** (abajo) y adornos, instrumentos y discos de otros mods.
- **Tablero de encargos (`tablero_encargos`)**: trabajos pagados en pesos que cambian cada día. Está en la plaza de `pueblocriollo` y se puede fabricar (4 tablones, papel, 1 peso y 2 palos).
- **Cajero automático (`cajero_automatico`)**: guarda tus pesos en una cuenta, a salvo si mueres, y los transfiere a otros jugadores (ver [Cajero](#cajero-automático)).
- **Ruana (`ruana`)**: evita el congelamiento y da Resistencia de noche o en biomas fríos.
- **Sombrero vueltiao (`sombrero_vueltiao`)**: Suerte, Velocidad bajo el sol y 25 % de descuento con estos comerciantes.

La panadera aparece de vez en cuando en praderas de girasoles y bosques de flores; el pescador, en playas, pantanos y manglares; la artesana, en desiertos y mesetas de sabana. En `pueblocriollo` tienen puesto fijo.

## Artesanías

Bloques de adorno que solo vende la artesana: las compras grandes en pesos. No se fabrican. Al romperlos se recuperan.

| Artesanía | Pesos |
|---|---|
| Mochila wayuu (`mochila_wayuu`) | 56 |
| Chiva de barro (`chiva_barro`) | 80 |
| Máscara de marimonda (`mascara_marimonda`) | 96 |
| Balsa muisca (`balsa_muisca`) | 128 |

Un precio de más de 64 pesos se paga con dos pilas. El descuento baja la primera. Reunir las cuatro da el logro *Un museo en la casa*.

## Cajero automático

Mide dos bloques de alto. Se fabrica con `IGI` / `R$R` / `IHI`: lingotes de hierro (`I`), panel de vidrio (`G`), redstone (`R`), 1 peso (`$`) y tolva (`H`). Clic derecho para abrirlo.

- **Ingresar y sacar** 1, 16, 64 o todo. Solo salen los pesos que te quepan en el inventario.
- **Transferir** 1, 16 o 64 a otro jugador conectado. El botón con el nombre cambia de destinatario. A los dos les llega un aviso.
- La cuenta es tuya, no del bloque: sirve en cualquier cajero y no se pierde al morir ni al romperlo. Guarda hasta 1 000 000 de pesos y no da intereses.

## Encargos

Cada zona de 192 × 192 bloques ofrece cada día 4 pedidos y 4 paquetes, compartidos entre todos los jugadores y todos los tableros de la zona. Romper, mover o añadir un tablero cerca no los renueva. Cambian con el día del mundo, así que dormir trae encargos nuevos; si el ciclo de día está detenido, no cambian.

- **Pedidos**: entrega lo que piden (cosechas, cuero, sopas de `gastronomia`…) y cobra ahí mismo. Cada uno se puede hacer 2 veces al día.
- **Paquetes**: deja 4 pesos de depósito, llévalo a otro tablero a 300 bloques o más y haz clic derecho con él en la mano. Paga 8 pesos más 1 por cada 50 bloques extra, hasta 40. El paquete suele sugerir las coordenadas de un pueblo; el tendero de la zona vende el mapa de ese mismo pueblo. Los pueblos generados antes de esta versión no tienen tablero.

### Viajeros

Con `garage` instalado, cada zona ofrece además 3 viajeros al día.

1. Deja 4 pesos en el tablero y recibes un **tiquete**; el viajero aparece a tu lado y espera ahí.
2. Súbete a un vehículo de `garage` con un puesto libre y parquéalo cerca: el viajero camina hasta él y se sube. Si te bajas, él también; si vuelves, se sube otra vez. No va a pie.
3. Haz clic derecho con el tiquete en otro tablero a 300 bloques o más, con el viajero a 32 bloques o menos. Paga una vez y media lo de un paquete (12 a 60 pesos).

En **taxi** paga un cuarto más (15 a 75 pesos). En la moto cabe uno, y en el taxi, la chiva y el autobús van los tres. El motocarguero y la bicicleta no tienen puesto. Un viajero no recibe daño, solo viaja con quien tomó su tiquete y se va si pasan 3 días de Minecraft.

### Carga

Con `garage` instalado, cada zona ofrece 36 **guacales** al día. Cada uno cuesta 1 peso de depósito y ocupa un espacio, así que se llevan tantos como quepan en el baúl: 9 en la moto y la bicicleta, 18 en el Twingo y el motocarro, 27 en el taxi y el autobús, y los 36 en el Yipao, la chalupa, el motocarguero y la chiva. Con el baúl ampliado caben 27 en la moto y la bicicleta y los 36 en los demás.

- Con guacales encima se camina un 60 % más lento y no se puede montar ni planear: van en el baúl (agacharse + clic derecho). No caben en cajas de shulker ni sacos.
- Clic derecho con uno en la mano en otro tablero a 300 bloques o más entrega todos los que lleves. Cada uno paga 3 pesos más 1 por cada 350 bloques extra, hasta 7.

### Confianza del pueblo

Cada encargo te da puntos en ese pueblo: 1 por pedido, 2 por paquete, 3 por viajero y 1 por cada 6 guacales entregados juntos; todos menos el pedido cuentan en el pueblo de salida y en el de llegada. Son de cada jugador, no caducan y no se pierden al mover el tablero. El título del tablero muestra tu nivel y los puntos que faltan.

| Nivel | Puntos | Descuento |
|---|---|---|
| Forastero | 0 | 0 % |
| Conocido | 6 | 5 % |
| Vecino | 20 | 10 % |
| Compadre | 50 | 15 % |

El descuento vale con los comerciantes de este mod que estén a 128 bloques o menos del primer tablero donde alguien cumplió un encargo, y se suma al del sombrero vueltiao (40 % como máximo). El precio normal sale tachado. Un tablero en tu propia base también crea un pueblo. Los aldeanos y sus cambios por esmeraldas no se tocan.

## Con otros mods

Ninguno es obligatorio. Si están instalados:

| Mod | Qué se añade |
|---|---|
| `gastronomia` | Los comerciantes venden frutas, tinto, café campesino, empanadas, chocoramo y bon bon bum; la panadera, pandebonos, buñuelos, arepas y tamales. Sin él, el vendedor de frutas ofrece fruta vanilla y la panadera, repostería vanilla |
| `faunacriolla` | El vendedor ambulante vende plumas de cóndor |
| `pueblocriollo` | Pone un tablero en cada plaza, puestos de panadería y artesanías, y un pescador en el caserío; es el destino que sugieren los paquetes |
| `garage` | El tablero ofrece viajeros y guacales de carga. El mecánico vende los diez vehículos, de 12 pesos (bicicleta) a 64 (chiva), y sus cuatro mejoras: tanque grande (48), llantas de taco (64), baúl ampliado (88) y motor reforzado (128). Las recetas de crafteo no cambian |
| `homestead` | El tendero vende sillas Rimax (6) y hamacas (16), y la artesana, mecedoras (20) |
| `juegoscriollos` | El tendero vende 8 mechas (6), tejos (8) y un trompo (5); la artesana, el juego de rana (48), 3 argollas (6) y una cometa (12), y el vendedor ambulante, una argolla (3) |
| `musicacriolla` | El tendero vende cuatro discos (24). La artesana, instrumentos (16–48) y los discos de champeta, mapalé, porro, joropo, bambuco y currulao (24) |
| `puebloyparamo` | La artesana vende macetas de geranios y faroles coloniales |
| `mitosyfauna` | Los mitos sueltan pesos: 6–12, y El Sombrerón y la Madremonte 8–16 |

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
