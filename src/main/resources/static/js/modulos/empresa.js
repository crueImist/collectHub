document.addEventListener('DOMContentLoaded', function () {
    const primario = document.getElementById('colorPrimario');
    const secundario = document.getElementById('colorSecundario');
    const nombre = document.getElementById('nombre');
    const top = document.getElementById('previewTop');
    const boton = document.getElementById('previewBoton');
    const badge = document.getElementById('previewBadge');
    const textoNombre = document.getElementById('previewNombre');
    if (!primario || !secundario || !top) {
        return; 
    }

    function pintar() {
        top.style.background = 'linear-gradient(120deg, ' + primario.value + ', ' + secundario.value + ')';
        boton.style.background = primario.value;
        boton.style.borderColor = primario.value;
        badge.style.background = secundario.value;
        badge.style.color = '#fff';
        if (nombre && textoNombre) {
            textoNombre.textContent = nombre.value || '';
        }
    }

    primario.addEventListener('input', pintar);
    secundario.addEventListener('input', pintar);
    if (nombre) {
        nombre.addEventListener('input', pintar);
    }
    pintar();
});