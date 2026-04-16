const API = "/api/tareas";
const XML_HEADERS = {
    "Content-Type": "application/xml",
    "Accept": "application/xml"
};
const XML_ACCEPT_HEADERS = {
    "Accept": "application/xml"
};

const form = document.getElementById("tareaForm");
const lista = document.getElementById("listaTareas");
const btnRefrescar = document.getElementById("btnRefrescar");
const btnPendientes = document.getElementById("btnPendientes");
const btnTodas = document.getElementById("btnTodas");

let mostrandoPendientes = false;
let tareasActuales = [];

form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const titulo = document.getElementById("titulo").value.trim();
    const descripcion = document.getElementById("descripcion").value.trim();

    if (!titulo || !descripcion) {
        return;
    }

    await fetch(API, {
        method: "POST",
        headers: XML_HEADERS,
        body: crearXmlTarea({ titulo, descripcion })
    });

    form.reset();
    await cargar();
});

btnRefrescar.addEventListener("click", cargar);
btnPendientes.addEventListener("click", async () => {
    mostrandoPendientes = true;
    await cargar();
});
btnTodas.addEventListener("click", async () => {
    mostrandoPendientes = false;
    await cargar();
});

lista.addEventListener("click", async (event) => {
    const btn = event.target.closest("button[data-id][data-action]");
    if (!btn || !lista.contains(btn)) {
        return;
    }

    const id = Number(btn.dataset.id);
    const action = btn.dataset.action;
    const tarea = tareasActuales.find((x) => x.id === id);

    if (action === "delete") {
        await eliminar(id);
    } else if (tarea) {
        await actualizarEstado(tarea, !tarea.completada);
    }

    await cargar();
});

async function cargar() {
    const url = mostrandoPendientes ? `${API}/pendientes` : API;
    const res = await fetch(url, {
        headers: XML_ACCEPT_HEADERS
    });

    render(parseTareasXml(await res.text()));
}

function render(tareas) {
    lista.innerHTML = "";

    if (tareas.length === 0) {
        lista.innerHTML = "<li>No hay tareas para mostrar.</li>";
        return;
    }

    tareas.forEach((t) => {
        const li = document.createElement("li");
        li.className = "tarea";
        li.innerHTML = `
            <h3>${escapeHtml(t.titulo)}</h3>
            <p>${escapeHtml(t.descripcion)}</p>
            <p><span class="tag ${t.completada ? "done" : ""}">${t.completada ? "Completada" : "Pendiente"}</span></p>
            <p>Creada: ${escapeHtml(t.fechaCreacion || "-")}</p>
            <div class="row-buttons">
                <button data-id="${t.id}" data-action="toggle">${t.completada ? "Marcar pendiente" : "Marcar completada"}</button>
                <button data-id="${t.id}" data-action="delete">Eliminar</button>
            </div>
        `;
        lista.appendChild(li);
    });
}

async function eliminar(id) {
    await fetch(`${API}/${id}`, {
        method: "DELETE"
    });
}

async function actualizarEstado(tarea, nuevoEstado) {
    await fetch(`${API}/${tarea.id}`, {
        method: "PUT",
        headers: XML_HEADERS,
        body: crearXmlTarea({
            titulo: tarea.titulo,
            descripcion: tarea.descripcion,
            completada: nuevoEstado
        })
    });
}

function crearXmlTarea({ titulo, descripcion, completada }) {
    const completadaXml = completada === undefined || completada === null
        ? ""
        : `<completada>${completada}</completada>`;

    return `<?xml version="1.0" encoding="UTF-8"?>\n<tareaRequest><titulo>${escapeXml(titulo)}</titulo><descripcion>${escapeXml(descripcion)}</descripcion>${completadaXml}</tareaRequest>`;
}

function parseTareasXml(text) {
    const parser = new DOMParser();
    const doc = parser.parseFromString(text, "application/xml");

    tareasActuales = [...doc.getElementsByTagName("tarea")].map((n) => ({
        id: Number(nodeValue(n, "id") || 0),
        titulo: nodeValue(n, "titulo") || "",
        descripcion: nodeValue(n, "descripcion") || "",
        completada: (nodeValue(n, "completada") || "false") === "true",
        fechaCreacion: nodeValue(n, "fechaCreacion") || ""
    }));

    return tareasActuales;
}

function nodeValue(parent, tagName) {
    const node = parent.getElementsByTagName(tagName)[0];
    return node ? node.textContent : null;
}

function escapeXml(value) {
    return value
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&apos;");
}

function escapeHtml(value) {
    const div = document.createElement("div");
    div.textContent = value;
    return div.innerHTML;
}

cargar();
