# Changelog

## [1.0.0] - Sin publicar

### Añadido
- El tendero vende por 20 pesos el mapa del pueblo al que ese día conviene llevar los paquetes.
- Cajero automático: una cuenta para guardar pesos, a salvo al morir, y transferencias entre jugadores.
- El mecánico vende la bicicleta (12), el taxi (54) y el autobús urbano (60) de `garage`, y los viajeros pagan un cuarto más si van en taxi.
- Peso colombiano, tendero, vendedor ambulante, ruana y sombrero vueltiao, separados de `mitosyfauna`.
- La comida y las plumas que venden salen de `gastronomia` y `faunacriolla` si están instalados; el vendedor de frutas ofrece fruta vanilla si no.
- Alias de los ids antiguos y copia de la configuración antigua: los mundos existentes no pierden nada.
- Mecánico: vende los vehículos de `garage` y carbón vegetal, y compra hierro. Las recetas de los vehículos no cambian.
- El mecánico vende también las cuatro mejoras de vehículo de `garage`, de 48 a 128 pesos.
- El tendero vende sillas Rimax y hamacas de `homestead` y los discos de `musicacriolla`.
- El tendero vende mechas, tejos y trompos; la artesana, el juego de rana, argollas y cometas, y el vendedor ambulante, argollas sueltas, si está `juegoscriollos`.
- La artesana vende también los discos de joropo, bambuco y currulao.
- Confianza del pueblo: cuantos más encargos haces en un pueblo, mejores precios te dan sus comerciantes (hasta 15 %).
- Viajeros: con `garage` instalado, el tablero ofrece personas para llevar en vehículo a otro pueblo.
- Los paquetes, viajeros y guacales también pueden ir al pueblo cafetero, al costero, al del desierto y al boyacense de `pueblocriollo`.
- Carga: con `garage` instalado, el tablero ofrece guacales que pesan demasiado para llevarlos a cuestas y viajan en el baúl.
- Panadera, pescador y artesana. El pescador compra pescado; la panadera, huevos y maíz.
- Cuatro artesanías de adorno para gastar pesos: mochila wayuu, chiva de barro, máscara de marimonda y balsa muisca (56 a 128 pesos).
- Diecisiete logros en una pestaña propia: primer peso, comerciantes, encargos, entregas, ahorros, viajeros, carga, confianza y artesanías.
- Tablero de encargos: pedidos y entregas entre pueblos, pagados en pesos y renovados cada día.
- Los mitos de `mitosyfauna` sueltan pesos, también la Madremonte, el Silbón, la Candileja y el Hombre Caimán.

### Cambiado
- Los comerciantes respiran, se mecen al andar y, parados, ofrecen la mercancía y miran a los lados.
- Los precios con descuento muestran el precio normal tachado.
- Arte nuevo: comerciantes, peso, ruana, sombrero vueltiao, huevos y tablero de encargos con techo de teja.

### Corregido
- La lluvia y la nieve atravesaban el tablero de encargos y las artesanías en 26.3.
- Los aldeanos y animales ya no intentan atravesar el tablero de encargos: lo rodean.
- El sombrero vueltiao se ve como un sombrero con ala; antes tapaba la cara de quien lo llevaba.
- La espalda del canasto de los vendedores mostraba píxeles de las piernas.
- Dos jugadores ya no pueden cobrar a la vez el último uso de un encargo, y las pantallas abiertas se actualizan.
- Dormir hasta el día siguiente trae encargos nuevos.
- Romper y volver a poner un tablero ya no renueva los encargos del día: los comparte toda la zona y se guardan con el mundo.
- El tendero y el vendedor reponen existencias cada medio día; antes se agotaban para siempre.
- Ya no desaparecen al alejarse el jugador, y los que nacen en una estructura se quedan cerca de su puesto.
