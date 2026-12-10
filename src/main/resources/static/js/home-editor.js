(function () {
    const barra = document.querySelector('.mp-editor-bar');
    const modal = document.getElementById('mpAgregarPlantaModal');
    const gridModal = document.getElementById('mpAgregarPlantaGrid');
    const infoModal = document.getElementById('mpAgregarPlantaInfo');
    const vacioModal = document.getElementById('mpAgregarPlantaVacio');
    const confirmar = document.getElementById('mpConfirmarPlantas');
    if (!barra || !modal) return;

    let instantanea = '';
    let destinoModal = null;
    let plantaElegida = null;
    let arrastrando = null;
    let archivoFondoPendiente = false;

    function camposSeleccion(destino) {
        return Array.from(document.querySelectorAll('input.mp-editor-seleccion'))
                .filter(function (campo) { return campo.name === destino; });
    }

    function valoresSeleccion(destino) {
        const campo = camposSeleccion(destino)[0];
        if (!campo) return [];
        return campo.value.split(',').map(function (valor) { return valor.trim(); }).filter(Boolean);
    }

    function escribirSeleccion(destino, valores) {
        camposSeleccion(destino).forEach(function (campo) { campo.value = valores.join(','); });
    }

    function estadoActual() {
        const campos = Array.from(document.querySelectorAll('.mp-editor-field')).map(function (campo) {
            if (campo.isContentEditable) return [campo.dataset.campo || campo.name, campo.textContent.trim(), ''];
            if (campo.type === 'file') {
                const archivo = archivoFondoPendiente && campo.files.length ? campo.files[0] : null;
                return [campo.name || campo.id, archivo ? archivo.name + ':' + archivo.size + ':' + archivo.lastModified : '', ''];
            }
            if (campo.type === 'checkbox' || campo.type === 'radio') {
                return [campo.name, campo.checked ? '1' : '0', campo.disabled ? 'd' : ''];
            }
            return [campo.name, campo.value, campo.disabled ? 'd' : ''];
        });
        const selecciones = Array.from(document.querySelectorAll('input.mp-editor-seleccion'))
                .map(function (campo) { return [campo.name, campo.value]; });
        const categorias = Array.from(document.querySelectorAll('.mp-editor-cat')).map(function (panel) {
            const oculto = panel.querySelector('.mp-eliminar-cat');
            return [oculto ? oculto.value : '', oculto ? oculto.disabled : false, panel.style.display];
        });
        const ordenes = Array.from(document.querySelectorAll('.mp-editor-cards')).map(function (grilla) {
            return [grilla.dataset.destino,
                Array.from(grilla.querySelectorAll('.mp-editor-card'))
                        .map(function (tarjeta) { return tarjeta.dataset.plantaId; }).join(',')];
        });
        return JSON.stringify({ campos: campos, selecciones: selecciones, categorias: categorias, ordenes: ordenes });
    }

    function sincronizarBarra() {
        const visible = estadoActual() !== instantanea;
        barra.classList.toggle('is-visible', visible);
        document.body.classList.toggle('mp-editor-activo', visible);
    }

    function aplicarOrden(destino, grillaOrigen, ids) {
        escribirSeleccion(destino, ids);
        document.querySelectorAll('.mp-editor-cards').forEach(function (grilla) {
            if (grilla.dataset.destino !== destino) return;
            const agregar = grilla.querySelector('.mp-rebaja-add-card');
            const columna = agregar ? agregar.parentElement : null;
            if (!columna) return;
            ids.forEach(function (id) {
                const tarjeta = grilla.querySelector('.mp-editor-card[data-planta-id="' + id + '"]');
                if (tarjeta) grilla.insertBefore(tarjeta, columna);
            });
        });
        sincronizarBarra();
    }

    function moverTarjeta(boton) {
        const tarjeta = boton.closest('.mp-editor-card');
        const grilla = tarjeta ? tarjeta.closest('.mp-editor-cards') : null;
        if (!grilla) return;
        const tarjetas = Array.from(grilla.querySelectorAll('.mp-editor-card'));
        const indice = tarjetas.indexOf(tarjeta);
        const otro = indice + (boton.dataset.mover === 'antes' ? -1 : 1);
        if (otro < 0 || otro >= tarjetas.length) return;
        if (boton.dataset.mover === 'antes') grilla.insertBefore(tarjeta, tarjetas[otro]);
        else grilla.insertBefore(tarjetas[otro], tarjeta);
        aplicarOrden(grilla.dataset.destino, grilla,
                Array.from(grilla.querySelectorAll('.mp-editor-card')).map(function (item) { return item.dataset.plantaId; }));
    }

    modal.addEventListener('show.bs.modal', function (evento) {
        const disparador = evento.relatedTarget;
        if (!disparador) return;
        destinoModal = disparador.dataset.destino;
        plantaElegida = null;
        confirmar.disabled = true;
        infoModal.textContent = 'Elegí una planta para "' + (disparador.dataset.nombre || '') + '".';
        gridModal.innerHTML = '';
        const actuales = valoresSeleccion(destinoModal);
        const disponibles = Array.from(document.querySelectorAll('#mpEditorProductos .mp-select-card'))
                .filter(function (carta) {
                    const check = carta.querySelector('input[name="productos"]');
                    return check && !actuales.includes(check.value);
                });
        disponibles.forEach(function (carta) {
            const check = carta.querySelector('input[name="productos"]');
            const boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'mp-select-card mp-modal-product';
            boton.dataset.plantaId = check.value;
            const fotoOriginal = carta.querySelector('img');
            const foto = document.createElement('img');
            foto.src = fotoOriginal.currentSrc || fotoOriginal.src;
            foto.alt = '';
            const nombre = document.createElement('strong');
            nombre.className = 'mp-select-name';
            nombre.textContent = carta.querySelector('.mp-select-name').textContent;
            const precio = document.createElement('span');
            precio.className = 'text-muted small mp-select-price';
            precio.textContent = carta.querySelector('.mp-select-price').textContent;
            boton.append(foto, nombre, precio);
            boton.addEventListener('click', function () {
                gridModal.querySelectorAll('.mp-modal-product').forEach(function (otro) {
                    otro.classList.remove('is-active');
                });
                boton.classList.add('is-active');
                plantaElegida = check.value;
                confirmar.disabled = false;
            });
            gridModal.appendChild(boton);
        });
        vacioModal.hidden = disponibles.length > 0;
    });

    confirmar.addEventListener('click', function () {
        if (!plantaElegida || !destinoModal) return;
        const valores = valoresSeleccion(destinoModal);
        if (!valores.includes(plantaElegida)) valores.push(plantaElegida);
        escribirSeleccion(destinoModal, valores);
        const plantilla = document.getElementById('mpPlantTemplate_' + plantaElegida);
        document.querySelectorAll('.mp-editor-cards').forEach(function (grilla) {
            if (grilla.dataset.destino !== destinoModal) return;
            const agregar = grilla.querySelector('.mp-rebaja-add-card');
            const columna = agregar ? agregar.parentElement : null;
            if (!columna || grilla.querySelector('.mp-editor-card[data-planta-id="' + plantaElegida + '"]')) return;
            const clon = plantilla && plantilla.firstElementChild ? plantilla.firstElementChild.cloneNode(true) : null;
            if (clon) grilla.insertBefore(clon, columna);
        });
        sincronizarBarra();
        if (window.bootstrap && bootstrap.Modal) {
            const instancia = bootstrap.Modal.getInstance(modal);
            if (instancia) instancia.hide();
        }
    });

    document.addEventListener('input', sincronizarBarra);
    document.addEventListener('change', sincronizarBarra);

    document.addEventListener('click', function (evento) {
        const mover = evento.target.closest('.mp-editor-mover');
        if (mover) {
            moverTarjeta(mover);
            return;
        }
        const quitar = evento.target.closest('.mp-editor-quitar');
        if (quitar) {
            const tarjeta = quitar.closest('.mp-editor-card');
            const grilla = quitar.closest('.mp-editor-cards');
            if (!tarjeta || !grilla) return;
            const id = tarjeta.dataset.plantaId;
            const destino = grilla.dataset.destino;
            escribirSeleccion(destino, valoresSeleccion(destino).filter(function (valor) { return valor !== id; }));
            document.querySelectorAll('.mp-editor-cards').forEach(function (otra) {
                if (otra.dataset.destino !== destino) return;
                const duplicada = otra.querySelector('.mp-editor-card[data-planta-id="' + id + '"]');
                if (duplicada) duplicada.remove();
            });
            sincronizarBarra();
            return;
        }
        const eliminar = evento.target.closest('.mp-eliminar-cat-btn');
        if (eliminar) {
            const id = eliminar.dataset.categoria;
            const oculto = document.querySelector('input.mp-eliminar-cat[value="' + id + '"]');
            if (oculto) oculto.disabled = false;
            const panel = eliminar.closest('.mp-editor-cat');
            if (panel) panel.style.display = 'none';
            document.querySelectorAll('input[name="categoriaId"]').forEach(function (campo) {
                if (campo.value !== id) return;
                const seccion = campo.closest('.mp-section');
                if (seccion) seccion.style.display = 'none';
            });
            sincronizarBarra();
        }
    });

    document.addEventListener('dragstart', function (evento) {
        const tarjeta = evento.target.closest('.mp-editor-card');
        if (!tarjeta) return;
        arrastrando = tarjeta;
        evento.dataTransfer.effectAllowed = 'move';
    });

    document.addEventListener('dragover', function (evento) {
        if (!arrastrando) return;
        const grilla = evento.target.closest('.mp-editor-cards');
        if (grilla && grilla.contains(arrastrando)) evento.preventDefault();
    });

    document.addEventListener('drop', function (evento) {
        if (!arrastrando) return;
        const grilla = evento.target.closest('.mp-editor-cards');
        if (!grilla || !grilla.contains(arrastrando)) return;
        evento.preventDefault();
        const destinoTarjeta = evento.target.closest('.mp-editor-card');
        const agregar = grilla.querySelector('.mp-rebaja-add-card');
        if (destinoTarjeta && destinoTarjeta !== arrastrando) {
            grilla.insertBefore(arrastrando, destinoTarjeta);
        } else if (agregar) {
            grilla.insertBefore(arrastrando, agregar.parentElement);
        }
        aplicarOrden(grilla.dataset.destino, grilla,
                Array.from(grilla.querySelectorAll('.mp-editor-card')).map(function (item) { return item.dataset.plantaId; }));
        arrastrando = null;
    });

    document.getElementById('mpCancelarEdicion').addEventListener('click', function () {
        window.location.reload();
    });

    const entradaFondo = document.getElementById('archivoFondo');
    if (entradaFondo) {
        entradaFondo.addEventListener('change', function () {
            archivoFondoPendiente = entradaFondo.files.length > 0;
            sincronizarBarra();
        });
    }

    document.querySelectorAll('[data-font-size-btn]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            const envoltorio = boton.closest('.mp-font-edit-wrap');
            if (!envoltorio) return;
            const texto = envoltorio.querySelector('.mp-editor-campo');
            const oculto = envoltorio.querySelector('input[name$="_FONT_SIZE"]');
            if (!texto || !oculto) return;
            const entrada = window.prompt('Tamaño de la letra en píxeles', oculto.value);
            if (entrada === null) return;
            const px = Number(entrada);
            if (!Number.isFinite(px) || px < 10 || px > 96) {
                alert('Ingresá un tamaño entre 10 y 96 px.');
                return;
            }
            const valor = String(Math.round(px));
            texto.style.fontSize = valor + 'px';
            oculto.value = valor;
            boton.querySelector('span').textContent = valor;
            sincronizarBarra();
        });
    });

    document.getElementById('mpGuardarInicio').addEventListener('click', function () {
        const archivo = document.getElementById('archivoFondo');
        const conArchivo = archivo && archivo.files.length > 0;
        const datos = conArchivo ? new FormData() : new URLSearchParams();
        document.querySelectorAll('.mp-editor-field').forEach(function (campo) {
            if (campo.disabled) return;
            if (campo.isContentEditable) datos.append(campo.dataset.campo, campo.textContent.trim());
            else if (campo.type === 'checkbox' || campo.type === 'radio') {
                if (campo.checked) datos.append(campo.name, campo.value);
            } else if (campo.type !== 'file') {
                datos.append(campo.name, campo.value);
            }
        });
        if (conArchivo) datos.append('archivoFondo', archivo.files[0]);
        const opciones = { method: 'POST', body: datos };
        if (!conArchivo) opciones.headers = { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' };
        fetch('/editar/inicio/guardar', opciones)
                .then(function (respuesta) {
                    if (!respuesta.ok) throw new Error('Error al guardar');
                    archivoFondoPendiente = false;
                    instantanea = estadoActual();
                    sincronizarBarra();
                })
                .catch(function () { alert('No se pudieron guardar los cambios.'); });
    });

    instantanea = estadoActual();
    sincronizarBarra();
})();
