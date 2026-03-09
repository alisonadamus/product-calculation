package com.productcalculation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {

    ConnectionManager connectionManager = ConnectionManager.getInstance();

    public Product save(Product product) {

        String sql = """
                INSERT INTO products
                (name, materials, extra_materials, waste,
                 salary_main, salary_extra, overhead, preparing_cost, quantity)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = connectionManager.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getMaterials());
            ps.setDouble(3, product.getExtraMaterials());
            ps.setDouble(4, product.getWaste());
            ps.setDouble(5, product.getSalaryMain());
            ps.setDouble(6, product.getSalaryExtra());
            ps.setDouble(7, product.getPreparingCost());
            ps.setDouble(8, product.getOverhead());
            ps.setInt(9, product.getQuantity());

            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                product.setId(keys.getLong(1));
            }

            return product;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Product> findById(Long id) {

        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = connectionManager.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Product> findAll() {

        String sql = "SELECT * FROM products";

        try (Connection conn = connectionManager.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            List<Product> products = new ArrayList<>();

            while (rs.next()) {
                products.add(mapRow(rs));
            }

            return products;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Product product) {

        String sql = """
                            UPDATE products
                            SET name=?,
                                materials=?,
                                extra_materials=?,
                                waste=?,
                                salary_main=?,
                                salary_extra=?,
                                preparing_cost=?,
                                overhead=?,
                                quantity=?
                            WHERE id=?
                """;

        try (Connection conn = connectionManager.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getMaterials());
            ps.setDouble(3, product.getExtraMaterials());
            ps.setDouble(4, product.getWaste());
            ps.setDouble(5, product.getSalaryMain());
            ps.setDouble(6, product.getSalaryExtra());
            ps.setDouble(7, product.getPreparingCost());
            ps.setDouble(8, product.getOverhead());
            ps.setInt(9, product.getQuantity());
            ps.setLong(10, product.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(Long id) {

        String sql = "DELETE FROM products WHERE id=?";

        try (Connection conn = connectionManager.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {

        return Product.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .materials(rs.getDouble("materials"))
                .extraMaterials(rs.getDouble("extra_materials"))
                .waste(rs.getDouble("waste"))
                .salaryMain(rs.getDouble("salary_main"))
                .salaryExtra(rs.getDouble("salary_extra"))
                .preparingCost(rs.getDouble("preparing_cost"))
                .overhead(rs.getDouble("overhead"))
                .quantity(rs.getInt("quantity"))
                .build();
    }
}