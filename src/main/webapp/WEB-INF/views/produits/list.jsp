
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Produits</title>
</head>
<body>

    <h1>Catalogue de produits</h1>

    <%-- Message flash --%>
    <c:if test="${not empty sessionScope.flash}">
        <p style="color:green">
            <c:out value="${sessionScope.flash}"/>
        </p>
        <c:remove var="flash" scope="session"/>
    </c:if>

    <%-- Recherche et tri --%>
    <form method="get" action="${ctx}/produits">
        <input type="text" name="q"
               placeholder="Rechercher par nom"
               value="<c:out value='${param.q}'/>">

        <select name="tri">
            <option value="nom" ${param.tri == 'nom' || empty param.tri ? 'selected' : ''}>
                Nom
            </option>
            <option value="prix" ${param.tri == 'prix' ? 'selected' : ''}>
                Prix croissant
            </option>
            <option value="prix_desc" ${param.tri == 'prix_desc' ? 'selected' : ''}>
                Prix décroissant
            </option>
            <option value="stock" ${param.tri == 'stock' ? 'selected' : ''}>
                Stock
            </option>
        </select>

        <button type="submit">Rechercher</button>
    </form>

    <p>
        <a href="${ctx}/produits?action=new">Ajouter un produit</a>
    </p>

    <c:if test="${empty produits}">
        <p>Aucun produit</p>
    </c:if>

    <c:if test="${not empty produits}">
        <table border="1" cellpadding="6" cellspacing="0">

            <tr>
                <th>Nom</th>
                <th>Description</th>
                <th>Prix</th>
                <th>Stock</th>
                <th>Actions</th>
                <th>Vendre</th>
            </tr>

            <c:forEach var="p" items="${produits}">
                <tr>

                    <td>
                        <c:out value="${p.nom}"/>
                    </td>

                    <td>
                        <c:out value="${p.description}"/>
                    </td>

                    <td>
                        <fmt:formatNumber value="${p.prix}"
                                          minFractionDigits="2"
                                          maxFractionDigits="2"/>
                    </td>

                    <td>
                        <c:choose>
                            <c:when test="${p.stock == 0}">
                                <span style="color:red">${p.stock}</span>
                            </c:when>
                            <c:otherwise>
                                ${p.stock}
                            </c:otherwise>
                        </c:choose>
                    </td>

                    <%-- Actions : modifier et supprimer --%>
                    <td>

                        <a href="${ctx}/produits?action=edit&amp;id=${p.id}">
                            Éditer
                        </a>

                        <form method="post"
                              action="${ctx}/produits"
                              style="display:inline"
                              onsubmit="return confirm('Supprimer ce produit ?');">

                            <input type="hidden" name="action" value="supprimer">
                            <input type="hidden" name="id" value="${p.id}">

                            <button type="submit">Supprimer</button>
                        </form>

                    </td>

                    <%-- Formulaire de vente --%>
                    <td>
                        <form method="post" action="${ctx}/ventes"
                              style="display:inline">

                            <input type="hidden" name="produitId" value="${p.id}">

                            <input type="number" name="quantite"
                                   value="1" min="1" style="width:60px">

                            <button type="submit">Vendre</button>
                        </form>
                    </td>

                </tr>
            </c:forEach>

        </table>
    </c:if>

    <p>
        <a href="${ctx}/dashboard">Retour au tableau de bord</a>
    </p>

</body>
</html>
