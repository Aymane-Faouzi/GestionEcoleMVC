<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="mvc.EcoleModel,mvc.Vue,entities.Etudiant,entities.Module,entities.Note" %>
<%
    EcoleModel modele = (EcoleModel) request.getAttribute("model");
    Etudiant etu = modele.profilEtudiant;
    boolean attestation = Boolean.TRUE.equals(request.getAttribute("attestation"));
    String titre = attestation ? "Attestation scolaire" : "Relevé de notes";
    String ctx = request.getContextPath();
    String nomComplet = etu.getPrenom() + " " + etu.getNom();
    String classe = etu.getClasse().getNom();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><%=Vue.h(titre)%> - EduGestion</title>
<link rel="stylesheet" href="<%=ctx%>/assets/documents-etudiant.css">
<script defer src="<%=ctx%>/assets/documents-etudiant.js"></script>
</head>
<body>
<main class="document-layout">
    <nav class="document-actions" aria-label="Actions du document">
        <a href="<%=ctx%>/app/accueil" class="action secondary">Retour à mon espace</a>
        <a href="<%=ctx%>/app/<%=attestation ? "releve" : "attestation"%>" class="action secondary"><%=attestation ? "Relevé de notes" : "Attestation scolaire"%></a>
        <button type="button" id="imprimer-document" class="action primary">Imprimer / Enregistrer en PDF</button>
    </nav>
    <article class="document-paper" aria-label="<%=Vue.h(titre)%>">
        <header class="document-header">
            <div class="document-logo" aria-hidden="true">E</div>
            <div><p class="document-brand">EduGestion</p><p>Gestion de la scolarité</p></div>
            <div class="document-year">Année scolaire courante<br><strong><%=Vue.h(request.getAttribute("annee"))%></strong></div>
        </header>
        <p class="document-kind">DOCUMENT SCOLAIRE</p>
        <h1><%=Vue.h(titre)%></h1>
        <dl class="document-identite">
            <div><dt>Nom et prénom</dt><dd><%=Vue.h(nomComplet)%></dd></div>
            <div><dt>Identifiant étudiant</dt><dd><%=etu.getId()%></dd></div>
            <div><dt>Classe</dt><dd><%=Vue.h(classe)%></dd></div>
            <div><dt>Édité le</dt><dd><%=Vue.h(request.getAttribute("dateEdition"))%></dd></div>
        </dl>
        <% if (attestation) { %>
        <section class="attestation-texte">
            <p>Selon le dossier de scolarité enregistré dans EduGestion,</p>
            <p><strong><%=Vue.h(nomComplet)%></strong>, identifié(e) sous le numéro <strong><%=etu.getId()%></strong>, est inscrit(e) dans la classe <strong><%=Vue.h(classe)%></strong> à la date d'édition ci-dessus.</p>
            <p>Ce document peut être présenté au service de scolarité pour validation.</p>
        </section>
        <div class="validation">
            <p>Validation de l'administration</p>
            <p class="validation-place">Signature et cachet à compléter par l'établissement</p>
        </div>
        <% } else { %>
        <section aria-label="Résultats des modules">
            <h2>Résultats enregistrés</h2>
            <table class="document-table">
                <thead><tr><th scope="col">Module</th><th scope="col">Coefficient</th><th scope="col">Note / 20</th></tr></thead>
                <tbody>
                <% if (modele.modules.isEmpty()) { %>
                    <tr><td colspan="3">Aucun module attribué pour le moment.</td></tr>
                <% } %>
                <% for (Module module : modele.modules) {
                    Note note = null;
                    for (Note n : modele.notes) {
                        if (n.getModule().getId() == module.getId()) {
                            note = n;
                            break;
                        }
                    }
                %>
                    <tr>
                        <td><%=Vue.h(module.getNom())%></td>
                        <td><%=Vue.nombre(module.getCoefficient())%></td>
                        <td><%=note == null ? "Non noté" : Vue.nombre(note.getValeur())%></td>
                    </tr>
                <% } %>
                </tbody>
                <tfoot><tr><th colspan="2">Moyenne pondérée</th><td><%=modele.moyenne == null ? "Non calculée" : Vue.nombre(modele.moyenne) + " / 20"%></td></tr></tfoot>
            </table>
            <p class="document-note">La moyenne est calculée uniquement à partir des modules disposant d'une note, en tenant compte de leur coefficient.</p>
        </section>
        <% } %>
        <footer class="document-footer">
            <p>Document issu de l'application pédagogique EduGestion. À faire valider par l'établissement pour tout usage officiel.</p>
        </footer>
    </article>
</main>
</body>
</html>

