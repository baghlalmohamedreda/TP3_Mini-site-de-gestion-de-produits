
package com.example.dao;

import com.example.FabriqueConnexion;
import com.example.model.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDaoJdbc implements ProduitDao {

    // Convertir une ligne SQL en objet Produit
    private Produit versProduit(ResultSet rs) throws SQLException {
        Produit p = new Produit();

        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setPrix(rs.getDouble("prix"));
        p.setStock(rs.getInt("stock"));

        return p;
    }

    @Override
    public List<Produit> trouverTous() {

        String sql = "SELECT id, nom, description, prix, stock FROM produit";

        List<Produit> produits = new ArrayList<>();

        try (
                Connection conn = FabriqueConnexion.getConnexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                produits.add(versProduit(rs));
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la récupération des produits", e);
        }
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        // Liste blanche des colonnes autorisées
        String colonneTri;

        switch (tri == null ? "" : tri) {
            case "nom":
                colonneTri = "nom";
                break;

            case "prix":
                colonneTri = "prix";
                break;

            case "stock":
                colonneTri = "stock";
                break;

            default:
                colonneTri = "nom";
        }

        String sql =
                "SELECT id, nom, description, prix, stock FROM produit " +
                        "WHERE nom LIKE ? OR description LIKE ? " +
                        "ORDER BY " + colonneTri;

        List<Produit> produits = new ArrayList<>();

        try (
                Connection conn = FabriqueConnexion.getConnexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            String recherche = "%" + (motCle == null ? "" : motCle) + "%";

            ps.setString(1, recherche);
            ps.setString(2, recherche);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la recherche des produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql =
                "SELECT id, nom, description, prix, stock FROM produit WHERE id = ?";

        try (
                Connection conn = FabriqueConnexion.getConnexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la recherche du produit", e);
        }
    }

    @Override
    public Produit creer(Produit produit) {

        String sql =
                "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";

        try (
                Connection conn = FabriqueConnexion.getConnexion();
                PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setDouble(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                } else {
                    throw new DonneesException(
                            "Impossible de récupérer l'identifiant généré");
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la création du produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {

        String sql =
                "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";

        try (
                Connection conn = FabriqueConnexion.getConnexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setDouble(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la modification du produit", e);
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id = ?";

        try (
                Connection conn = FabriqueConnexion.getConnexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

            // MySQL : erreur 1451 = clé étrangère référencée
            if (e.getErrorCode() == 1451) {
                throw new ContrainteException(
                        "Impossible de supprimer ce produit : il est déjà utilisé dans une vente.",
                        e);
            }

            throw new DonneesException(
                    "Erreur lors de la suppression du produit", e);
        }
    }
}
