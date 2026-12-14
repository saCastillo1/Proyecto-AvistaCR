## AvistaCR

Proyecto para el curso de desarrollo de aplicaciones Android - UTN.

## Descripción

AvistaCR es una app para llevar un registro de los animales que uno ve en Costa Rica.
La idea es que cada vez que se vea un ave, un mono, una iguana o cualquier otro animal,
pueda guardar el avistamiento con una foto, el lugar donde lo vi, la fecha y algunas notas.

Los avistamientos se pueden ver en una lista, buscar por especie, filtrar por tipo de animal, provincia o fecha y ordenar.
Más adelante la idea es verlos todos en un mapa.

## Integrante

Saray Castillo

## Funcionalidades

- Agregar, ver, editar y eliminar avistamientos.
- Guardar los avistamientos en una base de datos para que no se pierdan al cerrar la app.
- Buscar un avistamiento por su id en el formulario para entrar en modo edición.
- Lista con un buscador y filtros por tipo de animal, provincia y fecha, además de un orden.
- Mensaje de confirmación antes de actualizar y antes de eliminar.
- Validaciones en el formulario para los campos obligatorios, el largo de la especie y de las notas, y la fecha.
- Pendiente: tomar la foto con la cámara o elegirla de la galería.
- Pendiente: usar la ubicación actual o marcarla en el mapa, y ver los avistamientos como pines en un mapa real.

## Mockups

Estos mockups fueron el diseño inicial de la app, algunas cosas cambiaron al usar los componentes vistos en clase.

Los diseños se hicieron siguiendo Material Design 3, que es la guía de diseño de Android.

Pantalla principal (lista), detalle y formulario:

<img src="docs/mockups/1_lista.png" width="220"> <img src="docs/mockups/2_detalle.png" width="220"> <img src="docs/mockups/3_formulario.png" width="220">

Mapa y diálogos:

<img src="docs/mockups/4_mapa.png" width="220"> <img src="docs/mockups/5_dialog_eliminar.png" width="220"> <img src="docs/mockups/6_dialog_foto.png" width="220">

## Descripción de las pantallas

- Lista: es la pantalla principal y muestra los avistamientos guardados con el buscador, los filtros y la cantidad arriba.
- Lista: el botón Add new abre el formulario y el botón Map abre la pantalla del mapa.
- Detalle: muestra los datos y las notas del avistamiento, y desde el menú de arriba se puede editar o eliminar.
- Formulario: sirve para crear un avistamiento o buscar uno por su id para editarlo.
- Formulario: los botones de guardar, eliminar y cancelar están en el menú de arriba.
- Mapa: por ahora muestra la cantidad de avistamientos según el tipo de animal escogido, y el mapa real queda pendiente.
- Dialog eliminar: pide confirmación antes de borrar un registro.
- Dialog actualizar: pide confirmación antes de guardar los cambios de un registro.
- Dialog foto: permite escoger entre cámara o galería, y por ahora muestra un mensaje de que viene pronto.

## Algunas decisiones de diseño que tomé:
- Los botones Add new y Map están abajo de la lista para llegar rápido al formulario y al mapa.
- Los filtros están siempre visibles arriba de la lista para no tener que buscarlos en un menú.
- Cada tipo de animal tiene una etiqueta en la lista para reconocerlo rápido.
- Antes de eliminar o actualizar se pide confirmación, porque no se puede deshacer.


## Tarea 6 - Base de datos

En esta tarea agregué una base de datos con Room para que los avistamientos queden guardados aunque se cierre la app.
Antes los datos estaban en una lista en memoria, entonces se perdían cada vez que la app se cerraba.

- Agregué Room y KSP al proyecto en libs.versions.toml y en los archivos de gradle.
- Creé SightingEntity, que es la tabla tbl_sightings con los datos del avistamiento y su ubicación.
- Creé SightingDao con las consultas para listar, buscar por id, insertar, actualizar y eliminar.
- Creé AppDatabase, que crea una sola instancia de la base de datos para toda la app.
- Creé RoomDataRepository, que usa el DAO y cumple la misma interfaz ISightingRepository que ya tenía el proyecto.
- RepositoryProvider ahora entrega el repositorio de Room en vez del de memoria.
- Las funciones del repositorio y de los ViewModels ahora son suspend, y las pantallas las llaman con lifecycleScope.launch para no trabajar en el hilo principal.
- Eliminé MemoryDataRepository y SampleData porque ya no se usan.
- Cambié las pantallas para usar los componentes que vimos en clase, como Spinner, EditText, Button y AlertDialog.
- Los filtros de tipo, provincia y orden ahora son Spinner, y el filtro de fecha usa dos DatePickerDialog, uno para desde y otro para hasta.
- La barra de abajo y el botón flotante los cambié por botones normales para agregar un avistamiento y para ir al mapa.
- El formulario ahora usa EditText y Spinner, y los botones de guardar, eliminar y cancelar quedaron en el menú de arriba.
- La opción para escoger la foto ahora es un AlertDialog.

## Funcionalidades completadas

- Crear un avistamiento desde el formulario y guardarlo en la base de datos.
- Ver la lista de avistamientos con el buscador y los filtros por tipo, provincia y fecha.
- Ver el detalle de un avistamiento.
- Buscar un avistamiento por su id en el formulario para entrar en modo edición.
- Editar un avistamiento con un diálogo que pide confirmación antes de actualizar.
- Eliminar un avistamiento con un diálogo que pide confirmación antes de borrar.
- Los datos se mantienen después de cerrar y volver a abrir la app.

## Funcionalidades pendientes

- Tomar la foto con la cámara o elegirla de la galería, por ahora el diálogo muestra un mensaje de que viene pronto.
- Usar la ubicación actual del teléfono al registrar un avistamiento.
- Marcar la ubicación en el mapa desde el formulario.
- Mostrar los avistamientos como pines en un mapa real, por ahora la pantalla del mapa solo muestra la cantidad.

## Video

Video de la app funcionando: https://drive.google.com/file/d/19ICG43tkVvFBctzjUiD0uMXg3lSAsrMv/view?usp=sharing
