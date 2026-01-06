const notificaciones = (() => {
    const API = "/api/notificaciones";

    // Cargar todas las notificaciones
    async function cargarNotificaciones() {
        try {
            const response = await fetch(API);
            const data = await response.json();
            
            mostrarNotificaciones(data);
            actualizarContadores(data);
            actualizarBadgeNavbar();
            
        } catch (err) {
            console.error("Error al cargar notificaciones:", err);
            mostrarError("Error al cargar las notificaciones");
        }
    }

    // Mostrar notificaciones en el HTML
    function mostrarNotificaciones(notificaciones) {
        const container = document.getElementById('listaNotificaciones');
        
        if (notificaciones.length === 0) {
            container.innerHTML = `
                <div class="text-center py-4">
                    <h5 class="text-muted">📭 No hay notificaciones</h5>
                    <p class="text-muted">¡Realiza una compra para ver las notificaciones!</p>
                </div>
            `;
            return;
        }

        let html = '';
        notificaciones.forEach(notif => {
            const fechaFormateada = formatearFecha(notif.fechaCreacion);
            const claseLeida = notif.leida ? 'leida' : 'no-leida';
            const iconoEstado = notif.leida ? '✅' : '🔔';
            
            html += `
                <div class="notification-card ${claseLeida}" id="notif-${notif.id}">
                    <div class="d-flex justify-content-between align-items-start">
                        <div class="flex-grow-1">
                            <div class="d-flex align-items-center mb-2">
                                <span class="me-2">${iconoEstado}</span>
                                <h6 class="mb-0 ${notif.leida ? 'text-muted' : 'text-primary'}">
                                    ${notif.mensaje}
                                </h6>
                            </div>
                            <div class="d-flex justify-content-between align-items-center">
                                <small class="text-muted">
                                    📚 Curso: <strong>${notif.curso}</strong>
                                </small>
                                <small class="text-muted">
                                    📅 ${fechaFormateada}
                                </small>
                            </div>
                        </div>
                        <div class="btn-group btn-group-sm ms-3">
                            ${!notif.leida ? `
                                <button onclick="notificaciones.marcarComoLeida(${notif.id})" 
                                        class="btn btn-outline-success btn-sm" 
                                        title="Marcar como leída">
                                    ✓
                                </button>
                            ` : ''}
                            <button onclick="notificaciones.eliminarNotificacion(${notif.id})" 
                                    class="btn btn-outline-danger btn-sm" 
                                    title="Eliminar">
                                🗑️
                            </button>
                        </div>
                    </div>
                </div>
            `;
        });
        
        container.innerHTML = html;
    }

    // Actualizar contadores
    function actualizarContadores(notificaciones) {
        const total = notificaciones.length;
        const noLeidas = notificaciones.filter(n => !n.leida).length;
        
        document.getElementById('totalNotificaciones').textContent = total;
        document.getElementById('totalNoLeidas').textContent = noLeidas;
    }

    // Actualizar badge en el navbar
    async function actualizarBadgeNavbar() {
        try {
            const response = await fetch(`${API}/count-no-leidas`);
            const count = await response.json();
            
            const badge = document.getElementById('badgeNotificaciones');
            if (count > 0) {
                badge.textContent = count;
                badge.style.display = 'inline';
            } else {
                badge.style.display = 'none';
            }
        } catch (err) {
            console.error("Error al actualizar badge:", err);
        }
    }

    // Marcar como leída
    async function marcarComoLeida(id) {
        try {
            const response = await fetch(`${API}/leer/${id}`, {
                method: 'PUT'
            });
            
            if (response.ok) {
                // Actualizar visualmente la notificación
                const notifElement = document.getElementById(`notif-${id}`);
                notifElement.classList.remove('no-leida');
                notifElement.classList.add('leida');
                
                // Recargar para actualizar contadores
                cargarNotificaciones();
            }
        } catch (err) {
            console.error("Error al marcar como leída:", err);
            mostrarError("Error al marcar la notificación como leída");
        }
    }

    // Marcar todas como leídas
    async function marcarTodasComoLeidas() {
        if (!confirm("¿Marcar todas las notificaciones como leídas?")) {
            return;
        }
        
        try {
            const response = await fetch(`${API}/leer-todas`, {
                method: 'PUT'
            });
            
            if (response.ok) {
                cargarNotificaciones();
                mostrarExito("Todas las notificaciones marcadas como leídas");
            }
        } catch (err) {
            console.error("Error al marcar todas como leídas:", err);
            mostrarError("Error al marcar las notificaciones como leídas");
        }
    }

    // Eliminar notificación
    async function eliminarNotificacion(id) {
        if (!confirm("¿Eliminar esta notificación?")) {
            return;
        }
        
        try {
            const response = await fetch(`${API}/${id}`, {
                method: 'DELETE'
            });
            
            if (response.ok) {
                cargarNotificaciones();
                mostrarExito("Notificación eliminada");
            }
        } catch (err) {
            console.error("Error al eliminar notificación:", err);
            mostrarError("Error al eliminar la notificación");
        }
    }

    // Crear notificación de compra (llamada desde carrito)
    async function crearNotificacionCompra(nombreCurso) {
        try {
            const response = await fetch(`${API}/compra`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ nombreCurso: nombreCurso })
            });
            
            if (response.ok) {
                console.log(`Notificación creada para curso: ${nombreCurso}`);
                return true;
            }
        } catch (err) {
            console.error("Error al crear notificación de compra:", err);
        }
        return false;
    }

    // Funciones auxiliares
    function formatearFecha(fechaString) {
        const fecha = new Date(fechaString);
        return fecha.toLocaleString('es-ES', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    function mostrarError(mensaje) {
        const container = document.getElementById('listaNotificaciones');
        container.innerHTML = `
            <div class="alert alert-danger" role="alert">
                <strong>Error:</strong> ${mensaje}
            </div>
        `;
    }

    function mostrarExito(mensaje) {
        // Crear un toast o alerta temporal
        const alertDiv = document.createElement('div');
        alertDiv.className = 'alert alert-success alert-dismissible fade show position-fixed';
        alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
        alertDiv.innerHTML = `
            <strong>¡Éxito!</strong> ${mensaje}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        
        document.body.appendChild(alertDiv);
        
        // Remover después de 3 segundos
        setTimeout(() => {
            if (alertDiv.parentNode) {
                alertDiv.parentNode.removeChild(alertDiv);
            }
        }, 3000);
    }

    // Exponer funciones públicas
    return {
        cargarNotificaciones,
        marcarComoLeida,
        marcarTodasComoLeidas,
        eliminarNotificacion,
        crearNotificacionCompra,
        actualizarBadgeNavbar
    };
})();