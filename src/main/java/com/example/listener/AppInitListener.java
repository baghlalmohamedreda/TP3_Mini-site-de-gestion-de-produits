
package com.example.listener;

import com.example.dao.ProduitDaoJdbc;
import com.example.dao.VenteDaoJdbc;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        // Initialiser le DAO des produits
        sce.getServletContext().setAttribute(
                "produitDao",
                new ProduitDaoJdbc()
        );

        // Initialiser le DAO des ventes
        sce.getServletContext().setAttribute(
                "venteDao",
                new VenteDaoJdbc()
        );
    }
}
