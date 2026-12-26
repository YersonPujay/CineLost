# CineLost

Aplicación de escritorio en **Java Swing** para gestionar objetos perdidos en cines. El personal registra un hallazgo, busca coincidencias por sede y zona, atiende los reclamos y deja constancia de cada devolución.

[Probar una devolución](#probar-una-devolución) · [Lógica de negocio](src/cinelost/negocio/GestorObjetos.java) · [Estructuras de datos](https://github.com/YersonPujay/CineLost/tree/main/src/cinelost/estructuras)

## Ejecución local

La compilación se verificó con **JDK 21**. Para abrir la interfaz necesitas un entorno de escritorio. La aplicación usa las bibliotecas del JDK y guarda los datos localmente.

Descarga el ZIP y descomprímelo, o clona el repositorio. Abre una terminal en la carpeta que contiene `src` y ejecuta los comandos por separado.

```sh
javac -encoding UTF-8 -d out -sourcepath src src/App.java
java -cp out App
```

- **Desde un IDE**, marca `src` como carpeta de fuentes y ejecuta [App.java](src/App.java) desde la raíz del proyecto. Las imágenes se leen desde `src/cinelost/imagenes/`.
- **Para ingresar**, elige una de las cuentas de demostración definidas en [GestorUsuarios.java](src/cinelost/negocio/GestorUsuarios.java). Usa solo datos ficticios en las pruebas.

## Probar una devolución

1. En **Registro**, añade una mochila azul con su categoría, área, fecha y hora. Conserva el código generado.
2. En **Búsqueda**, filtra por «mochila», selecciona la fila del objeto y pulsa **Nuevo reclamo**.
3. En **Reclamaciones**, completa los datos de prueba, incluido un documento ficticio de ocho dígitos, teléfono y descripción. Pulsa **Registrar reclamo**.
4. Con el reclamo al frente de la cola, pulsa **Confirmar entrega**. Si omites la verificación del propietario, el sistema debe impedir la devolución. Repite el paso marcando la casilla.
5. Revisa **Historial**. El código de la mochila debe figurar en los movimientos de registro, reclamo y devolución. Cierra la ventana y vuelve a abrir la aplicación para comprobar que la información se conservó.

## Cómo funciona

| Operación | Implementación |
| --- | --- |
| Localizar un objeto por código | El [árbol de búsqueda](src/cinelost/estructuras/ArbolBusqueda.java) mantiene un índice del catálogo. |
| Atender los reclamos | La [cola](src/cinelost/estructuras/Cola.java) respeta el orden de llegada. Un reclamo puede pasar a una lista de espera si todavía falta identificar el objeto. |
| Deshacer una devolución | Una [pila](src/cinelost/estructuras/Pila.java) conserva las acciones reversibles. Al deshacer una entrega se recupera el estado anterior del objeto y se reincorpora el reclamo. |
| Consultar movimientos | Las [listas enlazadas](src/cinelost/estructuras/ListaEnlazada.java) almacenan el catálogo y el historial. |

## Datos locales

Al cerrar la ventana, [PersistenciaArchivo](src/cinelost/persistencia/PersistenciaArchivo.java) guarda el catálogo en `datos/cinelost_datos.dat`. Primero escribe un archivo temporal y luego reemplaza el anterior. Al iniciar, la aplicación intenta recuperar el último estado guardado. Conviene mantener los archivos de prueba fuera del repositorio.
