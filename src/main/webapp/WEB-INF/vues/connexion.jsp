<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="mvc.Vue" %>
<%-- La JSP affiche seulement le formulaire. La ConnexionServlet vérifie les identifiants. --%>
<% String ctx=request.getContextPath(); %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Connexion — EduGestion</title>
<link rel="stylesheet" href="<%=ctx%>/assets/style.css">
</head>
<body class="login-body">
<main class="login-shell">
    <section class="login-intro">
        <div class="brand"><span class="brand-mark">E</span><span>EduGestion</span></div>
        <div class="intro-content">
            <p class="eyebrow">Plateforme scolaire</p>
            <h1>Toute la vie de l'école, au même endroit.</h1>
            <p>Gérez les classes, les étudiants, les enseignements et les résultats dans un espace dédié.</p>
            <div class="login-roles">
                <div><strong>Administration</strong><span>Organisation de l'école</span></div>
                <div><strong>Enseignants</strong><span>Suivi des modules et notes</span></div>
                <div><strong>Étudiants</strong><span>Consultation des résultats</span></div>
            </div>
        </div>
        <div class="intro-footer">Gestion d'école · Java EE / MVC</div>
    </section>
    <section class="login-form-wrap">
        <div class="login-card">
            <div class="brand mobile-brand"><span class="brand-mark">E</span><span>EduGestion</span></div>
            <p class="eyebrow">Bienvenue</p>
            <h2>Se connecter</h2>
            <p class="muted">Accède à ton espace avec les identifiants de l'école.</p>
            <% if(request.getAttribute("erreur")!=null) { %>
                <div class="alert erreur" role="alert"><%=Vue.h(request.getAttribute("erreur"))%></div>
            <% } %>
            <form method="post" action="<%=ctx%>/connexion" class="login-form">
                <%-- Le jeton de sécurité accompagne le formulaire POST. --%>
                <input type="hidden" name="csrf" value="<%=Vue.h(request.getAttribute("csrf"))%>">
                <label for="email">Adresse email</label>
                <input id="email" name="email" type="email" placeholder="nom@ecole.test" autocomplete="username" required maxlength="190" value="<%=Vue.h(request.getAttribute("email"))%>">
                <label for="motDePasse">Mot de passe</label>
                <input id="motDePasse" name="motDePasse" type="password" placeholder="Saisis ton mot de passe" autocomplete="current-password" required maxlength="200">
                <button type="submit" class="btn primary login-submit">Se connecter <span aria-hidden="true">→</span></button>
            </form>
            <p class="login-help">Le tableau de bord dépend de ton rôle. En cas de problème, contacte l'administration.</p>
        </div>
    </section>
</main>
</body>
</html>
