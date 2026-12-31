// Le script externe respecte la politique CSP de l'application.
var boutonImprimer = document.getElementById("imprimer-document");
if (boutonImprimer) {
    boutonImprimer.addEventListener("click", function () {
        window.print();
    });
}
