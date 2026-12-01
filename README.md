# Requerimientos del administrador

Los requerimientos para la parte del administrador que nosotros pensamos hasta ahora son estos:

## Cuenta y perfil
- Registrarse, iniciar y cerrar sesión, recuperar contraseña (simulada: comprueba que el correo exista, no envía ningún mail).
- Editar datos personales (nombre, contacto, foto). → No incluimos.
- Editar datos del establecimiento (nombre, dirección, horarios). → No incluimos (el nombre del restaurante se carga en el registro).

## Dashboard
- Ventas del día, pedidos abiertos, mesas ocupadas/libres, productos más vendidos del día (top 3) y alertas de stock bajo (datos de ejemplo, porque el módulo de stock no lo desarrollamos todavía).

## Gestión de la carta
- ABM de categorías (Entradas, Platos principales, Bebidas, Postres). Funciona en pantalla, pero la lista se guarda en memoria y no en Room.
- ABM de productos: nombre, descripción, precio, área de preparación (cocina/barra) y disponibilidad (activar/pausar). La foto no la incluimos.

## Gestión del salón y las mesas
- Crear, editar y eliminar mesas (número, capacidad, zona).
- Ver el mapa gráfico con el estado de cada mesa.

## Gestión del personal
- Alta, baja y edición de empleados con su rol (camarero, cocinero, bartender).
- Asignar mesas a camareros y activar/desactivar empleados.
- **Agregamos: ubicación del empleado.** Se carga una dirección y se convierte en coordenadas con Retrofit + Mapbox, se puede usar la ubicación actual del teléfono (GPS) y se ve a todo el equipo en un mapa con marcadores y filtro por estado.

## Pedidos y ventas
- Ver pedidos en curso e historial, con filtros por estado y fecha (hoy, últimos 7 días, todas) y búsqueda por mesa o camarero. Los pedidos se guardan en memoria.
- Ver el detalle de un pedido y anularlo con motivo.

## Estos 4 si llegamos con el tiempo, los vamos a hacer (no llegamos a hacer)
- Caja: apertura y cierre, ingresos y egresos, ventas por método de pago.
- Stock: insumos, cantidad actual, mínimo y alertas.
- Reportes: ventas por período, productos más vendidos, rendimiento por camarero, ticket promedio.
- Notificaciones: stock bajo, cierre de caja, pedidos anulados.

## Pantallas que tenemos que maquetar
- Splash (pantalla de inicio / bienvenida)
- Login
- Registro
- Recuperar contraseña
- Dashboard (Inicio)
- Carta: lista por categorías
- Alta/edición de producto
- Salón: mapa de mesas
- Alta/edición de mesa
- Personal: lista
- Alta/edición de empleado
- Detalle de empleado (mesas asignadas)
- Pedidos: lista con filtros
- Detalle de pedido
- Caja (no desarrollamos)
- Cierre de caja (no desarrollamos)
- Stock: lista (no desarrollamos)
- Reportes (no desarrollamos)
- Notificaciones (no desarrollamos)
- Perfil y configuración del local (no desarrollamos)
- **Agregadas:** Categorías (lista y formulario), Más (menú), Mapa del equipo.

Las pantallas las hicimos con Stitch con el agente de IA que viene integrado: https://stitch.withgoogle.com/projects/8973033932582192990