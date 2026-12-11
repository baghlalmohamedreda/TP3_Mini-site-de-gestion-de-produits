
package com.example.dao;

import com.example.FabriqueConnexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        String sqlStock =
                "UPDATE produit " +
                        "SET stock = stock - ? " +
                        "WHERE id = ? AND stock >= ?";

        String sqlVente =
                "INSERT INTO vente (produit_id, quantite, prix_unitaire) " +
                        "SELECT id, ?, prix FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.getConnexion()) {

            // Début de la transaction
            cn.setAutoCommit(false);

            try {

                // 1. Diminuer le stock si la quantité est disponible
                try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {

                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    int lignes = ps.executeUpdate();

                    if (lignes == 0) {
                        throw new StockInsuffisantException(
                                "Produit introuvable ou stock insuffisant."
                        );
                    }
                }

                // 2. Enregistrer la vente avec le prix actuel
                try (PreparedStatement ps = cn.prepareStatement(sqlVente)) {

                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);

                    int lignes = ps.executeUpdate();

                    if (lignes == 0) {
                        throw new SQLException("Impossible d'enregistrer la vente.");
                    }
                }

                // Les deux opérations ont réussi
                cn.commit();

            } catch (Exception e) {

                // Une opération a échoué : annuler toute la transaction
                cn.rollback();

                throw e;
            }

        } catch (StockInsuffisantException e) {
            throw e;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur pendant la vente.", e);
        }
    }
}
