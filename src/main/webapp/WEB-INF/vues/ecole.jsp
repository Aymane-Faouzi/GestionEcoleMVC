<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="mvc.EcoleModel,mvc.Vue,securite.CompteConnecte,entities.Classe,entities.Etudiant,entities.Enseignant,entities.Module,entities.Note" %>
<%--
   Vue principale MVC.
   Le Model est construit dans EcoleServlet avec les données du métier.
   Aucune requête Hibernate ou SQL ne se trouve dans cette JSP.
--%>
<%
    EcoleModel model=(EcoleModel)request.getAttribute("model");
    CompteConnecte compte=(CompteConnecte)request.getAttribute("compte");
    String csrf=Vue.h(request.getAttribute("csrf"));
    String ctx=request.getContextPath();
    boolean admin=compte.admin(), enseignant=compte.enseignant(), etudiant=compte.etudiant();
    String role=admin?"Administrateur":enseignant?"Enseignant":"Étudiant";
    String nom=admin?"Administration":enseignant?model.profilEnseignant.getPrenom()+" "+model.profilEnseignant.getNom()
            :model.profilEtudiant.getPrenom()+" "+model.profilEtudiant.getNom();
    String pageCourante=model.page;
    boolean peutEditer=admin || (enseignant && pageCourante.equals("notes"));
%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title><%=Vue.h(model.titre)%> — EduGestion</title>
<link rel="stylesheet" href="<%=ctx%>/assets/style.css">
<script src="<%=ctx%>/assets/app.js" defer></script>
</head>
<body>
<div class="app-shell">
    <aside class="sidebar">
        <a class="brand" href="<%=ctx%>/app/accueil"><span class="brand-mark">E</span><span>EduGestion</span></a>
        <div class="workspace-label"><span class="role-dot"></span> Espace <%=Vue.h(role.toLowerCase(java.util.Locale.ROOT))%></div>
        <nav aria-label="Navigation principale" class="nav">
            <a class="<%=pageCourante.equals("accueil")?"active":""%>" href="<%=ctx%>/app/accueil">Tableau de bord</a>
            <%-- Le menu s'adapte au rôle ; le filtre et le métier vérifient aussi les droits côté serveur. --%>
            <% if(admin) { %>
                <a class="<%=pageCourante.equals("classes")?"active":""%>" href="<%=ctx%>/app/classes">Classes</a>
            <% } %>
            <% if(admin || enseignant) { %>
                <a class="<%=pageCourante.equals("etudiants")?"active":""%>" href="<%=ctx%>/app/etudiants">Étudiants</a>
            <% } %>
            <% if(admin) { %>
                <a class="<%=pageCourante.equals("enseignants")?"active":""%>" href="<%=ctx%>/app/enseignants">Enseignants</a>
            <% } %>
            <a class="<%=pageCourante.equals("modules")?"active":""%>" href="<%=ctx%>/app/modules">Modules</a>
            <a class="<%=pageCourante.equals("notes")?"active":""%>" href="<%=ctx%>/app/notes">Notes</a>
            <% if(etudiant) { %>
                <a href="<%=ctx%>/app/releve">Relev&#233; de notes</a>
                <a href="<%=ctx%>/app/attestation">Attestation scolaire</a>
            <% } %>
            <% if(admin || enseignant) { %>
                <a href="<%=ctx%>/app/horaires"><%=admin?"Emplois du temps":"Mon emploi du temps"%></a>
            <% } %>
            <a class="<%=pageCourante.equals("compte")?"active":""%>" href="<%=ctx%>/app/compte">Mon compte</a>
        </nav>
        <div class="sidebar-footer">
            <div class="sidebar-user"><span class="avatar"><%=Vue.h(nom.substring(0,1).toUpperCase(java.util.Locale.ROOT))%></span>
                <div><strong><%=Vue.h(nom)%></strong><span><%=Vue.h(role)%></span></div></div>
            <%-- La déconnexion est un POST protégé par le jeton CSRF. --%>
            <form action="<%=ctx%>/app/deconnexion" method="post">
                <input type="hidden" name="csrf" value="<%=csrf%>"><button class="logout" type="submit">Déconnexion <span>↗</span></button>
            </form>
        </div>
    </aside>
    <main class="main">
        <header class="topbar"><div><span class="breadcrumb">EduGestion / <%=Vue.h(model.titre)%></span><h1><%=Vue.h(model.titre)%></h1></div>
            <a class="top-account" href="<%=ctx%>/app/compte"><span class="avatar avatar-light"><%=Vue.h(nom.substring(0,1).toUpperCase(java.util.Locale.ROOT))%></span>
            <span><strong><%=Vue.h(nom)%></strong><small><%=Vue.h(role)%></small></span></a>
        </header>
        <% if(request.getAttribute("flash")!=null) { %>
            <div class="alert <%=Vue.h(request.getAttribute("flashType"))%>" role="status"><%=Vue.h(request.getAttribute("flash"))%></div>
        <% } %>
        <% if(pageCourante.equals("accueil")) { %>
            <%@ include file="accueil.jspf" %>
        <% } else if(pageCourante.equals("compte")) { %>
            <%@ include file="compte.jspf" %>
        <% } else { %>
            <%@ include file="gestion.jspf" %>
        <% } %>
        <footer class="footer">EduGestion <span>Projet Java EE · Gestion d'école</span></footer>
    </main>
</div>
</body>
</html>
