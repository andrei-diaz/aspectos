package com.paradigmas.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class TiendaService {

    private final Map<String, Integer> inventario = new LinkedHashMap<>();

    public TiendaService() {
        inventario.put("Laptop", 5);
        inventario.put("Smartphone", 10);
        inventario.put("Tablet", 7);
        inventario.put("Audífonos", 20);
        inventario.put("Monitor", 3);
    }

    public String comprarProducto(String producto, int cantidad) {
        System.out.println("   [MÉTODO] Procesando compra de: " + producto);

        try { Thread.sleep(500); } catch (InterruptedException e) {}

        if (cantidad <= 0) {
            throw new RuntimeException("La cantidad debe ser mayor a cero");
        }

        if (!inventario.containsKey(producto)) {
            throw new RuntimeException("El producto '" + producto + "' no existe en el inventario");
        }

        int stock = inventario.get(producto);
        if (stock < cantidad) {
            throw new RuntimeException("Stock insuficiente de " + producto + " (disponible: " + stock + ")");
        }

        inventario.put(producto, stock - cantidad);
        return "Éxito: Se compraron " + cantidad + " unidades de " + producto;
    }

    public List<Producto> listarInventario() {
        List<Producto> lista = new ArrayList<>();
        inventario.forEach((nombre, stock) -> lista.add(new Producto(nombre, stock)));
        return lista;
    }

    public List<String> nombresDisponibles() {
        return new ArrayList<>(inventario.keySet());
    }

    public static class Producto {
        private final String nombre;
        private final int stock;

        public Producto(String nombre, int stock) {
            this.nombre = nombre;
            this.stock = stock;
        }

        public String getNombre() { return nombre; }
        public int getStock() { return stock; }
    }
}
