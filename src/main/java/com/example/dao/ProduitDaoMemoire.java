package com.example.dao;

import com.example.model.Produit;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(0, "Laptop", "Dell XPS 13", 9500.00, 5));
        creer(new Produit(0, "Souris", "Logitech MX Master", 650.00, 20));
        creer(new Produit(0, "Clavier", "Clavier mécanique", 249.00, 12));
        creer(new Produit(0, "Écran", "Écran 24 pouces", 1490.00, 0));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String mc = (motCle == null) ? "" : motCle.toLowerCase();
        return produits.values().stream()
                .filter(p -> p.getNom().toLowerCase().contains(mc))
                .sorted(comparateur(tri))
                .toList();
    }

    private Comparator<Produit> comparateur(String tri) {
        if (tri == null) tri = "nom";
        switch (tri) {
            case "prix":      return Comparator.comparingDouble(Produit::getPrix);
            case "prix_desc": return Comparator.comparingDouble(Produit::getPrix).reversed();
            case "stock":     return Comparator.comparingInt(Produit::getStock);
            default:          return Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}