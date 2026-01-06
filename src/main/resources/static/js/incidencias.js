const API_URL = '/api/incidencias';

document.addEventListener('DOMContentLoaded', fetchIncidencias);

function fetchIncidencias() {
    fetch(API_URL)
        .then(response => response.json())
        .then(incidencias => {
            const tableBody = document.querySelector('#incidenciasTable tbody');
            tableBody.innerHTML = '';
            if (incidencias.length === 0) {
                tableBody.innerHTML = '<tr><td colspan="8">No hay incidencias registradas.</td></tr>';
                return;
            }
            incidencias.forEach(incidencia => {
                const row = tableBody.insertRow();
                row.insertCell().textContent = incidencia.id;
                row.insertCell().textContent = incidencia.titulo;
                row.insertCell().textContent = incidencia.descripcion;
                row.insertCell().textContent = incidencia.fechaHora;
                row.insertCell().textContent = incidencia.estado;
                row.insertCell().textContent = incidencia.prioridad;
                row.insertCell().textContent = incidencia.usuario;

                const actionsCell = row.insertCell();
                const editButton = document.createElement('button');
                editButton.textContent = 'Editar';
                editButton.onclick = () => editIncidencia(incidencia.id);
                actionsCell.appendChild(editButton);

                const deleteButton = document.createElement('button');
                deleteButton.textContent = 'Eliminar';
                deleteButton.style.backgroundColor = '#dc3545';
                deleteButton.onclick = () => deleteIncidencia(incidencia.id);
                actionsCell.appendChild(deleteButton);
            });
        })
        .catch(error => {
            console.error('Error al obtener incidencias:', error);
            alert('Error al cargar las incidencias.');
        });
}

function showCreateForm() {
    document.getElementById('formTitle').innerText = 'Crear';
    document.getElementById('incidenciaForm').reset();
    document.getElementById('incidenciaId').value = '';
    document.getElementById('incidenciaFormSection').style.display = 'block';
}

function cancelForm() {
    document.getElementById('incidenciaFormSection').style.display = 'none';
}

function editIncidencia(id) {
    fetch(`${API_URL}/${id}`)
        .then(response => {
            if (!response.ok) {
                throw new Error('Incidencia no encontrada.');
            }
            return response.json();
        })
        .then(incidencia => {
            document.getElementById('formTitle').innerText = 'Editar';
            document.getElementById('incidenciaId').value = incidencia.id;
            document.getElementById('titulo').value = incidencia.titulo;
            document.getElementById('descripcion').value = incidencia.descripcion;

            document.getElementById('fechaHora').value = incidencia.fechaHora ? incidencia.fechaHora.substring(0, 16) : '';
            document.getElementById('estado').value = incidencia.estado;
            document.getElementById('prioridad').value = incidencia.prioridad;
            document.getElementById('usuario').value = incidencia.usuario;
            document.getElementById('incidenciaFormSection').style.display = 'block';
        })
        .catch(error => {
            console.error('Error al obtener incidencia para editar:', error);
            alert(error.message);
        });
}

function deleteIncidencia(id) {
    if (confirm('¿Estás seguro de que quieres eliminar esta incidencia?')) {
        fetch(`${API_URL}/${id}`, {
            method: 'DELETE'
        })
            .then(response => {
                if (response.ok) {
                    alert('Incidencia eliminada exitosamente.');
                    fetchIncidencias();
                } else {
                    alert('Error al eliminar la incidencia.');
                }
            })
            .catch(error => {
                console.error('Error al eliminar la incidencia:', error);
                alert('Error en la conexión al intentar eliminar.');
            });
    }
}

document.getElementById('incidenciaForm').addEventListener('submit', function (event) {
    event.preventDefault();

    const id = document.getElementById('incidenciaId').value;
    const method = id ? 'PUT' : 'POST';
    const url = id ? `${API_URL}/${id}` : API_URL;

    const incidenciaData = {
        id: id ? parseInt(id) : null,
        titulo: document.getElementById('titulo').value,
        descripcion: document.getElementById('descripcion').value,
        fechaHora: document.getElementById('fechaHora').value,
        estado: document.getElementById('estado').value,
        prioridad: document.getElementById('prioridad').value,
        usuario: document.getElementById('usuario').value
    };

    fetch(url, {
        method: method,
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(incidenciaData),
    })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => {
                    throw new Error(err.message || 'Error en la solicitud.');
                });
            }
            return response.json();
        })
        .then(data => {
            alert('Incidencia guardada exitosamente!');
            cancelForm();
            fetchIncidencias();
        })
        .catch((error) => {
            console.error('Error:', error);
            alert('Hubo un error al guardar la incidencia: ' + error.message);
        });
});