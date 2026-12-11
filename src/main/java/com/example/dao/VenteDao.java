
package com.example.dao;

public interface VenteDao {

    void vendre(long produitId, int quantite)
            throws StockInsuffisantException;

}
