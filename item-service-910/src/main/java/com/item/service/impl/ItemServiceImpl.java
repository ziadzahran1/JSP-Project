package com.item.service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.sql.DataSource;

import com.item.model.Item;
import com.item.service.ItemService;

public class ItemServiceImpl implements ItemService {

	private DataSource dataSource;

	public ItemServiceImpl(DataSource dataSource) {
		if (Objects.isNull(dataSource)) {
			throw new IllegalArgumentException("DataSource must not be null");
		}
		this.dataSource = dataSource;
	}

	@Override
	public List<Item> getAllItems() {
		String query = "SELECT * FROM ITEM";
		List<Item> items = new ArrayList<>();

		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement(query);
			 ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {
				items.add(new Item(
						resultSet.getLong("ID"),
						resultSet.getString("NAME"),
						resultSet.getDouble("PRICE"),
						resultSet.getInt("TOTAL_NUMBER")
				));
			}
			return items;

		} catch (SQLException e) {
			System.out.println("Exception => " + e.getMessage());
		}
		return items;
	}

	@Override
	public Item selectItem(Long id) {
		String query = "SELECT * FROM ITEM WHERE ID = ?";
		Item item = null;

		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement(query)) {

			statement.setLong(1, id);

			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					item = new Item(
							resultSet.getLong("ID"),
							resultSet.getString("NAME"),
							resultSet.getDouble("PRICE"),
							resultSet.getInt("TOTAL_NUMBER")
					);
				}
			}

		} catch (SQLException e) {
			System.out.println("Exception => " + e.getMessage());
		}
		return item;
	}

	@Override
	public boolean addItem(Item item) {
		String query = "INSERT INTO ITEM (NAME, PRICE, TOTAL_NUMBER) VALUES (?, ?, ?)";

		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement(query)) {

			statement.setString(1, item.getName());
			statement.setDouble(2, item.getPrice());
			statement.setInt(3, item.getTotalNumber());

			statement.executeUpdate();
			return true;

		} catch (SQLException e) {
			System.out.println("Exception => " + e.getMessage());
		}
		return false;
	}

	@Override
	public boolean updateItem(Item item) {
		String query = "UPDATE ITEM SET NAME = ?, PRICE = ?, TOTAL_NUMBER = ? WHERE ID = ?";

		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement(query)) {

			statement.setString(1, item.getName());
			statement.setDouble(2, item.getPrice());
			statement.setInt(3, item.getTotalNumber());
			statement.setLong(4, item.getId());

			statement.executeUpdate();
			return true;

		} catch (SQLException e) {
			System.out.println("Exception => " + e.getMessage());
		}
		return false;
	}

	@Override
	public boolean deleteItem(Long id) {
		String query = "DELETE FROM ITEM WHERE ID = ?";

		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement(query)) {

			statement.setLong(1, id);
			statement.executeUpdate();
			return true;

		} catch (SQLException e) {
			System.out.println("Exception => " + e.getMessage());
		}
		return false;
	}

	@Override
	public boolean isItemNameExists(String name, Long excludeId) {
		String query = (excludeId == null)
				? "SELECT COUNT(*) FROM ITEM WHERE UPPER(NAME) = UPPER(?)"
				: "SELECT COUNT(*) FROM ITEM WHERE UPPER(NAME) = UPPER(?) AND ID != ?";

		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement(query)) {

			statement.setString(1, name);
			if (excludeId != null) {
				statement.setLong(2, excludeId);
			}

			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return resultSet.getInt(1) > 0;
				}
			}

		} catch (SQLException e) {
			System.out.println("Exception => " + e.getMessage());
		}
		return false;
	}
}