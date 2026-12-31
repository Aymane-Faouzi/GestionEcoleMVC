<%@ page contentType="text/html;charset=UTF-8" %>
<%-- Page d'entrée : la Servlet décidera quel écran afficher. --%>
<% response.sendRedirect(request.getContextPath()+"/connexion"); %>
