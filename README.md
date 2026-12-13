
# ☕ Mi Cafetería – Aplicación Android
Mi Cafetería es una aplicación móvil desarrollada para Android utilizando Kotlin y Android Studio. Su objetivo es simular el funcionamiento de una cafetería, permitiendo consultar una carta de productos, personalizar bebidas y calcular el precio de los pedidos.

La aplicación utiliza la librería Room para gestionar una base de datos local donde se almacenan los productos, sus categorías y sus extra


## Funcionalidades
**Carta de productos**: muestra los productos disponibles en la cafetería.

**Base de datos local**: almacena productos, categorías y extras mediante Room.

**Detalle de productos**: permite consultar el nombre y el precio de cada producto.
**Personalización**: permite seleccionar diferentes tamaños y añadir extras.

**Configuración del pedido**: permite indicar si el pedido es para llevar y seleccionar la cantidad de azúcar.

**Cálculo de precios**: actualiza el precio según las opciones seleccionadas y acumula el importe de los productos añadidos.

**Sensor de movimiento**: utiliza el acelerómetro para detectar movimientos del dispositivo.

**Menú de información**: muestra información sobre la aplicación y su versión.
## ⚙️Tecnologias usadas

**Kotlin**: lenguaje de programación utilizado para desarrollar la lógica de la aplicación.

**Android Studio**: entorno de desarrollo utilizado para crear y ejecutar el proyecto.

**Room**: librería de persistencia utilizada para gestionar la base de datos local.
**SQLite**: sistema de almacenamiento de datos utilizado por Room.

**XML**: lenguaje utilizado para diseñar las interfaces de usuario.

**Coroutines**: permiten ejecutar operaciones asíncronas, como las consultas a la base de datos.

**LifecycleScope**: permite gestionar las corrutinas vinculadas al ciclo de vida de las Activities.

**Android Sensor API**: utilizada para detectar movimientos del dispositivo mediante el acelerómetro.


## Arquitectura
**CafeteriaDatabase**: clase principal que configura y proporciona acceso a la base de datos.

**DAO**: interfaces encargadas de realizar las consultas, inserciones, actualizaciones y eliminaciones.

**Entities**: clases que representan las tablas de la base de datos.

**ProductoCompleto**: clase que permite recuperar un producto junto con su categoría y sus extras.

**ProductosRepositorio**: intermediario entre la interfaz de usuario y la base de datos.
## 📱 Interfaz de usuario
**Pantalla principal**: muestra la carta de la cafetería y permite seleccionar un producto.

**Pantalla de detalle**: permite personalizar el producto seleccionado, consultar su precio y añadirlo al pedido.




## 🚀 Cómo Ejecutar el Proyecto

    1. Descargar o clonar el repositorio
    2. Abrir el proyecto con Android Studio.
    3. Esperar a que Gradle sincronice las dependencias.
    4. Seleccionar un emulador o dispositivo Android.
    5. Ejecutar la aplicación mediante el botón Run.

La base de datos local se crea automáticamente al iniciar la aplicación por primera vez y se inicializan las categorías de la cafetería.

