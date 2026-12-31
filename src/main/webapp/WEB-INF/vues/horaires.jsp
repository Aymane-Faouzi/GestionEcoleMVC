<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="mvc.HorairesModel,mvc.Vue,securite.CompteConnecte,entities.Enseignant,entities.Module,entities.Horaire" %>
<%
    HorairesModel planning=(HorairesModel)request.getAttribute("planning");
    CompteConnecte compte=(CompteConnecte)request.getAttribute("compte");
    String ctx=request.getContextPath(), csrf=Vue.h(request.getAttribute("csrf"));
    boolean admin=compte.admin();
    Enseignant ens=planning.enseignant();
    String nom=admin?"Administration":ens.getPrenom()+" "+ens.getNom();
    String role=admin?"Administrateur":"Enseignant";
    int ensId=ens==null?0:ens.getId();
    String route=ctx+"/app/horaires";
    String retour=route+"?enseignantId="+ensId;
    Horaire edition=planning.edition();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Emploi du temps - EduGestion</title>
<link rel="stylesheet" href="<%=ctx%>/assets/style.css"><link rel="stylesheet" href="<%=ctx%>/assets/horaires.css">
<script src="<%=ctx%>/assets/app.js" defer></script>
</head>
<body>
<div class="app-shell">
<aside class="sidebar">
    <a class="brand" href="<%=ctx%>/app/accueil"><span class="brand-mark">E</span><span>EduGestion</span></a>
    <div class="workspace-label"><span class="role-dot"></span> Espace <%=Vue.h(role.toLowerCase(java.util.Locale.ROOT))%></div>
    <nav class="nav" aria-label="Navigation principale">
        <a href="<%=ctx%>/app/accueil">Tableau de bord</a>
        <% if(admin) { %><a href="<%=ctx%>/app/classes">Classes</a><% } %>
        <a href="<%=ctx%>/app/etudiants">Étudiants</a>
        <% if(admin) { %><a href="<%=ctx%>/app/enseignants">Enseignants</a><% } %>
        <a href="<%=ctx%>/app/modules">Modules</a>
        <a href="<%=ctx%>/app/notes">Notes</a>
        <a class="active" href="<%=route%>" aria-current="page">Emploi du temps</a>
        <a href="<%=ctx%>/app/compte">Mon compte</a>
    </nav>
    <div class="sidebar-footer">
        <div class="sidebar-user"><span class="avatar"><%=Vue.h(nom.substring(0,1).toUpperCase(java.util.Locale.ROOT))%></span>
            <div><strong><%=Vue.h(nom)%></strong><span><%=Vue.h(role)%></span></div></div>
        <form action="<%=ctx%>/app/deconnexion" method="post">
            <input type="hidden" name="csrf" value="<%=csrf%>"><button class="logout" type="submit">Déconnexion <span>↗</span></button>
        </form>
    </div>
