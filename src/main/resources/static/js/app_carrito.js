const carrito = (() => {
    const API = "/api/v2/carrito";

    async function listarCarrito() {
        try {
            const response = await fetch(API);
            const cursos = await response.json();
            const tbody = document.querySelector("#tablaCarrito tbody");
            const totalCurso = document.getElementById("totalCarrito");
            tbody.innerHTML = "";
            totalCurso.textContent = cursos.length;

            cursos.forEach(curso => {
                const fila = `
                <tr>
                    <td>${curso.id}</td>
                    <td>${curso.nombre}</td>
                    
                    <td>
                        <button onClick="carrito.eliminarCurso(${curso.id})">Eliminar</button>
                    </td>
                </tr>
                `;
                tbody.innerHTML += fila;
            });
        } catch (err) {
            console.error("Error al cargar el carrito", err);
        }
    }

    async function agregarCurso(id) {
        try {
            await fetch(`${API}/agregar/${id}`,
                { method: "POST" }
            );
            alert("Curso agregado al carrito");
            listarCarrito();
            if (typeof listarCursos !== 'undefined') {
                listarCursos();
            }
        } catch (err) {
            console.error("Error al agregar al carrito", err);
        }
    }

    async function eliminarCurso(id) {
        try {
            await fetch(`${API}/eliminar/${id}`,
                { method: "DELETE" }
            );
            alert("El curso se eliminó del carrito");
            listarCarrito();
            if (typeof listarCursos !== 'undefined') {
                listarCursos();
            }
        } catch (err) {
            console.error("Error al eliminar el curso del carrito", err);
        }
    }

    async function vaciarCarrito() {
        if (confirm("¿Estás seguro de vaciar el carrito?")) {
            await fetch(`${API}/vaciar`,
                { method: "DELETE" }
            );
            alert("El carrito está vacío.");
            listarCarrito();
        }
    }

    async function confirmarCompra() {
        const total = document.getElementById("totalCarrito").textContent;
        if (parseInt(total) === 0) {
            alert("El carrito está vacío.");
            return;
        }

        if (confirm(`¿Desea confirmar su compra por ${total} curso(s)?`)) {
            try {
                // Primero obtenemos los cursos del carrito antes de confirmar
                const carritoResponse = await fetch(API);
                const cursosEnCarrito = await carritoResponse.json();

                // Confirmar la compra
                const response = await fetch(`${API}/confirmar`, { method: "POST" });
                const mensaje = await response.text();

                // Crear notificaciones para cada curso comprado
                if (cursosEnCarrito && cursosEnCarrito.length > 0) {
                    for (const curso of cursosEnCarrito) {
                        await crearNotificacionCompra(curso.nombre);
                    }
                }

                alert(mensaje);
                listarCarrito();
                
                // Actualizar la lista de cursos si la función existe
                if (typeof listarCursos !== 'undefined') {
                    listarCursos();
                }
                if (typeof curso !== 'undefined' && curso.listarCursos) {
                    curso.listarCursos();
                }

            } catch (err) {
                console.error("Error al confirmar compra", err);
                alert("Error al procesar la compra");
            }
        }
    }

    // Función para crear notificación de compra
    async function crearNotificacionCompra(nombreCurso) {
        try {
            const response = await fetch('/api/notificaciones/compra', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ nombreCurso: nombreCurso })
            });

            if (!response.ok) {
                console.error(`Error al crear notificación para ${nombreCurso}`);
            }
        } catch (err) {
            console.error("Error al crear notificación de compra:", err);
        }
    }

    return { 
        listarCarrito, 
        agregarCurso, 
        eliminarCurso, 
        vaciarCarrito, 
        confirmarCompra 
    };
})();