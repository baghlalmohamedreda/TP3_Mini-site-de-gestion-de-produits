
package com.example.web;

import com.example.dao.ContrainteException;
import com.example.dao.ProduitDao;
import com.example.model.Produit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao() {
        return (ProduitDao) getServletContext()
                .getAttribute("produitDao");
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();
        Object flash = session.getAttribute("flash");

        if (flash != null) {
            req.setAttribute("flash", flash);
            session.removeAttribute("flash");
        }

        req.setAttribute("produits",
                dao().rechercher(
                        req.getParameter("q"),
                        req.getParameter("tri")
                )
        );

        req.getRequestDispatcher(
                "/WEB-INF/views/produits/list.jsp"
        ).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        HttpSession session = req.getSession();

        try {

            // SUPPRESSION
            if ("supprimer".equals(action)) {

                long id = Long.parseLong(req.getParameter("id"));

                dao().supprimer(id);

                session.setAttribute("flash",
                        "Produit supprimé avec succès.");

            }

            // MODIFICATION
            else if ("modifier".equals(action)) {

                Produit p = lireProduit(req);

                p.setId(Long.parseLong(req.getParameter("id")));

                dao().modifier(p);

                session.setAttribute("flash",
                        "Produit modifié avec succès.");

            }

            // AJOUT
            else {

                dao().creer(lireProduit(req));

                session.setAttribute("flash",
                        "Produit ajouté avec succès.");
            }

        } catch (ContrainteException e) {

            session.setAttribute("flash", e.getMessage());

        } catch (NumberFormatException e) {

            session.setAttribute("flash",
                    "Valeur numérique invalide.");

        }

        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private Produit lireProduit(HttpServletRequest req) {

        Produit p = new Produit();

        p.setNom(req.getParameter("nom"));
        p.setDescription(req.getParameter("description"));
        p.setPrix(Double.parseDouble(req.getParameter("prix")));
        p.setStock(Integer.parseInt(req.getParameter("stock")));

        return p;
    }
}