</aside>
<main class="main">
    <header class="topbar"><div><span class="breadcrumb">EduGestion / Emploi du temps</span>
        <h1><%=admin?"Planning des enseignants":"Mon emploi du temps"%></h1></div>
        <a class="top-account" href="<%=ctx%>/app/compte"><span class="avatar avatar-light"><%=Vue.h(nom.substring(0,1).toUpperCase(java.util.Locale.ROOT))%></span><span><strong><%=Vue.h(nom)%></strong><small><%=role%></small></span></a>
    </header>
    <% if(request.getAttribute("flash")!=null) { %>
    <div class="alert <%=Vue.h(request.getAttribute("flashType"))%>" role="status"><%=Vue.h(request.getAttribute("flash"))%></div>
    <% } %>
    <section class="welcome">
        <div><p class="eyebrow">Organisation de la semaine</p><h2><%=ens==null?"Aucun enseignant":Vue.h(ens.getPrenom()+" "+ens.getNom())%></h2>
        <p>Les créneaux de cours se répètent chaque semaine, du lundi au samedi. La durée totale ne peut pas dépasser la limite fixée.</p></div>
    </section>
    <% if(admin && !planning.enseignants().isEmpty()) { %>
    <section class="panel">
        <form method="get" action="<%=route%>" class="planning-filter">
            <div class="field"><label for="enseignantId">Choisir un enseignant</label>
                <select id="enseignantId" name="enseignantId">
                    <% for(Enseignant e:planning.enseignants()) { %>
                    <option value="<%=e.getId()%>"<%=Vue.selected(e.getId(),ensId)%>><%=Vue.h(e.getPrenom()+" "+e.getNom())%></option>
                    <% } %>
                </select>
            </div>
            <button class="btn primary" type="submit">Afficher le planning</button>
        </form>
    </section>
    <% } %>
    <% if(ens==null) { %>
    <section class="panel"><p class="empty">Ajoute un enseignant pour pouvoir créer son planning.</p></section>
    <% } else { %>
    <div class="stats planning-stats">
        <div class="stat"><span>Limite hebdomadaire</span><strong><%=HorairesModel.duree(planning.limite())%></strong><small>20 h par défaut, modifiable par l'administration</small></div>
        <div class="stat"><span>Heures planifiées</span><strong><%=HorairesModel.duree(planning.planifie())%></strong><small>Somme des créneaux de la semaine</small></div>
        <div class="stat"><span>Heures restantes</span><strong><%=HorairesModel.duree(planning.restant())%></strong><small>Disponibles avant la limite</small></div>
    </div>
    <% if(admin) { %>
    <section class="panel">
        <div class="section-heading"><div><h2>Limite personnalisée</h2><p>Modifie le maximum d'heures de cet enseignant. Une baisse sous les heures déjà planifiées est refusée.</p></div></div>
        <form class="planning-filter" method="post" action="<%=route%>">
            <input type="hidden" name="csrf" value="<%=csrf%>">
            <input type="hidden" name="action" value="limite">
            <input type="hidden" name="enseignantId" value="<%=ensId%>">
            <div class="field"><label for="limite">Heures maximales / semaine</label>
                <input type="number" id="limite" name="limite" value="<%=Vue.h(planning.limiteSaisie())%>" step="0.25" min="0" max="60" required></div>
            <button class="btn primary" type="submit">Enregistrer la limite</button>
        </form>
    </section>
    <% } %>
    <div class="management <%=admin?"with-form":""%>">
    <section class="panel list-panel">
        <div class="section-heading"><div><h2>Créneaux hebdomadaires</h2><p>Triés par jour et heure</p></div><span class="count"><%=planning.horaires().size()%> cours</span></div>
        <% if(planning.horaires().isEmpty()) { %><p class="empty">Aucun cours planifié pour cet enseignant.</p><% } else { %>
        <div class="table-scroll"><table>
        <thead><tr><th>Jour</th><th>Horaire</th><th>Module</th><th>Classe</th><th>Durée</th><% if(admin) { %><th>Actions</th><% } %></tr></thead>
        <tbody>
        <% for(Horaire h:planning.horaires()) { %>
        <tr>
            <td><span class="pill"><%=HorairesModel.jour(h.getJour())%></span></td>
            <td><strong><%=HorairesModel.heure(h.getDebut())%> – <%=HorairesModel.heure(h.getFin())%></strong></td>
            <td><%=Vue.h(h.getModule().getNom())%></td><td><%=Vue.h(h.getModule().getClasse().getNom())%></td>
            <td><%=HorairesModel.duree(h.getDuree())%></td>
            <% if(admin) { %><td><div class="actions">
                <a class="btn subtle small" href="<%=retour%>&amp;edit=<%=h.getId()%>#formulaire">Modifier</a>
                <form method="post" action="<%=route%>" data-confirm="Supprimer ce créneau du planning ?">
                    <input type="hidden" name="csrf" value="<%=csrf%>"><input type="hidden" name="action" value="supprimer">
                    <input type="hidden" name="enseignantId" value="<%=ensId%>"><input type="hidden" name="id" value="<%=h.getId()%>">
                    <button class="btn danger small" type="submit">Supprimer</button>
                </form>
            </div></td><% } %>
        </tr>
        <% } %>
        </tbody></table></div><% } %>
    </section>
    <% if(admin) { %>
    <aside class="panel form-panel" id="formulaire">
        <div class="section-heading"><div><h2><%=edition==null?"Ajouter":"Modifier"%> un cours</h2><p>Les conflits et dépassements sont vérifiés automatiquement.</p></div></div>
        <% if(planning.modules().isEmpty()) { %>
        <p class="empty">Aucun module attribué à cet enseignant. <a class="link" href="<%=ctx%>/app/modules">Gérer les modules</a>.</p>
        <% } else { %>
        <form method="post" action="<%=route%>" class="entity-form">
            <input type="hidden" name="csrf" value="<%=csrf%>"><input type="hidden" name="action" value="enregistrer">
            <input type="hidden" name="enseignantId" value="<%=ensId%>">
            <input type="hidden" name="id" value="<%=edition==null?0:edition.getId()%>">
            <div class="field"><label for="moduleId">Module / classe</label><select id="moduleId" name="moduleId" required>
                <option value="">Sélectionner</option>
                <% for(Module m:planning.modules()) { %>
                <option value="<%=m.getId()%>"<%=Vue.selected(m.getId(),edition==null?0:edition.getModule().getId())%>><%=Vue.h(m.getNom()+" — "+m.getClasse().getNom())%></option>
                <% } %>
            </select></div>
            <div class="field"><label for="jour">Jour</label><select id="jour" name="jour" required>
                <% for(int j=1;j<=6;j++) { %><option value="<%=j%>"<%=Vue.selected(j,edition==null?1:edition.getJour())%>><%=HorairesModel.jour(j)%></option><% } %>
            </select></div>
            <div class="field"><label for="debut">Début du cours</label><input type="time" id="debut" name="debut" value="<%=edition==null?"08:00":HorairesModel.heure(edition.getDebut())%>" required></div>
            <div class="field"><label for="fin">Fin du cours</label><input type="time" id="fin" name="fin" value="<%=edition==null?"10:00":HorairesModel.heure(edition.getFin())%>" required></div>
            <div class="form-actions"><button class="btn primary" type="submit"><%=edition==null?"Ajouter le créneau":"Enregistrer"%></button>
                <% if(edition!=null) { %><a class="btn secondary" href="<%=retour%>">Annuler</a><% } %></div>
        </form>
        <% } %>
    </aside>
    <% } %>
    </div>
    <% } %>
    <footer class="footer">EduGestion <span>Projet Java EE – Gestion d'école</span></footer>
</main></div></body></html>
