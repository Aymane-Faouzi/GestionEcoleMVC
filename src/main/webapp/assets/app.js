// JavaScript d'interface uniquement : les contrôles essentiels restent en Java.
var formulaires = document.querySelectorAll('form[data-confirm]');
for (var i = 0; i < formulaires.length; i++) {
    formulaires[i].addEventListener('submit', function(event) {
        if (!window.confirm(this.dataset.confirm)) {
            event.preventDefault();
        }
    });
}

// Filtrer les étudiants selon la classe du module sélectionné.
var moduleSelect = document.querySelector('#note-form #moduleId');
var studentSelect = document.querySelector('#note-form #etudiantId');
if (moduleSelect && studentSelect) {
    function filtrerEtudiants() {
        var moduleChoisi = moduleSelect.options[moduleSelect.selectedIndex];
        var classe = moduleChoisi ? moduleChoisi.dataset.classe : '';
        for (var j = 0; j < studentSelect.options.length; j++) {
            var option = studentSelect.options[j];
            var autorise = !option.value || !classe || option.dataset.classe === classe;
            option.hidden = !autorise;
            option.disabled = !autorise;
        }
        var etudiantChoisi = studentSelect.options[studentSelect.selectedIndex];
        if (etudiantChoisi && etudiantChoisi.disabled) {
            studentSelect.value = '';
        }
    }
    moduleSelect.addEventListener('change', filtrerEtudiants);
    filtrerEtudiants();
}