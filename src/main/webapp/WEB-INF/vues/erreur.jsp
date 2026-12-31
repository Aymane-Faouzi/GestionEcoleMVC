<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ page import="mvc.Vue" %>
<%-- Ne pas afficher de détails techniques ou de traces SQL dans le navigateur. --%>
<%
Integer status=(Integer)request.getAttribute("jakarta.servlet.error.status_code");
String message=status!=null && status==403?"Tu n'as pas l'autorisation d'accéder à cette page."
    :status!=null && status==404?"Cette page n'existe pas."
    :status!=null && status==400?"La demande est invalide."
    :"Une erreur est survenue. Vérifie la console Tomcat.";
%>
<!DOCTYPE html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Erreur — EduGestion</title><link rel="stylesheet" href="<%=request.getContextPath()%>/assets/style.css"></head>
<body class="error-body"><main class="error-card"><span class="brand-mark">E</span>
<h1><%=Vue.h(status==null?"Erreur":status)%></h1><p><%=Vue.h(message)%></p>
<a class="btn primary" href="<%=request.getContextPath()%>/app/accueil">Retour à l'accueil</a></main></body></html>
