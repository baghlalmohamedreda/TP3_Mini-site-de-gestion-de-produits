
package com.example.web;

import com.example.dao.StockInsuffisantException;
import com.example.dao.VenteDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() throws ServletException {
        venteDao = (VenteDao) getServletContext()
                .getAttribute("venteDao");

        if (venteDao == null) {
            throw new ServletException("VenteDao n'est pas initialisé.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();

        try {
            // Récupérer les données du formulaire
            long produitId = Long.parseLong(
                    req.getParameter("produitId")
            );

            int quantite = Integer.parseInt(
                    req.getParameter("quantite")
            );

            // Vérifier la quantité
            if (quantite <= 0) {
                session.setAttribute("flash",
                        "La quantité doit être supérieure à zéro.");
            } else {

                // Effectuer la vente
                venteDao.vendre(produitId, quantite);

                session.setAttribute("flash",
                        "Vente effectuée avec succès.");
            }

        } catch (StockInsuffisantException e) {

            session.setAttribute("flash", e.getMessage());

        } catch (NumberFormatException e) {

            session.setAttribute("flash",
                    "Identifiant ou quantité invalide.");

        } finally {

            // Retourner à la liste des produits
            resp.sendRedirect(
                    req.getContextPath() + "/produits"
            );
        }
    }
}
